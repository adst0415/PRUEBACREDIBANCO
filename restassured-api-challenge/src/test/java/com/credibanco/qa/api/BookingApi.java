package com.credibanco.qa.api;

import static io.restassured.RestAssured.given;

import com.credibanco.qa.core.RequestSpecFactory;
import com.credibanco.qa.models.Booking;
import io.restassured.response.Response;
import java.util.function.Supplier;

public class BookingApi {
  private static final String BOOKINGS_PATH = "/booking";
  private static final String BOOKING_BY_ID_PATH = "/booking/{id}";

  public Response createBooking(Booking payload) {
    return given()
        .spec(RequestSpecFactory.baseSpec())
        .body(payload)
        .when()
        .post(BOOKINGS_PATH);
  }

  public Response getAllBookings() {
    return given()
        .spec(RequestSpecFactory.baseSpec())
        .when()
        .get(BOOKINGS_PATH);
  }

  public Response getBookingById(int bookingId) {
    return given()
        .spec(RequestSpecFactory.baseSpec())
        .pathParam("id", bookingId)
        .when()
        .get(BOOKING_BY_ID_PATH);
  }

  public Response updateBooking(int bookingId, Booking payload, Supplier<String> tokenSupplier) {
    return given()
        .spec(RequestSpecFactory.authenticatedSpec(tokenSupplier))
        .pathParam("id", bookingId)
        .body(payload)
        .when()
        .put(BOOKING_BY_ID_PATH);
  }

  public Response updateBookingWithoutAuth(int bookingId, Booking payload) {
    return given()
        .spec(RequestSpecFactory.baseSpec())
        .pathParam("id", bookingId)
        .body(payload)
        .when()
        .put(BOOKING_BY_ID_PATH);
  }

  public Response updateBookingWithToken(int bookingId, Booking payload, String token) {
    return given()
        .spec(RequestSpecFactory.specWithCookieToken(token))
        .pathParam("id", bookingId)
        .body(payload)
        .when()
        .put(BOOKING_BY_ID_PATH);
  }

  public Response deleteBooking(int bookingId, Supplier<String> tokenSupplier) {
    return given()
        .spec(RequestSpecFactory.authenticatedSpec(tokenSupplier))
        .pathParam("id", bookingId)
        .when()
        .delete(BOOKING_BY_ID_PATH);
  }
}