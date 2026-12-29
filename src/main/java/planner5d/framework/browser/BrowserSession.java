package planner5d.framework.browser;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import planner5d.framework.config.Config;
import planner5d.framework.utils.FileUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public final class BrowserSession implements AutoCloseable {
    private static final Logger LOG = LoggerFactory.getLogger(BrowserSession.class);

    private final Path profile;
    private final BrowserContext context;
    private final Page page;

    private BrowserSession(Path profile, BrowserContext context, Page page) {
        this.profile = profile;
        this.context = context;
        this.page = page;
    }

    public static BrowserSession open(Playwright playwright) {
        Path profile;
        try {
            profile = Files.createTempDirectory(Config.get("playwright.temp.directory"));
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create browser profile directory", e);
        }
        BrowserContext context = BrowserFactory.createContext(playwright, profile);
        Page page = context.pages().isEmpty() ? context.newPage() : context.pages().get(0);
        page.setDefaultTimeout(Config.timeoutMs());
        return new BrowserSession(profile, context, page);
    }

    public BrowserContext context() {
        return context;
    }

    public Page page() {
        return page;
    }

    public Map<String, String> cookies() {
        return Cookies.toMap(context.cookies(Config.uiBaseUrl()));
    }

    @Override
    public void close() {
        try {
            context.close();
        } catch (RuntimeException e) {
            LOG.warn("Cannot close browser: {}", e.getMessage());
        } finally {
            FileUtils.deleteDirectoryRecursively(profile);
        }
    }
}
