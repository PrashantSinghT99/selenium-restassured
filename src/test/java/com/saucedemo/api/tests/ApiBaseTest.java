package com.saucedemo.api.tests;

import com.saucedemo.api.booking.BookingApiClient;
import com.saucedemo.api.booking.BookingCleanup;
import com.saucedemo.lib.base.BaseConfig;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

public class ApiBaseTest {

    private final ThreadLocal<ApiTestContext> context = new ThreadLocal<>();

    @BeforeSuite(alwaysRun = true)
    public void apiSuiteSetup() {
        System.out.println("========== API Test Suite Starting ==========");
        System.out.println("API Base URL: " + BaseConfig.getApiBaseUrl());
        System.out.println("Environment: " + BaseConfig.getEnvironment());
    }

    @BeforeMethod(alwaysRun = true)
    public void apiTestSetup() {
        BookingApiClient client = new BookingApiClient();
        String token = client.authenticateAndGetToken();
        context.set(new ApiTestContext(client, token, new BookingCleanup(client, token)));
    }

    @AfterMethod(alwaysRun = true)
    public void apiTestTeardown() {
        ApiTestContext testContext = context.get();
        try {
            if (testContext != null) {
                testContext.cleanup().clean();
            }
        } finally {
            context.remove();
        }
    }

    @AfterSuite(alwaysRun = true)
    public void apiSuiteTeardown() {
        System.out.println("========== API Test Suite Complete ==========");
    }

    protected BookingApiClient bookingClient() {
        return requireContext().client();
    }

    protected String authToken() {
        return requireContext().token();
    }

    protected BookingCleanup cleanup() {
        return requireContext().cleanup();
    }

    private ApiTestContext requireContext() {
        ApiTestContext testContext = context.get();
        if (testContext == null) {
            throw new IllegalStateException("No API test context is bound to this worker thread");
        }
        return testContext;
    }

    private record ApiTestContext(
            BookingApiClient client,
            String token,
            BookingCleanup cleanup) {
    }
}
