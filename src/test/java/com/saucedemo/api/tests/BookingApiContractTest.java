package com.saucedemo.api.tests;

import com.saucedemo.api.booking.BookingTestDataFactory;
import com.saucedemo.api.contracts.AuthResponse;
import com.saucedemo.api.contracts.Booking;
import com.saucedemo.api.contracts.BookingResponse;
import com.saucedemo.api.core.ApiResponse;
import com.saucedemo.testrail.TestRail;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.hamcrest.MatcherAssert;
import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

@Epic("Restful Booker API")
@Feature("Booking contracts")
public class BookingApiContractTest extends ApiBaseTest {

    @Test(description = "Health endpoint is available", groups = {"api", "sanity"})
    @Description("Verify the Restful Booker health endpoint returns its documented 201 status")
    @Severity(SeverityLevel.BLOCKER)
    public void healthEndpointIsAvailable() {
        ApiResponse response = bookingClient().health();
        Assert.assertEquals(response.getStatusCode(), 201, "Expected health endpoint to return 201");
    }

    @Test(description = "Authentication response satisfies its contract", groups = {"api", "sanity"})
    @Description("Authenticate with configured credentials and validate the token DTO and JSON schema")
    @Severity(SeverityLevel.CRITICAL)
    @TestRail(testCaseId = {1001})
    public void authenticationContractIsValid() {
        ApiResponse response = bookingClient().authenticate();
        Assert.assertEquals(response.getStatusCode(), 200);
        assertSchema(response, "schemas/auth-response.schema.json");
        Assert.assertFalse(response.bodyAs(AuthResponse.class).token().isBlank());
    }

    @Test(description = "Create and read a unique booking", groups = {"api", "sanity"})
    @Description("Create worker-specific data, validate the response schema, then read it back")
    @Severity(SeverityLevel.CRITICAL)
    @TestRail(testCaseId = {1002})
    public void createAndReadBookingContract() {
        Booking expected = BookingTestDataFactory.uniqueBooking();
        ApiResponse createResponse = bookingClient().createBooking(expected);
        Assert.assertEquals(createResponse.getStatusCode(), 200);
        assertSchema(createResponse, "schemas/booking-response.schema.json");

        BookingResponse created = createResponse.bodyAs(BookingResponse.class);
        cleanup().register(created.bookingid());
        Assert.assertEquals(created.booking(), expected);

        ApiResponse getResponse = bookingClient().getBooking(created.bookingid());
        Assert.assertEquals(getResponse.getStatusCode(), 200);
        assertSchema(getResponse, "schemas/booking.schema.json");
        Assert.assertEquals(getResponse.bodyAs(Booking.class), expected);
    }

    @Test(description = "Update a booking using token authentication", groups = {"api", "regression"})
    @Description("Create isolated data, update it with the real auth token, and validate the contract")
    @Severity(SeverityLevel.CRITICAL)
    @TestRail(testCaseId = {1003})
    public void updateBookingContract() {
        Booking initial = BookingTestDataFactory.uniqueBooking();
        BookingResponse created = bookingClient().createBooking(initial).bodyAs(BookingResponse.class);
        cleanup().register(created.bookingid());

        Booking expected = BookingTestDataFactory.updatedBooking(initial);
        ApiResponse response = bookingClient().updateBooking(created.bookingid(), expected, authToken());
        Assert.assertEquals(response.getStatusCode(), 200);
        assertSchema(response, "schemas/booking.schema.json");
        Assert.assertEquals(response.bodyAs(Booking.class), expected);
    }

    @Test(description = "Delete a booking and verify it is gone", groups = {"api", "regression"})
    @Description("Delete owned test data, remove it from cleanup, and verify subsequent reads return 404")
    @Severity(SeverityLevel.NORMAL)
    @TestRail(testCaseId = {1004})
    public void deleteBookingContract() {
        BookingResponse created = bookingClient()
                .createBooking(BookingTestDataFactory.uniqueBooking())
                .bodyAs(BookingResponse.class);
        cleanup().register(created.bookingid());

        ApiResponse deleteResponse = bookingClient().deleteBooking(created.bookingid(), authToken());
        Assert.assertEquals(deleteResponse.getStatusCode(), 201);
        cleanup().markDeleted(created.bookingid());
        Assert.assertEquals(bookingClient().getBooking(created.bookingid()).getStatusCode(), 404);
    }

    private void assertSchema(ApiResponse response, String schemaPath) {
        MatcherAssert.assertThat(response.getResponseBody(), matchesJsonSchemaInClasspath(schemaPath));
    }
}
