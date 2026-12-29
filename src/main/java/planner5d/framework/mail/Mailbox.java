package planner5d.framework.mail;

import java.time.Duration;
import java.time.Instant;

public interface Mailbox {

    String address();

    String waitForCode(Instant since, Duration timeout, String excludedCode);

    default String waitForCode(Instant since, Duration timeout) {
        return waitForCode(since, timeout, null);
    }
}
