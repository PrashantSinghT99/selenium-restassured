package com.saucedemo.unit.api;

import com.saucedemo.api.booking.BookingApiClient;
import com.saucedemo.api.booking.BookingCleanup;
import com.saucedemo.api.core.ApiClientException;
import com.saucedemo.api.core.ApiResponse;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;

public class BookingCleanupTest {

    @Test
    public void deletesOnlyRegisteredResourcesInReverseOrder() {
        FakeBookingClient client = new FakeBookingClient(201);
        BookingCleanup cleanup = new BookingCleanup(client, "token");
        cleanup.register(11);
        cleanup.register(12);
        cleanup.markDeleted(11);

        cleanup.clean();

        Assert.assertEquals(client.deletedIds, List.of(12));
        Assert.assertEquals(cleanup.registeredCount(), 0);
    }

    @Test(expectedExceptions = ApiClientException.class)
    public void makesCleanupFailuresVisibleToTestNg() {
        BookingCleanup cleanup = new BookingCleanup(new FakeBookingClient(500), "token");
        cleanup.register(99);
        cleanup.clean();
    }

    private static final class FakeBookingClient extends BookingApiClient {

        private final int deleteStatus;
        private final List<Integer> deletedIds = new ArrayList<>();

        private FakeBookingClient(int deleteStatus) {
            this.deleteStatus = deleteStatus;
        }

        @Override
        public ApiResponse deleteBooking(int bookingId, String token) {
            deletedIds.add(bookingId);
            ApiResponse response = new ApiResponse();
            response.setStatusCode(deleteStatus);
            return response;
        }
    }
}
