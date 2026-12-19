package org.example.framework.browser;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Playwright;
import org.example.framework.config.Config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static com.microsoft.playwright.BrowserType.LaunchPersistentContextOptions;

public final class BrowserFactory {
    private static final Logger LOG = LoggerFactory.getLogger(BrowserFactory.class);

    private BrowserFactory() {
    }

    public static BrowserContext createContext(Playwright playwright, Path userDataDir) {
        BrowserType type = BrowserType.from(Config.browser());
        LOG.info("Launching {} (headless={})", type, Config.headless());

        LaunchPersistentContextOptions options = new LaunchPersistentContextOptions()
                .setHeadless(Config.headless())
                .setSlowMo(Config.slowMo())
                .setViewportSize(Config.viewportWidth(), Config.viewportHeight())
                .setLocale("en-US")
                .setPermissions(List.of())
                .setAcceptDownloads(false)
                .setIgnoreHTTPSErrors(true)
                .setChromiumSandbox(!System.getProperty("os.name").toLowerCase().contains("linux"));

        switch (type) {
            case FIREFOX -> {
            }
            case CHROME -> {
                writeChromiumPasswordPrefs(userDataDir);
                options.setChannel("chrome").setArgs(chromiumArgs()).setIgnoreDefaultArgs(List.of("--enable-automation"));
            }
            case EDGE -> {
                writeChromiumPasswordPrefs(userDataDir);
                options.setChannel("msedge").setArgs(chromiumArgs()).setIgnoreDefaultArgs(List.of("--enable-automation"));
            }
            default -> {
                writeChromiumPasswordPrefs(userDataDir);
                options.setArgs(chromiumArgs()).setIgnoreDefaultArgs(List.of("--enable-automation"));
            }
        }

        BrowserContext context = (type == BrowserType.FIREFOX ? playwright.firefox() : playwright.chromium())
                .launchPersistentContext(userDataDir, options);
        context.setDefaultTimeout(Config.timeoutMs());
        context.setDefaultNavigationTimeout(Config.timeoutMs());

        context.onPage(page -> page.onDialog(dialog -> dialog.dismiss()));
        context.pages().forEach(page -> page.onDialog(dialog -> dialog.dismiss()));
        return context;
    }

    private static void writeChromiumPasswordPrefs(Path userDataDir) {
        try {
            Path defaultProfile = userDataDir.resolve("Default");
            Files.createDirectories(defaultProfile);
            Files.writeString(defaultProfile.resolve("Preferences"),
                    "{\"credentials_enable_service\":false,"
                            + "\"profile\":{\"password_manager_enabled\":false,"
                            + "\"password_manager_leak_detection\":false}}");
        } catch (IOException e) {
            LOG.warn("Could not seed chromium preferences in {}: {}", userDataDir, e.getMessage());
        }
    }

    private static List<String> chromiumArgs() {
        return List.of(
                "--window-size=" + Config.viewportWidth() + "," + Config.viewportHeight(),
                "--ignore-certificate-errors",
                "--disable-notifications",
                "--disable-infobars",
                "--disable-extensions",
                "--disable-translate",
                "--disable-popup-blocking",
                "--disable-session-crashed-bubble",
                "--disable-features=Translate,PasswordLeakDetection,AutofillServerCommunication",
                "--no-first-run",
                "--no-default-browser-check",
                "--password-store=basic",
                "--use-mock-keychain");
    }
}
