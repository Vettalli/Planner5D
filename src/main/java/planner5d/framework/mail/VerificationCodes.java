package planner5d.framework.mail;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class VerificationCodes {
    private static final Pattern CODE = Pattern.compile("(?<![\\d#])(\\d{6})(?!\\d)");
    private static final Pattern STYLE = Pattern.compile("(?is)<(style|script)[^>]*>.*?</\\1>");
    private static final Pattern TAG = Pattern.compile("<[^>]+>");

    private VerificationCodes() {
    }

    static Optional<String> find(String text, String excludedCode) {
        String plain = TAG.matcher(STYLE.matcher(text == null ? "" : text).replaceAll(" ")).replaceAll(" ");
        Matcher matcher = CODE.matcher(plain);
        while (matcher.find()) {
            if (!matcher.group(1).equals(excludedCode)) {
                return Optional.of(matcher.group(1));
            }
        }
        return Optional.empty();
    }

    static void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }
}
