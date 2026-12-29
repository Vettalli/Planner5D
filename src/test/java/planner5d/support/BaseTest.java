package planner5d.support;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.Cookie;
import planner5d.listeners.CriticalTestListener;
import planner5d.listeners.ScreenshotListener;
import planner5d.listeners.TestLogListener;
import planner5d.framework.browser.BrowserFactory;
import planner5d.framework.config.Config;
import planner5d.framework.pages.BasePage;
import planner5d.framework.pages.PageFactory;
import planner5d.framework.utils.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.SkipException;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Listeners({TestLogListener.class, CriticalTestListener.class, ScreenshotListener.class})
public abstract class BaseTest {
    private static final Logger LOG = LoggerFactory.getLogger(BaseTest.class);
    private static final ThreadLocal<Playwright> PLAYWRIGHT = new ThreadLocal<>();
    private static final ThreadLocal<BrowserContext> CONTEXT = new ThreadLocal<>();
    private static final ThreadLocal<Page> PAGE = new ThreadLocal<>();
    private static final ThreadLocal<PageFactory> PAGE_FACTORY = new ThreadLocal<>();
    private static final ThreadLocal<Path> USER_DATA_DIR = new ThreadLocal<>();

    @BeforeClass(alwaysRun = true)
    public void launchPlaywright() {
        PLAYWRIGHT.set(Playwright.create());
        PlaywrightAssertions.setDefaultAssertionTimeout(Config.timeoutMs());
    }

    @BeforeMethod(alwaysRun = true)
    public void createContextAndPage() throws IOException {
        if (CriticalTestListener.isCriticalFailed()) {
            throw new SkipException("Skipping test because a critical test failed");
        }
        List<Cookie> sessionCookies = signedIn() ? AuthSession.cookies() : List.of();

        USER_DATA_DIR.set(Files.createTempDirectory(Config.get("playwright.temp.directory")));
        BrowserContext context = BrowserFactory.createContext(PLAYWRIGHT.get(), USER_DATA_DIR.get());
        Page page = context.pages().isEmpty() ? context.newPage() : context.pages().get(0);
        page.setDefaultTimeout(Config.timeoutMs());
        context.addCookies(sessionCookies);

        CONTEXT.set(context);
        PAGE.set(page);
        PAGE_FACTORY.set(new PageFactory(page));
        page.navigate(Config.uiBaseUrl());
    }

    @AfterMethod(alwaysRun = true)
    public void closeContextAndPage() {
        try {
            if (CONTEXT.get() != null) {
                CONTEXT.get().close();
            }
            FileUtils.deleteDirectoryRecursively(USER_DATA_DIR.get());
        } catch (RuntimeException e) {
            LOG.warn("Cleanup failed: {}", e.getMessage());
        } finally {
            PAGE.remove();
            CONTEXT.remove();
            PAGE_FACTORY.remove();
            USER_DATA_DIR.remove();
        }
    }

    @AfterClass(alwaysRun = true)
    public void closePlaywright() {
        if (PLAYWRIGHT.get() != null) {
            PLAYWRIGHT.get().close();
        }
        PLAYWRIGHT.remove();
    }

    protected boolean signedIn() {
        return true;
    }

    public Page getPage() {
        return PAGE.get();
    }

    protected <T extends BasePage> T onPage(Class<T> clazz) {
        return PAGE_FACTORY.get().createPage(clazz);
    }
}
