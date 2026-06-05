package com.cts.connectease.listeners;

import com.cts.connectease.utils.ExcelResultWriter;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class ExcelResultListener implements ITestListener, ISuiteListener {

    private int totalPassed  = 0;
    private int totalFailed  = 0;
    private int totalSkipped = 0;

    @Override
    public void onStart(ISuite suite) {
        
        totalPassed  = 0;
        totalFailed  = 0;
        totalSkipped = 0;
    }

    @Override
    public void onFinish(ISuite suite) {
        ExcelResultWriter.flush(totalPassed, totalFailed, totalSkipped, suite.getName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        totalPassed++;
        record(result, "PASS", "Passed");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        totalFailed++;
        record(result, "FAIL", failureMessage(result));
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        totalSkipped++;
        String reason = failureMessage(result);
        record(result, "SKIP",
               reason.isEmpty() ? "Skipped (dependency failure or @BeforeMethod error)" : reason);
    }

    @Override public void onTestStart(ITestResult result) {}
    @Override public void onStart(ITestContext context)   {}
    @Override public void onFinish(ITestContext context)  {}  
    @Override public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
        totalFailed++;
        record(result, "FAIL", failureMessage(result));
    }

    private static String failureMessage(ITestResult result) {
        Throwable t = result.getThrowable();
        if (t == null) return "";
        String msg = t.getMessage();
        if (msg == null || msg.isBlank()) {
            msg = t.getClass().getSimpleName() + " (no message)";
        } else {
            msg = t.getClass().getSimpleName() + ": " + msg;
        }
        return msg;
    }

    private static void record(ITestResult result, String status, String actualResult) {
        String suite       = result.getTestContext().getSuite().getName();
        String className   = result.getTestClass().getRealClass().getSimpleName();
        String methodName  = result.getName();
        String description = result.getMethod().getDescription();
        long   durationMs  = result.getEndMillis() - result.getStartMillis();

        ExcelResultWriter.record(
                suite,
                className,
                methodName,
                description != null ? description : "",
                status,
                actualResult,
                durationMs);
    }
}
