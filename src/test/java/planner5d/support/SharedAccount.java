package planner5d.support;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import io.qameta.allure.Allure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import planner5d.api.UserApi;
import planner5d.framework.browser.BrowserSession;
import planner5d.framework.mail.Mailbox;
import planner5d.framework.mail.Mailboxes;
import planner5d.pages.Popups;

import java.io.ByteArrayInputStream;

public final class SharedAccount {
    private static final Logger LOG = LoggerFactory.getLogger(SharedAccount.class);
    private static Account account;

    private SharedAccount() {
    }

    public static synchronized Account get() {
        if (account == null) {
            account = signUp();
        }
        return account;
    }

    private static Account signUp() {
        Mailbox mailbox = Mailboxes.create();
        try (Playwright playwright = Playwright.create(); BrowserSession session = BrowserSession.open(playwright)) {
            Page page = session.page();
            Popups.closeAutomatically(page);
            try {
                SignUpFlow flow = new SignUpFlow(page, mailbox);
                flow.signIn(flow.requestCode());
                if (!new UserApi(session.cookies()).readUser().isAuthorized()) {
                    throw new IllegalStateException("Sign-in finished but /api/user reports an anonymous session");
                }
            } catch (RuntimeException e) {
                attachScreenshot(page);
                throw e;
            }
            LOG.info("Signed up as {}", mailbox.address());
            return new Account(mailbox.address(), session.context().cookies());
        }
    }

    private static void attachScreenshot(Page page) {
        try {
            byte[] png = page.screenshot(new Page.ScreenshotOptions().setFullPage(true));
            Allure.addAttachment("Sign-up failure screenshot", "image/png", new ByteArrayInputStream(png), "png");
        } catch (RuntimeException e) {
            LOG.warn("Cannot take sign-up screenshot: {}", e.getMessage());
        }
    }
}
