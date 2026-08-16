package com.saucedemo.api.core;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.Header;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.LinkedHashMap;
import java.util.Map;

public class ApiClient {

    private final ObjectMapper objectMapper;

    public ApiClient() {
        this(new ObjectMapper());
    }

    ApiClient(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public ApiResponse executeRequest(HttpMethod requestType, String url) {
        return executeRequest(requestType, new ApiRequestSpecification().addBaseUrl(url));
    }

    public ApiResponse executeRequest(HttpMethod requestType, ApiRequestSpecification requestSpec) {
        validate(requestType, requestSpec);
        RequestSpecBuilder builder = new RequestSpecBuilder();

        if (requestSpec.getCookies() != null) {
            builder.addCookies(requestSpec.getCookies());
        }
        if (requestSpec.getHeaders() != null) {
            builder.addHeaders(requestSpec.getHeaders());
        }
        if (requestSpec.getQueryParams() != null) {
            builder.addQueryParams(requestSpec.getQueryParams());
        }
        if (requestSpec.getContentType() != null) {
            builder.setContentType(requestSpec.getContentType());
        }
        Object payload = requestSpec.getContentObj() != null
                ? requestSpec.getContentObj() : requestSpec.getContent();
        if (payload != null) {
            builder.setBody(serialize(payload));
        }

        return execute(requestType, requestSpec.getBaseUrl(), builder.build());
    }

    private ApiResponse execute(HttpMethod requestType, String url, RequestSpecification specification) {
        long startedAt = System.nanoTime();
        try {
            RequestSpecification request = RestAssured.given()
                    .filter(new AllureRestAssured())
                    .spec(specification);
            Response response = switch (requestType) {
                case GET -> request.get(url);
                case POST -> request.post(url);
                case PUT -> request.put(url);
                case PATCH -> request.patch(url);
                case DELETE -> request.delete(url);
            };
            return mapResponse(response, (System.nanoTime() - startedAt) / 1_000_000);
        } catch (RuntimeException exception) {
            throw new ApiClientException("API " + requestType + " failed for " + url, exception);
        }
    }

    private ApiResponse mapResponse(Response response, long responseTimeMillis) {
        ApiResponse apiResponse = new ApiResponse();
        apiResponse.setResponseTime(responseTimeMillis);
        apiResponse.setResponseBody(response.getBody().asString());
        apiResponse.setStatusCode(response.getStatusCode());
        apiResponse.setStatusLine(response.getStatusLine());
        apiResponse.setCookies(response.getCookies());

        Map<String, String> headers = new LinkedHashMap<>();
        for (Header header : response.getHeaders()) {
            headers.put(header.getName(), header.getValue());
        }
        apiResponse.setHeaders(headers);
        return apiResponse;
    }

    private String serialize(Object payload) {
        if (payload instanceof String text) {
            return text;
        }
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException exception) {
            throw new ApiClientException("Unable to serialize API request payload", exception);
        }
    }

    private void validate(HttpMethod requestType, ApiRequestSpecification requestSpec) {
        if (requestType == null) {
            throw new ApiClientException("HTTP method is required");
        }
        if (requestSpec == null || requestSpec.getBaseUrl() == null || requestSpec.getBaseUrl().isBlank()) {
            throw new ApiClientException("Request URL is required");
        }
    }
}
