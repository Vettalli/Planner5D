package planner5d.framework.mail;

import io.restassured.RestAssured;
import io.restassured.path.json.JsonPath;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class GuerrillaMailbox implements Mailbox {
    private static final Logger LOG = LoggerFactory.getLogger(GuerrillaMailbox.class);
    private static final String API = "https://api.guerrillamail.com/ajax.php";
    private static final long POLL_MS = 3000;

    private final String address;
    private final String sidToken;

    private GuerrillaMailbox(String address, String sidToken) {
        this.address = address;
        this.sidToken = sidToken;
    }

    public static GuerrillaMailbox create() {
        JsonPath json = call(Map.of("f", "get_email_address", "lang", "en"));
        String address = json.getString("email_addr");
        String sidToken = json.getString("sid_token");
        if (address == null || sidToken == null) {
            throw new IllegalStateException("Guerrilla Mail: cannot create mailbox");
        }
        LOG.info("Created Guerrilla Mail mailbox {}", address);
        return new GuerrillaMailbox(address, sidToken);
    }

    @Override
    public String address() {
        return address;
    }

    @Override
    public String waitForCode(Instant since, Duration timeout, String excludedCode) {
        Instant deadline = Instant.now().plus(timeout);
        long threshold = since.minusSeconds(5).getEpochSecond();
        while (Instant.now().isBefore(deadline)) {
            List<Map<String, Object>> messages =
                    call(Map.of("f", "check_email", "seq", "0", "sid_token", sidToken)).getList("list");
            for (Map<String, Object> message : messages == null ? List.<Map<String, Object>>of() : messages) {
                if (Long.parseLong(String.valueOf(message.get("mail_timestamp"))) < threshold
                        || String.valueOf(message.get("mail_from")).contains("guerrillamail")) {
                    continue;
                }
                String body = call(Map.of("f", "fetch_email", "email_id", String.valueOf(message.get("mail_id")),
                        "sid_token", sidToken)).getString("mail_body");
                Optional<String> code = VerificationCodes.find(message.get("mail_subject") + " " + body, excludedCode);
                if (code.isPresent()) {
                    return code.get();
                }
            }
            VerificationCodes.pause(POLL_MS);
        }
        throw new IllegalStateException("No 6-digit code arrived to " + address + " within " + timeout.toSeconds() + "s");
    }

    private static JsonPath call(Map<String, String> params) {
        String body = RestAssured.given().queryParams(params).get(API).then().statusCode(200).extract().asString();
        return JsonPath.from(body);
    }
}
