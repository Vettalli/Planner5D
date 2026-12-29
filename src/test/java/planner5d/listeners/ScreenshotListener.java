package planner5d.listeners;

import planner5d.support.BaseTest;
import com.microsoft.playwright.Page;
import io.qameta.allure.Allure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

public class ScreenshotListener implements IInvokedMethodListener {
    private static final Logger LOG = LoggerFactory.getLogger(ScreenshotListener.class);

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult result) {
        if (!method.isTestMethod() || result.getThrowable() == null
                || !(result.getInstance() instanceof BaseTest test)) {
            return;
        }
        Page page = test.getPage();
        if (page == null || page.isClosed()) {
            return;
        }
        try {
            byte[] png = page.screenshot(new Page.ScreenshotOptions().setFullPage(true));
            Allure.addAttachment("Screenshot on failure", "image/png", new ByteArrayInputStream(png), "png");
            Allure.addAttachment("Page URL", "text/plain",
                    new ByteArrayInputStream(page.url().getBytes(StandardCharsets.UTF_8)), "txt");
        } catch (RuntimeException e) {
            LOG.warn("Cannot take screenshot: {}", e.getMessage());
        }
    }
}
