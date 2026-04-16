package com.saucedemo.api.core;

import com.google.gson.Gson;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.Header;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.HashMap;
import java.util.Map;

public class ApiClient {

    public ApiResponse executeRequest(HttpMethod requestType, String baseUrl) {
        return baseRestImpl(requestType, baseUrl, null, null, null, null, null);
    }

    public ApiResponse executeRequest(HttpMethod requestType, String baseUrl, Map<String, String> cookies) {
        return baseRestImpl(requestType, baseUrl, cookies, null, null, null, null);
    }

    public ApiResponse executeRequest(HttpMethod requestType, String baseUrl, Map<String, String> cookies, Map<String, String> headers) {
        return baseRestImpl(requestType, baseUrl, cookies, headers, null, null, null);
    }

    public ApiResponse executeRequest(HttpMethod requestType, String baseUrl, Map<String, String> cookies, Map<String, String> headers, Map<String, Object> queryParams) {
        return baseRestImpl(requestType, baseUrl, cookies, headers, queryParams, null, null);
    }

    public ApiResponse executeRequest(HttpMethod requestType, String baseUrl, Map<String, String> cookies, Map<String, String> headers, Map<String, Object> queryParams, String contentType, String content) {
        return baseRestImpl(requestType, baseUrl, cookies, headers, queryParams, contentType, content);
    }

    public ApiResponse executeRequest(HttpMethod requestType, ApiRequestSpecification requestSpec) {
        if (requestSpec.getContentObj() != null) {
            if (requestSpec.getContentType() != null
                    && requestSpec.getContentType().equalsIgnoreCase(ContentType.APPLICATION_JSON.toString())) {
                String content;
                if (!(requestSpec.getContentObj() instanceof String)) {
                    content = new Gson().toJson(requestSpec.getContentObj());
                } else {
                    content = (String) requestSpec.getContentObj();
                }
                requestSpec.addPayload(content);
            }
        }
        return baseRestImpl(requestType, requestSpec.getBaseUrl(), requestSpec.getCookies(),
                requestSpec.getHeaders(), requestSpec.getQueryParams(),
                requestSpec.getContentType(), requestSpec.getContent());
    }

    private ApiResponse baseRestImpl(HttpMethod requestType, String baseUrl, Map<String, String> cookies,
                                     Map<String, String> headers, Map<String, Object> queryParams,
                                     String contentType, String content) {
        RequestSpecBuilder builder = new RequestSpecBuilder();

        if (cookies != null && !cookies.isEmpty()) builder.addCookies(cookies);
        if (headers != null && !headers.isEmpty()) builder.addHeaders(headers);
        if (queryParams != null && !queryParams.isEmpty()) builder.addQueryParams(queryParams);
        if (contentType != null) builder.setContentType(contentType);
        if (content != null) builder.setBody(content);

        RequestSpecification spec = builder.build();

        long startTime = System.currentTimeMillis();
        Response response = execute(baseUrl, requestType, spec);
        long responseTime = System.currentTimeMillis() - startTime;

        return processResponse(response, responseTime);
    }

    private ApiResponse processResponse(Response response, long responseTime) {
        ApiResponse apiResponse = new ApiResponse();
        if (response != null) {
            apiResponse.setResponseTime(responseTime);
            if (response.getBody() != null)
                apiResponse.setResponseBody(response.getBody().asString());
            apiResponse.setStatusCode(response.getStatusCode());
            apiResponse.setStatusLine(response.getStatusLine());
            apiResponse.setCookies(response.getCookies());

            if (response.getHeaders() != null && response.getHeaders().size() > 0) {
                Map<String, String> responseHeaders = new HashMap<>();
                for (Header header : response.getHeaders())
                    responseHeaders.put(header.getName(), header.getValue());
                apiResponse.setHeaders(responseHeaders);
            }
        }
        return apiResponse;
    }

    private Response execute(String baseUrl, HttpMethod requestType, RequestSpecification spec) {
        Response response = null;
        try {
            switch (requestType) {
                case GET:
                    response = RestAssured.given().spec(spec).get(baseUrl);
                    break;
                case POST:
                    response = RestAssured.given().spec(spec).post(baseUrl);
                    break;
                case PUT:
                    response = RestAssured.given().spec(spec).put(baseUrl);
                    break;
                case PATCH:
                    response = RestAssured.given().spec(spec).patch(baseUrl);
                    break;
                case DELETE:
                    response = RestAssured.given().spec(spec).delete(baseUrl);
                    break;
            }
        } catch (Exception e) {
            System.out.println("Exception for url: " + baseUrl);
            e.printStackTrace();
        }
        return response;
    }
}
