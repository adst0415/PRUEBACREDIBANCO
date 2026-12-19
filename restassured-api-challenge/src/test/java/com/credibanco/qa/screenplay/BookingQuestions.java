package com.credibanco.qa.screenplay;

import com.credibanco.qa.models.AuthResponse;
import com.credibanco.qa.models.Booking;
import io.restassured.response.Response;

public final class BookingQuestions {
  private BookingQuestions() {
  }

  public static Question<AuthResponse> freshAuthResponse() {
    return actor -> actor.api().getTokenManager().fetchFreshAuthResponse();
  }

  public static Question<Response> createdBooking(Booking payload) {
    return actor -> actor.api().getBookingApi().createBooking(payload);
  }

  public static Question<Response> allBookings() {
    return actor -> actor.api().getBookingApi().getAllBookings();
  }

  public static Question<Response> bookingById(int bookingId) {
    return actor -> actor.api().getBookingApi().getBookingById(bookingId);
  }

  public static Question<Response> updatedBooking(int bookingId, Booking payload) {
    return actor -> actor.api().getBookingApi().updateBooking(
        bookingId, payload, actor.api().getTokenManager()::getToken);
  }

  public static Question<Response> updatedBookingWithoutAuth(int bookingId, Booking payload) {
    return actor -> actor.api().getBookingApi().updateBookingWithoutAuth(bookingId, payload);
  }

  public static Question<Response> updatedBookingWithToken(int bookingId, Booking payload, String token) {
    return actor -> actor.api().getBookingApi().updateBookingWithToken(bookingId, payload, token);
  }

  public static Question<Response> deletedBooking(int bookingId) {
    return actor -> actor.api().getBookingApi().deleteBooking(
        bookingId, actor.api().getTokenManager()::getToken);
  }
}