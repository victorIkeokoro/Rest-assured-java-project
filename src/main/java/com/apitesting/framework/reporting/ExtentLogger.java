package com.apitesting.framework.reporting;

import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.markuputils.CodeLanguage;
import com.aventstack.extentreports.markuputils.ExtentColor;
import com.aventstack.extentreports.markuputils.MarkupHelper;
import org.testng.ITestResult;

public final class ExtentLogger {
    private ExtentLogger() {}

    public static void info(String message) {
        ExtentManager.getTest().log(Status.INFO, message);
    }

    public static void pass(String message) {
        ExtentManager.getTest().pass(message);
    }

    public static void fail(ITestResult result) {
        String msg = result.getThrowable() == null ? "Test failed" : result.getThrowable().getMessage();
        ExtentManager.getTest().log(Status.FAIL, MarkupHelper.createLabel(msg, ExtentColor.RED));
        if (result.getThrowable() != null) {
            ExtentManager.getTest().fail(result.getThrowable());
        }
    }

    public static void attachJson(String title, String json) {
        ExtentManager.getTest().createNode(title)
                .log(Status.INFO, MarkupHelper.createCodeBlock(json == null ? "" : json, CodeLanguage.JSON));
    }

    public static void category(String... categories) {
        ExtentManager.getTest().assignCategory(categories);
    }
}
