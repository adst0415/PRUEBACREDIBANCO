package com.credibanco.qa.tests;

import com.credibanco.qa.api.AuthApi;
import com.credibanco.qa.api.BookingApi;
import com.credibanco.qa.core.AuthTokenManager;
import com.credibanco.qa.core.ResponseSpecFactory;
import com.credibanco.qa.models.Booking;
import com.credibanco.qa.models.BookingResponse;
import com.credibanco.qa.screenplay.Actor;
import com.credibanco.qa.screenplay.BookingQuestions;
import com.credibanco.qa.screenplay.CallRestfulBooker;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeAll;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class BaseApiTest {
  private static final Logger log = LoggerFactory.getLogger(BaseApiTest.class);
  protected static final AuthTokenManager TOKEN_MANAGER = new AuthTokenManager(new AuthApi());
  protected static final BookingApi BOOKING_API = new BookingApi();

  @BeforeAll
  static void configureRestAssured() {
    RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
  }

  protected Actor qaActor(String name) {
    return Actor.named(name).whoCanUse(new CallRestfulBooker(BOOKING_API, TOKEN_MANAGER));
  }

  protected BookingResponse createIsolatedBooking(Actor actor, Booking payload) {
    return actor.asksFor(BookingQuestions.createdBooking(payload))
        .then()
        .log().ifValidationFails()
        .spec(ResponseSpecFactory.okJsonSpec())
        .extract()
        .as(BookingResponse.class);
  }

  protected void deleteQuietly(Actor actor, Integer bookingId) {
    if (bookingId == null) {
      return;
    }
    try {
      Response response = actor.asksFor(BookingQuestions.deletedBooking(bookingId));
      if (response.statusCode() != 201 && response.statusCode() != 405 && response.statusCode() != 404) {
        log.warn("Limpieza de booking {} devolvio status inesperado: {}", bookingId, response.statusCode());
      }
    } catch (Exception ex) {
      log.warn("No se pudo limpiar booking {}: {}", bookingId, ex.getMessage());
    }
  }
}