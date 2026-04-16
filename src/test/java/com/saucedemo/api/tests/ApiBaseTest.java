package com.saucedemo.api.tests;

import com.saucedemo.api.core.ApiClient;
import com.saucedemo.api.core.ApiResponse;
import com.saucedemo.api.core.HttpMethod;
import com.saucedemo.lib.base.BaseConfig;
import com.saucedemo.lib.enums.Shared;
import com.saucedemo.lib.support.CleanUp;
import com.saucedemo.testrail.TestRailResults;
import io.qameta.allure.Allure;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Base class for all API test classes.
 * Provides common setup/teardown, authentication, and TestRail integration.
 */
@Listeners({com.saucedemo.listeners.ApiLogListener.class, com.saucedemo.listeners.RetryListener.class})
public class ApiBaseTest {

    protected ApiClient apiClient;
    protected Map<String, String> cookies;
    private final TestRailResults testRailResults = new TestRailResults();

    @BeforeSuite(alwaysRun = true)
    public void apiSuiteSetup() {
        System.out.println("========== API Test Suite Starting ==========");
        System.out.println("Base URL: " + BaseConfig.getBaseUrl());
        System.out.println("Environment: " + BaseConfig.getEnvironment());
        apiClient = new ApiClient();
        cookies = new HashMap<>();
        performLogin();
    }

    private void performLogin() {
        try {
            System.out.println("Performing API authentication...");
            // Replace with actual login API call for your application
            // Example:
            // ApiRequestSpecification loginSpec = new ApiRequestSpecification()
            //     .addBaseUrl(RestUrlMapper.LOGIN.getURLPath())
            //     .setContentType(ContentType.APPLICATION_JSON)
            //     .addPayload("{\"username\":\"...\", \"password\":\"...\"}");
            // ApiResponse response = apiClient.executeRequest(HttpMethod.POST, loginSpec);
            // cookies = response.getCookies();
            // Shared.COOKIES.setValue(cookies);
            System.out.println("API authentication placeholder - configure for your app");
        } catch (Exception e) {
            System.out.println("API Login failed: " + e.getMessage());
        }
    }

    @AfterMethod(alwaysRun = true)
    public void afterApiMethod(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            testRailResults.addResultFailed(result);
        } else if (result.getStatus() == ITestResult.SUCCESS) {
            testRailResults.addResultPassed(result);
        }
    }

    @AfterSuite(alwaysRun = true)
    public void apiSuiteTeardown() {
        System.out.println("========== API Test Suite Cleanup ==========");
        try {
            CleanUp.cleanupAll(cookies);
        } catch (Exception e) {
            System.out.println("Cleanup encountered errors: " + e.getMessage());
        }
        Shared.tearDown();
        System.out.println("========== API Test Suite Complete ==========");
    }

    protected void addCurlToAllure(String curl) {
        Allure.addAttachment("cURL Command", "text/plain", curl);
    }
}
