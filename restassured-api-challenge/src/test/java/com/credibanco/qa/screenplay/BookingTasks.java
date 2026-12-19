package com.credibanco.qa.screenplay;

import com.credibanco.qa.core.ResponseSpecFactory;

public final class BookingTasks {
  private BookingTasks() {
  }

  public static Performable deleteBookingExpectingCreated(int bookingId) {
    return actor -> actor.asksFor(BookingQuestions.deletedBooking(bookingId))
        .then()
        .log().ifValidationFails()
        .spec(ResponseSpecFactory.createdSpec());
  }
}