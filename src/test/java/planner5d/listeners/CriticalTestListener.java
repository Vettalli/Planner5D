package planner5d.listeners;

import org.testng.ITestListener;
import org.testng.ITestResult;

import java.util.Arrays;
import java.util.concurrent.atomic.AtomicBoolean;

public class CriticalTestListener implements ITestListener {
    public static final String CRITICAL_GROUP = "critical";
    private static final AtomicBoolean CRITICAL_FAILED = new AtomicBoolean(false);

    @Override
    public void onTestFailure(ITestResult result) {
        if (Arrays.asList(result.getMethod().getGroups()).contains(CRITICAL_GROUP)) {
            CRITICAL_FAILED.set(true);
        }
    }

    public static boolean isCriticalFailed() {
        return CRITICAL_FAILED.get();
    }
}
