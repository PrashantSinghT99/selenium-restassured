package com.saucedemo.testrail;

import net.minidev.json.JSONObject;
import net.minidev.json.JSONValue;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class TestRailAPIClient {

    private String user;
    private String password;
    private final String baseUrl;

    public TestRailAPIClient(String baseUrl) {
        if (!baseUrl.endsWith("/")) {
            baseUrl += "/";
        }
        this.baseUrl = baseUrl + "index.php?/api/v2/";
    }

    public String getUser() { return this.user; }
    public void setUser(String user) { this.user = user; }
    public String getPassword() { return this.password; }
    public void setPassword(String password) { this.password = password; }

    public Object sendGet(String uri) throws IOException, TestRailAPIException {
        return sendRequest("GET", uri, null);
    }

    public Object sendPost(String uri, Object data) throws IOException, TestRailAPIException {
        return sendRequest("POST", uri, data);
    }

    private Object sendRequest(String method, String uri, Object data)
            throws IOException, TestRailAPIException {
        URL url = new URL(this.baseUrl + uri);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.addRequestProperty("Content-Type", "application/json");

        String auth = Base64.getEncoder().encodeToString(
                (this.user + ":" + this.password).getBytes(StandardCharsets.UTF_8));
        conn.addRequestProperty("Authorization", "Basic " + auth);

        if ("POST".equals(method) && data != null) {
            byte[] block = JSONValue.toJSONString(data).getBytes(StandardCharsets.UTF_8);
            conn.setDoOutput(true);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(block);
                os.flush();
            }
        }

        int status = conn.getResponseCode();
        InputStream istream = (status != 200) ? conn.getErrorStream() : conn.getInputStream();

        if (istream == null && status != 200) {
            throw new TestRailAPIException(
                    "TestRail API return HTTP " + status + " (No additional error message received)");
        }

        StringBuilder text = new StringBuilder();
        if (istream != null) {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(istream, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    text.append(line).append(System.lineSeparator());
                }
            }
        }

        Object result = text.length() > 0 ? JSONValue.parse(text.toString()) : new JSONObject();

        if (status != 200) {
            String error = "No additional error message received";
            if (result instanceof JSONObject) {
                JSONObject obj = (JSONObject) result;
                if (obj.containsKey("error")) {
                    error = '"' + (String) obj.get("error") + '"';
                }
            }
            throw new TestRailAPIException("TestRail API returned HTTP " + status + " (" + error + ")");
        }

        return result;
    }
}
