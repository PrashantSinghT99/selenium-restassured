package com.saucedemo.listeners;

import com.saucedemo.testrail.TestRailResults;
import io.qameta.allure.Allure;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * TestNG listener for API tests.
 * Handles TestRail result reporting and Allure attachments for API test executions.
 */
public class ApiLogListener implements ITestListener {

    private final TestRailResults testRailResults = new TestRailResults();

    @Override
    public void onTestSuccess(ITestResult result) {
        System.out.println("API Test PASSED: " + result.getMethod().getMethodName());
        try {
            testRailResults.addResultPassed(result);
        } catch (Exception e) {
            System.out.println("TestRail reporting failed: " + e.getMessage());
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        System.out.println("API Test FAILED: " + result.getMethod().getMethodName());
        Throwable throwable = result.getThrowable();
        if (throwable != null) {
            Allure.addAttachment("Failure Details", "text/plain", throwable.toString());
        }
        try {
            testRailResults.addResultFailed(result);
        } catch (Exception e) {
            System.out.println("TestRail reporting failed: " + e.getMessage());
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        System.out.println("API Test SKIPPED: " + result.getMethod().getMethodName());
    }

    @Override
    public void onTestStart(ITestResult result) {
        System.out.println("API Test STARTED: " + result.getMethod().getMethodName());
    }
}
