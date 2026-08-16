package com.saucedemo.api.core;

import java.util.HashMap;
import java.util.Map;

public class ApiRequestSpecification {

    private String contentType;
    private String baseUrl;
    private String content;
    private Map<String, String> cookies;
    private Map<String, String> headers;
    private Map<String, Object> queryParams;
    private Object contentObj;

    public ApiRequestSpecification setContentType(ContentType contentType) {
        this.contentType = contentType.toString();
        return this;
    }

    public String getContentType() {
        return contentType;
    }

    public ApiRequestSpecification addBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
        return this;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public ApiRequestSpecification addPayload(String content) {
        this.content = content;
        return this;
    }

    public ApiRequestSpecification addPayload(Object content) {
        this.contentObj = content;
        return this;
    }

    public String getContent() {
        return content;
    }

    public Object getContentObj() {
        return contentObj;
    }

    public ApiRequestSpecification addCookies(Map<String, String> cookies) {
        this.cookies = Map.copyOf(cookies);
        return this;
    }

    public Map<String, String> getCookies() {
        return cookies == null ? null : Map.copyOf(cookies);
    }

    public ApiRequestSpecification addHeaders(Map<String, String> headers) {
        this.headers = new HashMap<>(headers);
        return this;
    }

    public Map<String, String> getHeaders() {
        return headers == null ? null : Map.copyOf(headers);
    }

    public ApiRequestSpecification addQueryParams(Map<String, Object> queryParams) {
        this.queryParams = new HashMap<>(queryParams);
        return this;
    }

    public Map<String, Object> getQueryParams() {
        return queryParams == null ? null : Map.copyOf(queryParams);
    }

    public ApiRequestSpecification addQueryParam(String key, Object value) {
        if (this.queryParams == null) {
            queryParams = new HashMap<>();
        }
        this.queryParams.put(key, value);
        return this;
    }

    public ApiRequestSpecification addHeader(String key, String value) {
        if (this.headers == null) {
            headers = new HashMap<>();
        }
        this.headers.put(key, value);
        return this;
    }

    public ApiRequestSpecification build() {
        return this;
    }
}
