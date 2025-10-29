package com.taxibooking.service;

import com.taxibooking.model.Booking;
import com.taxibooking.model.Taxi;
import com.taxibooking.model.Customer;
import com.taxibooking.model.Driver;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Singleton implementation of BookingService using internal static class.
 * Provides basic, non-thread-safe booking operations.
 */
public class BookingServiceImpl implements BookingService {

    private final Collection<Booking> bookings = new ArrayList<>();
    private final AtomicInteger bookingIdCounter = new AtomicInteger(1);

    /** Private constructor — prevents external instantiation */
    private BookingServiceImpl() { }

    /** Internal static class for Singleton instance (lazy-loaded, thread-safe) */
    private static final class Instance {
        private static final BookingServiceImpl SERVICE = new BookingServiceImpl();
    }

    /** Returns the Singleton instance */
    public static BookingServiceImpl getInstance() {
        return Instance.SERVICE;
    }

    /** Books a taxi */
    @Override
    public void book(final Booking booking) {
        if (Objects.isNull(booking) ||
                Objects.isNull(booking.getTaxi()) ||
                Objects.isNull(booking.getCustomer())) {
            System.out.println("Invalid booking details.");
            return;
        }

        final Taxi taxi = booking.getTaxi();

        if (!taxi.isAvailable()) {
            System.out.println("Taxi ID " + taxi.getId() + " is not available.");
            return;
        }

        booking.setId(bookingIdCounter.getAndIncrement());
        bookings.add(booking);
        taxi.setAvailable(false);

        System.out.println("Booking successful! Booking ID: " + booking.getId() + ", Fare: ₹" + booking.getFare());
    }

    /** Returns all bookings */
    @Override
    public Collection<Booking> get() {
        return new ArrayList<>(bookings);
    }

    /** Returns bookings for a specific customer */
    @Override
    public Collection<Booking> get(final int customerId) {
        final Collection<Booking> customerBookings = new ArrayList<>();

        for (final Booking record : bookings) {
            final Customer customer = record.getCustomer();
            if (Objects.nonNull(customer) && customer.getId() == customerId) {
                customerBookings.add(record);
            }
        }
        return customerBookings;
    }

    /** Ends an active booking */
    @Override
    public void end(final int bookingId) {
        final Booking bookingRecord = bookings.stream()
                .filter(record -> record.getId() == bookingId && record.isActive())
                .findFirst()
                .orElse(null);

        if (Objects.nonNull(bookingRecord)) {
            Taxi taxi = bookingRecord.getTaxi();
            bookingRecord.setActive(false);
            if (Objects.nonNull(taxi)) {
                taxi.setAvailable(true);
            }
            System.out.println("Booking ID " + bookingId + " has been ended successfully.");
        } else {
            System.out.println("Booking ID not found or already completed.");
        }
    }

    /** Rates a driver or taxi */
    @Override
    public void rate(final int taxiId, final double rating) {
        final Booking bookingRecord = bookings.stream()
                .filter(record -> {
                    final Taxi taxi = record.getTaxi();
                    return Objects.nonNull(taxi) && taxi.getId() == taxiId;
                })
                .findFirst()
                .orElse(null);

        if (Objects.isNull(bookingRecord)) {
            System.out.println("Taxi not found for rating.");
            return;
        }

        final Taxi taxi = bookingRecord.getTaxi();
        final Driver driver = taxi.getDriver();

        if (Objects.nonNull(driver)) {
            driver.setRating(rating);
            System.out.println("Driver " + driver.getName() + " rated " + rating + " successfully.");
        } else {
            System.out.println("No driver assigned to this taxi.");
        }
    }
}
