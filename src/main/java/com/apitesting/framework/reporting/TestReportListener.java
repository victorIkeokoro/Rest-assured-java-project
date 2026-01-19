package com.apitesting.framework.reporting;

import com.apitesting.framework.http.CapturedExchange;
import com.apitesting.framework.http.RequestResponseStore;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

/** TestNG listener responsible for report lifecycle and attaching HTTP artifacts on failures. */
public final class TestReportListener implements ITestListener, ISuiteListener {
    @Override
    public void onStart(ISuite suite) {
        ExtentReport.initReports();
    }

    @Override
    public void onFinish(ISuite suite) {
        ExtentReport.flushReport();
    }

    @Override
    public void onTestStart(ITestResult result) {
        ExtentReport.createTest(result.getMethod().getMethodName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentLogger.pass(result.getMethod().getMethodName() + " passed");
        RequestResponseStore.clear();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        CapturedExchange ex = RequestResponseStore.get();
        if (ex != null) {
            ExtentLogger.attachJson("HTTP Request", "{\n  \"method\": \"" + ex.method + "\",\n  \"uri\": \"" + ex.uri + "\",\n  \"body\": " + safeJsonString(ex.requestBody) + "\n}");
            ExtentLogger.attachJson("HTTP Response", "{\n  \"status\": " + ex.statusCode + ",\n  \"body\": " + safeJsonString(ex.responseBody) + "\n}");
        }
        ExtentLogger.fail(result);
        RequestResponseStore.clear();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentLogger.info(result.getMethod().getMethodName() + " skipped");
        RequestResponseStore.clear();
    }

    private static String safeJsonString(String raw) {
        if (raw == null) return "\"\"";
        String escaped = raw.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
        return "\"" + escaped + "\"";
    }
}
