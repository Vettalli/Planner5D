package planner5d.listeners;

import planner5d.framework.config.Config;
import planner5d.framework.utils.FileUtils;
import org.testng.ISuite;
import org.testng.ISuiteListener;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class AllureEnvironmentListener implements ISuiteListener {
    @Override
    public void onStart(ISuite suite) {
        Properties env = new Properties();
        env.setProperty("Platform", System.getProperty("os.name"));
        env.setProperty("Browser", Config.browser().toUpperCase());
        env.setProperty("Headless", String.valueOf(Config.headless()));
        env.setProperty("UI URL", Config.uiBaseUrl());
        env.setProperty("API URL", Config.apiBaseUrl());

        try {
            Path dir = Path.of(Config.get("allure.results.directory"));
            FileUtils.deleteDirectoryRecursively(dir);
            Files.createDirectories(dir);
            try (OutputStream out = Files.newOutputStream(dir.resolve("environment.properties"))) {
                env.store(out, null);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot write Allure environment", e);
        }
    }
}
