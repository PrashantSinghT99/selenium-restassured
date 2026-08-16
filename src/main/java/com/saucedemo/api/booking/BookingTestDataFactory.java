package com.saucedemo.api.booking;

import com.saucedemo.api.contracts.Booking;
import com.saucedemo.api.contracts.BookingDates;

import java.time.LocalDate;
import java.util.UUID;

public final class BookingTestDataFactory {

    private BookingTestDataFactory() {
    }

    public static Booking uniqueBooking() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        LocalDate checkin = LocalDate.now().plusDays(14);
        return new Booking(
                "Auto-" + suffix,
                "Worker-" + Thread.currentThread().getId(),
                150,
                true,
                new BookingDates(checkin.toString(), checkin.plusDays(3).toString()),
                "Breakfast");
    }

    public static Booking updatedBooking(Booking original) {
        return new Booking(
                original.firstname(),
                original.lastname(),
                original.totalprice() + 25,
                original.depositpaid(),
                original.bookingdates(),
                "Breakfast and late checkout");
    }
}
