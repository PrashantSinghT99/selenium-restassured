package com.saucedemo.api.tests;

import com.saucedemo.api.core.ApiClient;
import com.saucedemo.api.core.ApiResponse;
import com.saucedemo.api.core.HttpMethod;
import com.saucedemo.testrail.TestRail;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Sample API tests demonstrating the API testing framework capabilities.
 * These tests use a public API (JSONPlaceholder) as an example.
 */
@Epic("API Testing")
@Feature("Sample API Tests")
public class SampleApiTest extends ApiBaseTest {

    private static final String JSON_PLACEHOLDER = "https://jsonplaceholder.typicode.com";

    @Test(description = "GET request returns 200", groups = {"api", "sanity"})
    @Description("Verify GET request to public API returns 200 status")
    @Severity(SeverityLevel.CRITICAL)
    @TestRail(testCaseId = {1001})
    public void testGetRequest() {
        ApiResponse response = apiClient.executeRequest(
                HttpMethod.GET, JSON_PLACEHOLDER + "/posts/1");
        Assert.assertEquals(response.getStatusCode(), 200, "Expected 200 OK");
        Assert.assertNotNull(response.getResponseBody(), "Response body should not be null");
        System.out.println("Response time: " + response.getResponseTime() + "ms");
    }

    @Test(description = "GET all posts returns list", groups = {"api", "regression"})
    @Description("Verify GET all posts returns a non-empty response")
    @Severity(SeverityLevel.NORMAL)
    @TestRail(testCaseId = {1002})
    public void testGetAllPosts() {
        ApiResponse response = apiClient.executeRequest(
                HttpMethod.GET, JSON_PLACEHOLDER + "/posts");
        Assert.assertEquals(response.getStatusCode(), 200, "Expected 200 OK");
        Assert.assertTrue(response.getResponseBody().contains("userId"),
                "Response should contain userId field");
    }

    @Test(description = "POST request creates resource", groups = {"api", "regression"})
    @Description("Verify POST request creates a new resource and returns 201")
    @Severity(SeverityLevel.CRITICAL)
    @TestRail(testCaseId = {1003})
    public void testPostRequest() {
        ApiClient client = new ApiClient();
        java.util.Map<String, String> headers = new java.util.HashMap<>();
        headers.put("Content-Type", "application/json");

        ApiResponse response = client.executeRequest(
                HttpMethod.POST,
                JSON_PLACEHOLDER + "/posts",
                null, headers, null,
                "application/json",
                "{\"title\":\"Automation Test\",\"body\":\"Test body\",\"userId\":1}");

        Assert.assertEquals(response.getStatusCode(), 201, "Expected 201 Created");
        Assert.assertTrue(response.getResponseBody().contains("Automation Test"),
                "Response should contain posted title");
    }

    @Test(description = "GET non-existent resource returns 404", groups = {"api", "regression"})
    @Description("Verify GET for non-existent resource returns 404")
    @Severity(SeverityLevel.NORMAL)
    public void testGetNonExistentResource() {
        ApiResponse response = apiClient.executeRequest(
                HttpMethod.GET, JSON_PLACEHOLDER + "/posts/999999");
        Assert.assertEquals(response.getStatusCode(), 404, "Expected 404 Not Found");
    }

    @Test(description = "DELETE request returns success", groups = {"api", "regression"})
    @Description("Verify DELETE request returns 200 status")
    @Severity(SeverityLevel.NORMAL)
    @TestRail(testCaseId = {1004})
    public void testDeleteRequest() {
        ApiResponse response = apiClient.executeRequest(
                HttpMethod.DELETE, JSON_PLACEHOLDER + "/posts/1");
        Assert.assertEquals(response.getStatusCode(), 200, "Expected 200 OK");
    }
}
