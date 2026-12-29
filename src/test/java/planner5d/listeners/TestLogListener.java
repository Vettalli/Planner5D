package planner5d.listeners;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class TestLogListener implements ITestListener {
    private static final Logger LOG = LoggerFactory.getLogger(TestLogListener.class);

    @Override
    public void onTestStart(ITestResult result) {
        LOG.info("=== STARTING TEST: {} ({}) ===", result.getMethod().getMethodName(), result.getMethod().getDescription());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        LOG.info("=== PASSED TEST: {} ===", result.getMethod().getMethodName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        LOG.error("=== FAILED TEST: {} ===", result.getMethod().getMethodName(), result.getThrowable());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        LOG.info("=== SKIPPED TEST: {} ===", result.getMethod().getMethodName());
    }
}
