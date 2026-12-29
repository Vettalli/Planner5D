package planner5d.support;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import org.testng.SkipException;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import planner5d.framework.browser.BrowserSession;
import planner5d.framework.config.Config;
import planner5d.framework.pages.BasePage;
import planner5d.framework.pages.PageFactory;
import planner5d.listeners.CriticalTestListener;
import planner5d.listeners.ScreenshotListener;
import planner5d.listeners.TestLogListener;
import planner5d.pages.Popups;

import java.util.Map;

@Listeners({TestLogListener.class, CriticalTestListener.class, ScreenshotListener.class})
public abstract class BaseTest {
    private Playwright playwright;
    private BrowserSession session;
    private PageFactory pageFactory;

    @BeforeClass(alwaysRun = true)
    public void launchPlaywright() {
        playwright = Playwright.create();
        PlaywrightAssertions.setDefaultAssertionTimeout(Config.timeoutMs());
    }

    @BeforeMethod(alwaysRun = true)
    public void openBrowser() {
        if (CriticalTestListener.isCriticalFailed()) {
            throw new SkipException("Skipping test because a critical test failed");
        }
        Account account = signedIn() ? SharedAccount.get() : null;

        session = BrowserSession.open(playwright);
        Popups.closeAutomatically(session.page());
        if (account != null) {
            session.context().addCookies(account.cookies());
        }
        pageFactory = new PageFactory(session.page());
        session.page().navigate(Config.uiBaseUrl());
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser() {
        if (session != null) {
            session.close();
            session = null;
        }
    }

    @AfterClass(alwaysRun = true)
    public void closePlaywright() {
        if (playwright != null) {
            playwright.close();
        }
    }

    protected boolean signedIn() {
        return true;
    }

    public Page getPage() {
        return session == null ? null : session.page();
    }

    protected Map<String, String> sessionCookies() {
        return session.cookies();
    }

    protected <T extends BasePage> T onPage(Class<T> clazz) {
        return pageFactory.createPage(clazz);
    }
}
