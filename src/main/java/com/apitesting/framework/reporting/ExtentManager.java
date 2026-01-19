package com.apitesting.framework.reporting;

import com.aventstack.extentreports.ExtentTest;

public final class ExtentManager {
    private ExtentManager() {}

    private static final ThreadLocal<ExtentTest> TEST = new ThreadLocal<>();

    public static ExtentTest getTest() {
        return TEST.get();
    }

    public static void setTest(ExtentTest test) {
        TEST.set(test);
    }
}
