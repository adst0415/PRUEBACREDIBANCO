package com.credibanco.qa.core;

import static org.hamcrest.Matchers.lessThan;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.ResponseSpecification;

public final class ResponseSpecFactory {
  private ResponseSpecFactory() {
  }

  public static ResponseSpecification okJsonSpec() {
    return new ResponseSpecBuilder()
        .expectStatusCode(200)
        .expectContentType(ContentType.JSON)
        .build();
  }

  public static ResponseSpecification createdSpec() {
    return new ResponseSpecBuilder()
        .expectStatusCode(201)
        .build();
  }

  public static ResponseSpecification okJsonWithinSla(long maxMillis) {
    return new ResponseSpecBuilder()
        .expectStatusCode(200)
        .expectContentType("application/json; charset=utf-8")
        .expectResponseTime(lessThan(maxMillis))
        .build();
  }
}