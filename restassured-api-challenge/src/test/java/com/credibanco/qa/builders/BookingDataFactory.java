package com.credibanco.qa.builders;

import com.credibanco.qa.models.Booking;
import com.credibanco.qa.models.BookingDates;
import java.time.LocalDate;
import java.util.Locale;
import net.datafaker.Faker;

public final class BookingDataFactory {
  private static final ThreadLocal<Faker> FAKER =
      ThreadLocal.withInitial(() -> new Faker(Locale.ENGLISH));

  private BookingDataFactory() {
  }

  public static Booking randomBooking() {
    return randomBookingWithPriceRange(120, 480);
  }

  public static Booking randomBookingWithPriceRange(int minPrice, int maxPrice) {
    Faker faker = FAKER.get();
    LocalDate checkIn = LocalDate.now().plusDays(faker.number().numberBetween(1, 30));
    LocalDate checkOut = checkIn.plusDays(faker.number().numberBetween(1, 14));

    return Booking.builder()
        .firstname(faker.name().firstName())
        .lastname(faker.name().lastName())
        .totalprice(faker.number().numberBetween(minPrice, maxPrice))
        .depositpaid(faker.bool().bool())
        .bookingdates(
            BookingDates.builder()
                .checkin(checkIn.toString())
                .checkout(checkOut.toString())
                .build())
        .additionalneeds(
            faker.options().option("Breakfast", "Late Checkout", "Airport Transfer", "Extra Pillow"))
        .build();
  }
}