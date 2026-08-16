package com.saucedemo.unit.api;

import com.saucedemo.api.booking.BookingApiClient;
import com.saucedemo.api.booking.BookingTestDataFactory;
import com.saucedemo.api.contracts.Booking;
import com.saucedemo.api.core.ApiClient;
import com.saucedemo.api.core.ApiClientException;
import com.saucedemo.api.core.ApiRequestSpecification;
import com.saucedemo.api.core.ApiResponse;
import com.saucedemo.api.core.HttpMethod;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.ArrayDeque;
import java.util.Deque;

public class BookingApiClientTest {

    @Test
    public void authenticatesAndReturnsTypedToken() {
        FakeApiClient transport = new FakeApiClient(response(200, "{\"token\":\"abc123\"}"));

        String token = new BookingApiClient(transport).authenticateAndGetToken();

        Assert.assertEquals(token, "abc123");
        Assert.assertEquals(transport.lastMethod, HttpMethod.POST);
        Assert.assertTrue(transport.lastSpecification.getBaseUrl().endsWith("/auth"));
    }

    @Test(expectedExceptions = ApiClientException.class)
    public void rejectsAuthenticationWithoutToken() {
        BookingApiClient client = new BookingApiClient(
                new FakeApiClient(response(200, "{\"token\":\"\"}")));
        client.authenticateAndGetToken();
    }

    @Test(expectedExceptions = ApiClientException.class)
    public void rejectsUnexpectedAuthenticationStatus() {
        BookingApiClient client = new BookingApiClient(
                new FakeApiClient(response(403, "{\"reason\":\"bad credentials\"}")));
        client.authenticateAndGetToken();
    }

    @Test
    public void mapsBookingOperationsToExpectedMethods() {
        FakeApiClient transport = new FakeApiClient(
                response(201, ""), response(200, "{}"), response(200, "{}"), response(201, ""));
        BookingApiClient client = new BookingApiClient(transport);
        Booking booking = BookingTestDataFactory.uniqueBooking();

        client.health();
        Assert.assertEquals(transport.lastMethod, HttpMethod.GET);
        client.createBooking(booking);
        Assert.assertEquals(transport.lastMethod, HttpMethod.POST);
        client.updateBooking(7, booking, "token");
        Assert.assertEquals(transport.lastMethod, HttpMethod.PUT);
        client.deleteBooking(7, "token");
        Assert.assertEquals(transport.lastMethod, HttpMethod.DELETE);
        Assert.assertEquals(transport.lastSpecification.getHeaders().get("Cookie"), "token=token");
    }

    private static ApiResponse response(int status, String body) {
        ApiResponse response = new ApiResponse();
        response.setStatusCode(status);
        response.setResponseBody(body);
        return response;
    }

    private static final class FakeApiClient extends ApiClient {

        private final Deque<ApiResponse> responses = new ArrayDeque<>();
        private HttpMethod lastMethod;
        private ApiRequestSpecification lastSpecification;

        private FakeApiClient(ApiResponse... responses) {
            this.responses.addAll(java.util.List.of(responses));
        }

        @Override
        public ApiResponse executeRequest(HttpMethod requestType, String url) {
            return executeRequest(requestType, new ApiRequestSpecification().addBaseUrl(url));
        }

        @Override
        public ApiResponse executeRequest(HttpMethod requestType, ApiRequestSpecification specification) {
            lastMethod = requestType;
            lastSpecification = specification;
            return responses.removeFirst();
        }
    }
}
