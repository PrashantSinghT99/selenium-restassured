package com.saucedemo.lib.base;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;

public class DriverManager {

    private static final ThreadLocal<WebDriver> THREAD_DRIVER = new ThreadLocal<>();
    private static final Object DRIVER_START_LOCK = new Object();

    public WebDriver initializeDriver() {
        if (THREAD_DRIVER.get() != null) {
            throw new IllegalStateException("A WebDriver session already exists for this worker thread");
        }

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--window-size=1920,1080");
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-popup-blocking");
        options.addArguments("--disable-infobars");

        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("profile.password_manager_leak_detection", false);
        options.setExperimentalOption("prefs", prefs);

        options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});

        LoggingPreferences logging = new LoggingPreferences();
        logging.enable(LogType.BROWSER, Level.ALL);
        options.setCapability("goog:loggingPrefs", logging);

        if (isHeadless()) {
            options.addArguments("--headless=new", "--disable-gpu", "--no-sandbox", "--disable-dev-shm-usage");
        }

        WebDriver newDriver;
        // Selenium Manager resolves and extracts the driver during construction. Serializing
        // only this section prevents workers racing over its temporary executable on Windows.
        synchronized (DRIVER_START_LOCK) {
            newDriver = new ChromeDriver(options);
        }
        THREAD_DRIVER.set(newDriver);
        return getDriver();
    }

    public static WebDriver getDriver() {
        WebDriver driver = THREAD_DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("No WebDriver session is bound to this worker thread");
        }
        return driver;
    }

    public static WebDriver getDriverOrNull() {
        return THREAD_DRIVER.get();
    }

    public static void quitDriver() {
        WebDriver driver = THREAD_DRIVER.get();
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                THREAD_DRIVER.remove();
            }
        }
    }

    private static boolean isHeadless() {
        return System.getProperty("os.name").contains("Linux")
                || "true".equalsIgnoreCase(System.getenv("HEADLESS"));
    }
}
