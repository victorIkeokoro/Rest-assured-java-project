package com.apitesting.framework.tests;

import com.apitesting.framework.testkit.PlatformStubServer;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;

/** Suite-level bootstrap that provides a local API target for CI/local runs. */
public class TestSuiteBootstrap {
    private static PlatformStubServer stub;

    @BeforeSuite(alwaysRun = true)
    public void beforeSuite() {
        String configuredBaseUrl = firstNonBlank(
                System.getProperty("framework.baseUrl"),
                System.getenv("FRAMEWORK_BASE_URL")
        );
        if (!isBlank(configuredBaseUrl)) {
            // External target configured; do not override with local stub.
            return;
        }

        stub = new PlatformStubServer();
        stub.start();
        System.setProperty("framework.env", "local");
        System.setProperty("framework.baseUrl", stub.baseUrl());
    }

    @AfterSuite(alwaysRun = true)
    public void afterSuite() {
        if (stub != null) {
            stub.stop();
        }
    }

    private static String firstNonBlank(String... values) {
        if (values == null) return null;
        for (String v : values) {
            if (!isBlank(v)) return v;
        }
        return null;
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
