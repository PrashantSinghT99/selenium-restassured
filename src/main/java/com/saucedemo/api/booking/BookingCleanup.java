package com.saucedemo.api.booking;

import com.saucedemo.api.core.ApiClientException;
import com.saucedemo.api.core.ApiResponse;

import java.util.ArrayDeque;
import java.util.Deque;

public final class BookingCleanup {

    private final BookingApiClient client;
    private final String token;
    private final Deque<Integer> bookingIds = new ArrayDeque<>();

    public BookingCleanup(BookingApiClient client, String token) {
        this.client = client;
        this.token = token;
    }

    public void register(int bookingId) {
        bookingIds.push(bookingId);
    }

    public void markDeleted(int bookingId) {
        bookingIds.remove(bookingId);
    }

    public int registeredCount() {
        return bookingIds.size();
    }

    public void clean() {
        ApiClientException cleanupFailure = null;
        while (!bookingIds.isEmpty()) {
            int bookingId = bookingIds.pop();
            ApiResponse response = client.deleteBooking(bookingId, token);
            if (response.getStatusCode() != 201 && response.getStatusCode() != 200) {
                ApiClientException failure = new ApiClientException(
                        "Cleanup failed for booking " + bookingId + " with HTTP " + response.getStatusCode());
                if (cleanupFailure == null) {
                    cleanupFailure = failure;
                } else {
                    cleanupFailure.addSuppressed(failure);
                }
            }
        }
        if (cleanupFailure != null) {
            throw cleanupFailure;
        }
    }
}
