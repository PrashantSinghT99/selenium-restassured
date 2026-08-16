package com.saucedemo.unit.api;

import com.saucedemo.api.booking.BookingTestDataFactory;
import com.saucedemo.api.contracts.Booking;
import org.testng.Assert;
import org.testng.annotations.Test;

public class BookingTestDataFactoryTest {

    @Test(invocationCount = 8, threadPoolSize = 4)
    public void createsUniqueWorkerSafeData() {
        Booking booking = BookingTestDataFactory.uniqueBooking();

        Assert.assertTrue(booking.firstname().startsWith("Auto-"));
        Assert.assertTrue(booking.lastname().startsWith("Worker-"));
        Assert.assertTrue(booking.bookingdates().checkout()
                .compareTo(booking.bookingdates().checkin()) > 0);
    }

    @Test
    public void updateChangesOnlyMutableBusinessValues() {
        Booking original = BookingTestDataFactory.uniqueBooking();
        Booking updated = BookingTestDataFactory.updatedBooking(original);

        Assert.assertEquals(updated.firstname(), original.firstname());
        Assert.assertEquals(updated.bookingdates(), original.bookingdates());
        Assert.assertEquals(updated.totalprice(), original.totalprice() + 25);
        Assert.assertNotEquals(updated.additionalneeds(), original.additionalneeds());
    }
}
