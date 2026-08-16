package com.saucedemo.api.core;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Map;

public class ApiResponse {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private long responseTime;
    private String responseBody;
    private int statusCode;
    private String statusLine;
    private Map<String, String> cookies;
    private Map<String, String> headers;

    public long getResponseTime() {
        return responseTime;
    }

    public void setResponseTime(long responseTime) {
        this.responseTime = responseTime;
    }

    public String getResponseBody() {
        return responseBody;
    }

    public void setResponseBody(String responseBody) {
        this.responseBody = responseBody;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
    }

    public String getStatusLine() {
        return statusLine;
    }

    public void setStatusLine(String statusLine) {
        this.statusLine = statusLine;
    }

    public Map<String, String> getCookies() {
        return cookies == null ? null : Map.copyOf(cookies);
    }

    public void setCookies(Map<String, String> cookies) {
        this.cookies = cookies == null ? null : Map.copyOf(cookies);
    }

    public Map<String, String> getHeaders() {
        return headers == null ? null : Map.copyOf(headers);
    }

    public void setHeaders(Map<String, String> headers) {
        this.headers = headers == null ? null : Map.copyOf(headers);
    }

    public <T> T bodyAs(Class<T> type) {
        if (responseBody == null || responseBody.isBlank()) {
            throw new ApiClientException("Cannot deserialize an empty API response as " + type.getSimpleName());
        }
        try {
            return OBJECT_MAPPER.readValue(responseBody, type);
        } catch (JsonProcessingException exception) {
            throw new ApiClientException("Response does not match DTO " + type.getSimpleName(), exception);
        }
    }

    @Override
    public String toString() {
        return "ApiResponse{" +
                "responseTime=" + responseTime +
                ", statusCode=" + statusCode +
                ", statusLine='" + statusLine + '\'' +
                ", responseBody='" + (responseBody != null && responseBody.length() > 200
                    ? responseBody.substring(0, 200) + "..." : responseBody) + '\'' +
                '}';
    }
}
