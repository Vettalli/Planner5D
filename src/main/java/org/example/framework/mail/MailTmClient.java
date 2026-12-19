package org.example.framework.mail;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class MailTmClient {
    private static final Logger LOG = LoggerFactory.getLogger(MailTmClient.class);
    private static final String BASE_URI = "https://api.mail.tm";
    private static final Pattern CODE = Pattern.compile("(?<!\\d)(\\d{6})(?!\\d)");
    private static final String ALPHABET = "abcdefghijklmnopqrstuvwxyz0123456789";
    private static final int CREATE_ATTEMPTS = 3;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final String address;
    private final String token;

    private MailTmClient(String address, String token) {
        this.address = address;
        this.token = token;
    }

    public static MailTmClient createMailbox() {
        String lastError = "";
        for (int attempt = 1; attempt <= CREATE_ATTEMPTS; attempt++) {
            Response domains = send(() -> base().get("/domains"));
            String domain = domains.statusCode() == 200 ? domains.jsonPath().getString("[0].domain") : null;
            if (domain == null) {
                lastError = "no domain, status " + domains.statusCode() + ", body " + domains.asString();
            } else {
                String address = "p5d" + random(10) + "@" + domain;
                String password = random(24);
                Response created = send(() -> base()
                        .body(Map.of("address", address, "password", password)).post("/accounts"));
                if (created.statusCode() == 201) {
                    LOG.info("Created mail.tm mailbox {}", address);
                    return connect(address, password);
                }
                lastError = address + ", status " + created.statusCode() + ", body " + created.asString();
            }
            LOG.warn("mail.tm: mailbox attempt {} of {} failed: {}", attempt, CREATE_ATTEMPTS, lastError);
            sleep(2000);
        }
        throw new IllegalStateException("mail.tm: cannot create mailbox: " + lastError);
    }

    public static MailTmClient connect(String address, String password) {
        Response response = send(() -> base().body(Map.of("address", address, "password", password)).post("/token"));
        if (response.statusCode() != 200) {
            throw new IllegalStateException("mail.tm: cannot get token, status " + response.statusCode());
        }
        return new MailTmClient(address, response.jsonPath().getString("token"));
    }

    public String address() {
        return address;
    }

    public String waitForCode(Instant since, Duration timeout) {
        return waitForCode(since, timeout, null);
    }

    public String waitForCode(Instant since, Duration timeout, String excludedCode) {
        Instant deadline = Instant.now().plus(timeout);
        Instant threshold = since.minusSeconds(5);
        while (Instant.now().isBefore(deadline)) {
            Response list = send(() -> authorized().get("/messages"));
            List<Map<String, Object>> messages = list.jsonPath().getList("$");
            if (messages != null) {
                for (Map<String, Object> message : messages) {
                    Instant created = OffsetDateTime.parse((String) message.get("createdAt")).toInstant();
                    if (created.isBefore(threshold)) {
                        continue;
                    }
                    Response full = send(() -> authorized().get("/messages/{id}", message.get("id")));
                    String text = full.jsonPath().getString("text");
                    String subject = full.jsonPath().getString("subject");
                    Matcher matcher = CODE.matcher((subject == null ? "" : subject) + " " + (text == null ? "" : text));
                    if (matcher.find() && !matcher.group(1).equals(excludedCode)) {
                        return matcher.group(1);
                    }
                }
            }
            sleep(2000);
        }
        throw new IllegalStateException("No 6-digit code arrived to " + address + " within " + timeout.toSeconds() + "s");
    }

    private RequestSpecification authorized() {
        return base().header("Authorization", "Bearer " + token);
    }

    private static RequestSpecification base() {
        return RestAssured.given().baseUri(BASE_URI).contentType(ContentType.JSON).accept(ContentType.JSON);
    }

    private static Response send(java.util.function.Supplier<Response> request) {
        for (int attempt = 0; attempt < 6; attempt++) {
            Response response = request.get();
            if (response.statusCode() != 429) {
                return response;
            }
            sleep(1000L * (attempt + 1));
        }
        throw new IllegalStateException("mail.tm: rate limit (429) did not clear");
    }

    private static String random(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }
}
