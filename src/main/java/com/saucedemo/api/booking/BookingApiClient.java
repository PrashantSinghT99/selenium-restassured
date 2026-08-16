package com.saucedemo.api.booking;

import com.saucedemo.api.contracts.AuthRequest;
import com.saucedemo.api.contracts.AuthResponse;
import com.saucedemo.api.contracts.Booking;
import com.saucedemo.api.core.ApiClient;
import com.saucedemo.api.core.ApiClientException;
import com.saucedemo.api.core.ApiRequestSpecification;
import com.saucedemo.api.core.ApiResponse;
import com.saucedemo.api.core.ContentType;
import com.saucedemo.api.core.HttpMethod;
import com.saucedemo.api.core.RestUrlMapper;
import com.saucedemo.lib.base.BaseConfig;

public class BookingApiClient {

    private final ApiClient apiClient;

    public BookingApiClient() {
        this(new ApiClient());
    }

    public BookingApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiResponse health() {
        return apiClient.executeRequest(HttpMethod.GET, RestUrlMapper.HEALTH.getUrl());
    }

    public ApiResponse authenticate() {
        AuthRequest credentials = new AuthRequest(
                BaseConfig.getApiUsername(), BaseConfig.getApiPassword());
        return jsonRequest(HttpMethod.POST, RestUrlMapper.AUTH.getUrl(), credentials, null);
    }

    public String authenticateAndGetToken() {
        ApiResponse response = authenticate();
        requireStatus(response, 200, "authenticate");
        String token = response.bodyAs(AuthResponse.class).token();
        if (token == null || token.isBlank()) {
            throw new ApiClientException("Authentication contract returned an empty token");
        }
        return token;
    }

    public ApiResponse createBooking(Booking booking) {
        return jsonRequest(HttpMethod.POST, RestUrlMapper.BOOKINGS.getUrl(), booking, null);
    }

    public ApiResponse getBooking(int bookingId) {
        return apiClient.executeRequest(HttpMethod.GET,
                RestUrlMapper.BOOKINGS.getUrl(Integer.toString(bookingId)));
    }

    public ApiResponse updateBooking(int bookingId, Booking booking, String token) {
        return jsonRequest(HttpMethod.PUT,
                RestUrlMapper.BOOKINGS.getUrl(Integer.toString(bookingId)), booking, token);
    }

    public ApiResponse deleteBooking(int bookingId, String token) {
        ApiRequestSpecification request = new ApiRequestSpecification()
                .addBaseUrl(RestUrlMapper.BOOKINGS.getUrl(Integer.toString(bookingId)))
                .addHeader("Cookie", "token=" + token);
        return apiClient.executeRequest(HttpMethod.DELETE, request);
    }

    private ApiResponse jsonRequest(HttpMethod method, String url, Object body, String token) {
        ApiRequestSpecification request = new ApiRequestSpecification()
                .addBaseUrl(url)
                .setContentType(ContentType.APPLICATION_JSON)
                .addHeader("Accept", ContentType.APPLICATION_JSON.toString())
                .addPayload(body);
        if (token != null) {
            request.addHeader("Cookie", "token=" + token);
        }
        return apiClient.executeRequest(method, request);
    }

    private void requireStatus(ApiResponse response, int expected, String operation) {
        if (response.getStatusCode() != expected) {
            throw new ApiClientException("Unable to " + operation + ": expected HTTP "
                    + expected + " but received " + response.getStatusCode());
        }
    }
}
