package com.saucedemo.testrail;

import net.minidev.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class TestRailAPI {

    private static final String TEST_RAIL_URL = System.getenv("TESTRAIL_URL") != null
            ? System.getenv("TESTRAIL_URL") : "https://your-org.testrail.net";
    private static final String TEST_RAIL_USER = System.getenv("TESTRAIL_USER") != null
            ? System.getenv("TESTRAIL_USER") : "automation@example.com";
    private static final String TEST_RAIL_PWD = System.getenv("TESTRAIL_PASSWORD") != null
            ? System.getenv("TESTRAIL_PASSWORD") : "dummy-api-key";

    public static TestRailAPIClient client() {
        TestRailAPIClient client = new TestRailAPIClient(TEST_RAIL_URL);
        client.setUser(TEST_RAIL_USER);
        client.setPassword(TEST_RAIL_PWD);
        return client;
    }

    public static JSONObject getCase(int caseId) throws Exception {
        TestRailAPIClient client = client();
        return (JSONObject) client.sendGet("get_case/" + caseId);
    }

    public static void addResult(int statusId, String comment, int runId, int caseId) throws Exception {
        TestRailAPIClient client = client();
        Map<String, Object> data = new HashMap<>();
        data.put("status_id", statusId);
        data.put("comment", comment);
        client.sendPost("add_result_for_case/" + runId + "/" + caseId, data);
    }
}
