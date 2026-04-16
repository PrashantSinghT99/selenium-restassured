package com.saucedemo.lib.support;

import com.saucedemo.api.core.ApiClient;
import com.saucedemo.api.core.ApiResponse;
import com.saucedemo.api.core.HttpMethod;
import com.saucedemo.lib.utils.Log;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Cleanup handler to remove test artifacts created during automation runs.
 * Add cleanup methods for each resource type your tests create.
 */
public class CleanUp {

    private static final ApiClient apiClient = new ApiClient();
    private static final List<String> createdResources = new ArrayList<>();

    public static void registerForCleanup(String resourceId) {
        createdResources.add(resourceId);
        Log.info("Registered for cleanup: " + resourceId);
    }

    public static void cleanupAll(Map<String, String> cookies) {
        Log.info("Starting cleanup of " + createdResources.size() + " resources...");
        int success = 0;
        int failed = 0;
        for (String resourceId : createdResources) {
            try {
                deleteResource(resourceId, cookies);
                success++;
            } catch (Exception e) {
                Log.error("Failed to cleanup resource: " + resourceId + " - " + e.getMessage());
                failed++;
            }
        }
        Log.info("Cleanup complete. Success: " + success + ", Failed: " + failed);
        createdResources.clear();
    }

    private static void deleteResource(String resourceId, Map<String, String> cookies) {
        String deleteUrl = TestData.EXTERNAL_DATA_URL + resourceId;
        ApiResponse response = apiClient.executeRequest(HttpMethod.DELETE, deleteUrl, cookies);
        if (response.getStatusCode() >= 200 && response.getStatusCode() < 300) {
            Log.info("Successfully deleted resource: " + resourceId);
        } else {
            Log.warn("Delete returned status " + response.getStatusCode() + " for: " + resourceId);
        }
    }

    public static void clearBrowserState(org.openqa.selenium.WebDriver driver) {
        try {
            driver.manage().deleteAllCookies();
            ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                    "window.sessionStorage.clear(); window.localStorage.clear();");
            Log.info("Browser state cleared");
        } catch (Exception e) {
            Log.warn("Could not clear browser state: " + e.getMessage());
        }
    }

    public static int getRegisteredCount() {
        return createdResources.size();
    }
}
