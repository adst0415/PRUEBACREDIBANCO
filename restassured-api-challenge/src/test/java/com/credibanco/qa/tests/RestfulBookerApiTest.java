package com.credibanco.qa.tests;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.credibanco.qa.builders.BookingDataFactory;
import com.credibanco.qa.config.EnvironmentConfig;
import com.credibanco.qa.core.ResponseSpecFactory;
import com.credibanco.qa.models.AuthResponse;
import com.credibanco.qa.models.Booking;
import com.credibanco.qa.models.BookingResponse;
import com.credibanco.qa.screenplay.Actor;
import com.credibanco.qa.screenplay.BookingQuestions;
import com.credibanco.qa.screenplay.BookingTasks;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Epic("Restful-Booker API Automation")
@Feature("Gestion de reservas CRUD y contratos")
class RestfulBookerApiTest extends BaseApiTest {
  private static final ObjectMapper MAPPER = new ObjectMapper();
  private static final int NON_EXISTENT_BOOKING_ID = 9_999_999;

  @Test
  @Story("Escenario 1: Autenticacion dinamica y reutilizacion de sesion")
  @Severity(SeverityLevel.BLOCKER)
  @DisplayName("Escenario 1: genera token via /auth y lo inyecta con Filter en PUT y DELETE")
  @Description("Deserializa /auth a AuthResponse y reutiliza el token dinamicamente via AuthCookieFilter")
  void shouldAuthenticateDynamicallyAndReuseTokenViaFilter() {
    Actor qa = qaActor("Analista QA - Auth");
    Integer bookingId = null;

    try {
      AuthResponse auth = Allure.step(
          "1. Consumir POST /auth y deserializar token",
          () -> qa.asksFor(BookingQuestions.freshAuthResponse()));
      assertAll(
          () -> assertNotNull(auth.getToken(), "El token no debe ser nulo"),
          () -> assertFalse(auth.getToken().isBlank(), "El token no debe estar vacio"));

      Booking original = BookingDataFactory.randomBooking();
      bookingId = createIsolatedBooking(qa, original).getBookingid();
      int targetId = bookingId;

      Booking updatedPayload = BookingDataFactory.randomBooking();
      Booking updated = Allure.step(
          "2. Actualizar reserva via PUT usando AuthCookieFilter",
          () -> qa.asksFor(BookingQuestions.updatedBooking(targetId, updatedPayload))
              .then()
              .log().ifValidationFails()
              .spec(ResponseSpecFactory.okJsonSpec())
              .extract()
              .as(Booking.class));

      assertEquals(updatedPayload, updated, "La reserva actualizada debe coincidir con el payload enviado");

      Allure.step(
          "3. Eliminar reserva via DELETE reutilizando token",
          () -> qa.attemptsTo(BookingTasks.deleteBookingExpectingCreated(targetId)));
      bookingId = null;
    } finally {
      deleteQuietly(qa, bookingId);
    }
  }

  @Test
  @Story("Escenario 2: Creacion de payload dinamico con Builder Pattern")
  @Severity(SeverityLevel.CRITICAL)
  @DisplayName("Escenario 2: crea reserva usando Lombok @Builder y Datafaker")
  void shouldCreateBookingUsingBuilderAndValidateCoherence() {
    Actor qa = qaActor("Analista QA - Builder");
    Integer bookingId = null;

    try {
      Booking requestPayload = Allure.step(
          "1. Construir Booking dinamico con @Builder",
          BookingDataFactory::randomBooking);

      BookingResponse created = Allure.step(
          "2. Enviar POST /booking y deserializar BookingResponse",
          () -> createIsolatedBooking(qa, requestPayload));
      bookingId = created.getBookingid();

      assertAll(
          () -> assertTrue(created.getBookingid() > 0, "bookingid debe ser positivo"),
          () -> assertEquals(requestPayload, created.getBooking(), "Los datos retornados deben coincidir"));
    } finally {
      deleteQuietly(qa, bookingId);
    }
  }

  @Test
  @Story("Escenario 3: Serializacion, deserializacion y Groovy path expressions")
  @Severity(SeverityLevel.CRITICAL)
  @DisplayName("Escenario 3: extrae y filtra reservas con Groovy GPath sin bucles for")
  void shouldFilterBookingsUsingGroovyGPathAndMapToBookingClass() {
    Actor qa = qaActor("Analista QA - Groovy");
    int threshold = 300;
    Integer highId = null;
    Integer lowId = null;

    try {
      Booking highPricePayload = BookingDataFactory.randomBookingWithPriceRange(500, 900);
      Booking lowPricePayload = BookingDataFactory.randomBookingWithPriceRange(50, 150);

      highId = createIsolatedBooking(qa, highPricePayload).getBookingid();
      lowId = createIsolatedBooking(qa, lowPricePayload).getBookingid();
      int targetHighId = highId;
      int targetLowId = lowId;

      Response listResponse = Allure.step(
          "1. Consultar lista general GET /booking",
          () -> qa.asksFor(BookingQuestions.allBookings())
              .then()
              .log().ifValidationFails()
              .spec(ResponseSpecFactory.okJsonSpec())
              .extract()
              .response());

      List<Integer> allIds = listResponse.jsonPath()
          .getList("findAll { it.bookingid != null && it.bookingid > 0 }.bookingid", Integer.class);

      assertAll(
          () -> assertTrue(allIds.contains(targetHighId), "GET /booking debe incluir la reserva de precio alto"),
          () -> assertTrue(allIds.contains(targetLowId), "GET /booking debe incluir la reserva de precio bajo"));

      List<Integer> sampleIds = Stream.concat(
              Stream.of(targetHighId, targetLowId),
              allIds.stream().filter(id -> id != targetHighId && id != targetLowId).limit(3))
          .toList();

      String enrichedJson = Allure.step(
          "2. Consultar detalles del subconjunto para evaluacion GPath",
          () -> buildEnrichedBookingsJson(qa, sampleIds));

      List<Integer> filteredIds = new JsonPath(enrichedJson)
          .getList("findAll { it.totalprice > " + threshold + " }.bookingid", Integer.class);

      assertAll(
          () -> assertTrue(filteredIds.contains(targetHighId), "Debe incluir el ID con totalprice > " + threshold),
          () -> assertFalse(filteredIds.contains(targetLowId), "No debe incluir el ID con totalprice <= " + threshold));

      Booking mappedBooking = Allure.step(
          "3. Consultar reserva filtrada y mapear a Booking.class",
          () -> qa.asksFor(BookingQuestions.bookingById(targetHighId))
              .then()
              .log().ifValidationFails()
              .spec(ResponseSpecFactory.okJsonSpec())
              .extract()
              .as(Booking.class));

      assertEquals(highPricePayload, mappedBooking, "El objeto Booking deserializado debe coincidir");
    } finally {
      deleteQuietly(qa, highId);
      deleteQuietly(qa, lowId);
    }
  }

  @Test
  @Story("Escenario 4: Validaciones avanzadas (Contract, SLA y Headers)")
  @Severity(SeverityLevel.CRITICAL)
  @DisplayName("Escenario 4: valida JSON Schema, SLA < 2000 ms y headers de respuesta")
  void shouldValidateJsonSchemaSlaAndHeaders() {
    Actor qa = qaActor("Analista QA - Contract");
    Integer bookingId = null;

    try {
      Booking payload = BookingDataFactory.randomBooking();
      bookingId = createIsolatedBooking(qa, payload).getBookingid();
      int targetId = bookingId;
      long maxSlaMs = EnvironmentConfig.getMaxSlaMs();

      Allure.step(
          "Validar contrato JSON Schema, SLA < " + maxSlaMs + " ms y headers",
          () -> {
            qa.asksFor(BookingQuestions.bookingById(targetId))
                .then()
                .log().ifValidationFails()
                .spec(ResponseSpecFactory.okJsonWithinSla(maxSlaMs))
                .header("Content-Type", equalTo("application/json; charset=utf-8"))
                .header("Server", not(emptyOrNullString()))
                .body(matchesJsonSchemaInClasspath("schemas/booking-schema.json"));
          });
    } finally {
      deleteQuietly(qa, bookingId);
    }
  }

  @Test
  @Story("Escenario 5: Manejo negativo y edge cases")
  @Severity(SeverityLevel.NORMAL)
  @DisplayName("Escenario 5: retorna 403 sin/con token invalido y 404 para ID inexistente")
  void shouldHandleUnauthorizedUpdateAndNonExistentBooking() {
    Actor qa = qaActor("Analista QA - Negative");
    Integer bookingId = null;

    try {
      BookingResponse created = createIsolatedBooking(qa, BookingDataFactory.randomBooking());
      bookingId = created.getBookingid();
      int targetId = bookingId;
      Booking newPayload = BookingDataFactory.randomBooking();

      Allure.step(
          "1. PUT sin token debe retornar 403 Forbidden",
          () -> {
            qa.asksFor(BookingQuestions.updatedBookingWithoutAuth(targetId, newPayload))
                .then()
                .log().ifValidationFails()
                .statusCode(403);
          });

      Allure.step(
          "2. PUT con token invalido debe retornar 403 Forbidden",
          () -> {
            qa.asksFor(BookingQuestions.updatedBookingWithToken(targetId, newPayload, "invalid-token-123"))
                .then()
                .log().ifValidationFails()
                .statusCode(403);
          });

      Allure.step(
          "3. GET sobre ID inexistente debe retornar 404 Not Found",
          () -> {
            qa.asksFor(BookingQuestions.bookingById(NON_EXISTENT_BOOKING_ID))
                .then()
                .log().ifValidationFails()
                .statusCode(404);
          });
    } finally {
      deleteQuietly(qa, bookingId);
    }
  }

  private String buildEnrichedBookingsJson(Actor actor, List<Integer> ids) {
    List<ObjectNode> nodes = ids.stream()
        .map(id -> {
          Response detail = actor.asksFor(BookingQuestions.bookingById(id));
          if (detail.statusCode() != 200) {
            return null;
          }
          Booking booking = detail.as(Booking.class);
          ObjectNode node = MAPPER.valueToTree(booking);
          node.put("bookingid", id);
          return node;
        })
        .filter(Objects::nonNull)
        .toList();

    try {
      return MAPPER.writeValueAsString(nodes);
    } catch (JsonProcessingException ex) {
      throw new UncheckedIOException("No se pudo serializar el subconjunto de reservas", ex);
    }
  }
}