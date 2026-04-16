package com.saucedemo.lib.base;

import com.saucedemo.lib.enums.Shared;
import com.saucedemo.lib.utils.Log;
import com.saucedemo.testrail.TestRailResults;
import com.saucedemo.web.actions.login.LoginPage;
import io.qameta.allure.Allure;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.logging.LogEntries;
import org.openqa.selenium.logging.LogEntry;
import org.testng.ITestResult;
import org.testng.annotations.*;

import com.google.common.collect.ImmutableMap;

public class BaseSetup {

    protected WebDriver driver;
    private final TestRailResults testRailResults = new TestRailResults();

    @BeforeSuite(alwaysRun = true)
    public void suiteSetup() {
        Log.info("======= Test Suite Started =======");
        Log.info("Environment: " + BaseConfig.getEnvironment());
        Log.info("Base URL: " + BaseConfig.getBaseUrl());

        writeAllureEnvironment();
    }

    @BeforeClass(alwaysRun = true)
    protected void classSetup() {
        DriverManager driverManager = new DriverManager();
        driver = driverManager.initializeDriver();
        driver.get(BaseConfig.getBaseUrl());

        LoginPage loginPage = new LoginPage();
        if (loginPage.isLoginPageDisplayed()) {
            loginPage.userLogin(BaseConfig.getDefaultUsername(), BaseConfig.getDefaultPassword());
            Log.info("Logged in with default user: " + BaseConfig.getDefaultUsername());
        }
    }

    @AfterMethod(alwaysRun = true)
    protected void afterMethod(ITestResult result) {
        captureConsoleLog();

        if (result.getStatus() == ITestResult.FAILURE) {
            testRailResults.addResultFailed(result);
        } else if (result.getStatus() == ITestResult.SUCCESS) {
            testRailResults.addResultPassed(result);
        }
    }

    @AfterClass(alwaysRun = true)
    protected void classTeardown() {
        Log.info("Tearing down driver for class");
        DriverManager.quitDriver();
    }

    @AfterSuite(alwaysRun = true)
    public void suiteTeardown() {
        Shared.tearDown();
        Log.info("======= Test Suite Completed =======");
    }

    private void captureConsoleLog() {
        try {
            WebDriver currentDriver = DriverManager.getDriver();
            if (currentDriver != null) {
                LogEntries logs = currentDriver.manage().logs().get("browser");
                StringBuilder logBuilder = new StringBuilder();
                for (LogEntry entry : logs) {
                    logBuilder.append(entry.getTimestamp())
                            .append(" - ").append(entry.getLevel())
                            .append(": ").append(entry.getMessage())
                            .append("\n");
                }
                if (logBuilder.length() > 0) {
                    Allure.addAttachment("Browser Console Logs", logBuilder.toString());
                }
            }
        } catch (Exception e) {
            // Some drivers don't support browser log capture
        }
    }

    private void writeAllureEnvironment() {
        try {
            com.github.automatedowl.tools.AllureEnvironmentWriter.allureEnvironmentWriter(
                    ImmutableMap.<String, String>builder()
                            .put("Environment", BaseConfig.getEnvironment())
                            .put("Base URL", BaseConfig.getBaseUrl())
                            .put("Platform", System.getProperty("os.name") + " " + System.getProperty("os.version"))
                            .put("Browser", "Chrome")
                            .put("Java Version", System.getProperty("java.version"))
                            .put("Timezone", java.util.TimeZone.getDefault().getID())
                            .build(),
                    System.getProperty("user.dir") + "/allure-results/");
        } catch (Exception e) {
            Log.warn("Could not write Allure environment info: " + e.getMessage());
        }
    }
}
