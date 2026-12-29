package planner5d.framework.mail;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import planner5d.framework.config.Config;

public final class Mailboxes {
    private static final Logger LOG = LoggerFactory.getLogger(Mailboxes.class);

    private Mailboxes() {
    }

    public static Mailbox create() {
        String provider = Config.get("mail.provider").toLowerCase();
        return switch (provider) {
            case "mailtm" -> MailTmClient.createMailbox();
            case "guerrilla" -> GuerrillaMailbox.create();
            case "auto" -> createWithFallback();
            default -> throw new IllegalStateException("Unknown mail.provider: " + provider);
        };
    }

    private static Mailbox createWithFallback() {
        try {
            return MailTmClient.createMailbox();
        } catch (RuntimeException e) {
            LOG.warn("mail.tm is not available ({}), using Guerrilla Mail", e.getMessage());
            return GuerrillaMailbox.create();
        }
    }
}
