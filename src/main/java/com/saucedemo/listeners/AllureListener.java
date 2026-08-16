package com.saucedemo.listeners;

import com.saucedemo.lib.base.DriverManager;
import io.qameta.allure.Allure;
import io.qameta.allure.Attachment;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class AllureListener implements ITestListener {

    private static String getTestMethodName(ITestResult result) {
        return result.getMethod().getConstructorOrMethod().getName();
    }

    @Attachment(value = "Screenshot of failed step", type = "image/png")
    public byte[] saveFailureScreenshot(WebDriver driver) {
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
    }

    public static void saveTextLog(String message) {
        Allure.addAttachment("Failure context", "text/plain", message);
    }

    @Override
    public void onTestStart(ITestResult result) {
        System.out.println("Test started: " + getTestMethodName(result));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        System.out.println("Test passed: " + getTestMethodName(result));
    }

    @Override
    public void onTestFailure(ITestResult result) {
        System.out.println("Test failed: " + getTestMethodName(result));
        WebDriver driver = DriverManager.getDriverOrNull();
        if (driver != null) {
            System.out.println("Screenshot captured for test case: " + getTestMethodName(result));
            saveFailureScreenshot(driver);
            saveTextLog("Failed URL: " + driver.getCurrentUrl());
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        System.out.println("Test skipped: " + getTestMethodName(result));
    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) { }

    @Override
    public void onStart(ITestContext context) { }

    @Override
    public void onFinish(ITestContext context) { }
}
