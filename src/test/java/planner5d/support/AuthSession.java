package planner5d.support;

import io.qameta.allure.Allure;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.Cookie;
import planner5d.api.UserApi;
import planner5d.framework.browser.BrowserFactory;
import planner5d.framework.browser.Cookies;
import planner5d.framework.config.Config;
import planner5d.framework.mail.Mailbox;
import planner5d.framework.mail.Mailboxes;
import planner5d.framework.mail.MailTmClient;
import planner5d.framework.utils.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import planner5d.pages.LoginPage;
import planner5d.pages.OnboardingPage;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public final class AuthSession {
    private static final Logger LOG = LoggerFactory.getLogger(AuthSession.class);
    private static List<Cookie> cookies;

    private AuthSession() {
    }

    public static Map<String, String> cookieMap() {
        return Cookies.toMap(cookies());
    }

    public static synchronized List<Cookie> cookies() {
        if (cookies == null) {
            cookies = signIn();
        }
        return cookies;
    }

    private static List<Cookie> signIn() {
        Mailbox mailbox = openMailbox();
        Path profile = null;
        try (Playwright playwright = Playwright.create()) {
            profile = Files.createTempDirectory(Config.get("playwright.temp.directory"));
            BrowserContext context = BrowserFactory.createContext(playwright, profile);
            Page page = context.pages().isEmpty() ? context.newPage() : context.pages().get(0);
            try {
                return signIn(context, page, mailbox);
            } catch (RuntimeException e) {
                attachScreenshot(page);
                throw e;
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create temp profile", e);
        } finally {
            FileUtils.deleteDirectoryRecursively(profile);
        }
    }

    private static List<Cookie> signIn(BrowserContext context, Page page, Mailbox mailbox) {
        LoginPage loginPage = new LoginPage(page);
        loginPage.openMainPage();
        Instant requestedAt = Instant.now();
        loginPage.requestCode(mailbox.address());
        String code = mailbox.waitForCode(requestedAt, Config.mailCodeTimeout());
        loginPage.confirmCode(code);

        OnboardingPage onboarding = new OnboardingPage(page);
        onboarding.answerGoalQuestion("Something else (not listed here)");
        onboarding.answerRoleQuestion("Other");
        onboarding.closePaywallIfShown();
        loginPage.waitForSignedIn();

        if (!isAuthorized(context)) {
            throw new IllegalStateException("Sign-in finished but /api/user reports an anonymous session");
        }
        LOG.info("Signed in as {}", mailbox.address());
        List<Cookie> result = context.cookies();
        context.close();
        return result;
    }

    private static void attachScreenshot(Page page) {
        try {
            byte[] png = page.screenshot(new Page.ScreenshotOptions().setFullPage(true));
            Allure.addAttachment("Sign-in failure screenshot", "image/png", new ByteArrayInputStream(png), "png");
        } catch (RuntimeException e) {
            LOG.warn("Cannot take sign-in screenshot: {}", e.getMessage());
        }
    }

    private static Mailbox openMailbox() {
        String address = Config.getOrNull("mail.address");
        String password = Config.getOrNull("mail.password");
        if (address != null && password != null) {
            return MailTmClient.connect(address, password);
        }
        return Mailboxes.create();
    }

    public static boolean isAuthorized(BrowserContext context) {
        return new UserApi(Cookies.toMap(context.cookies(Config.uiBaseUrl()))).readUser().isAuthorized();
    }
}
