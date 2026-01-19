package com.apitesting.framework.reporting;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

public final class ExtentReport {
    private ExtentReport() {}

    private static ExtentReports extentReports;

    public static void initReports() {
        extentReports = new ExtentReports();
        ExtentSparkReporter reporter = new ExtentSparkReporter("./target/result/index.html");
        reporter.config().setReportName("API Test Report");
        extentReports.attachReporter(reporter);
        extentReports.setSystemInfo("Domain", "Community Platform");
    }

    public static void flushReport() {
        if (extentReports != null) {
            extentReports.flush();
        }
    }

    public static void createTest(String name) {
        ExtentTest test = extentReports.createTest(name);
        ExtentManager.setTest(test);
    }
}
