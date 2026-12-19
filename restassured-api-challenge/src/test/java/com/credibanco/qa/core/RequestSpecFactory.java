package com.credibanco.qa.core;

import com.credibanco.qa.config.EnvironmentConfig;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import java.util.function.Supplier;

public final class RequestSpecFactory {
  private RequestSpecFactory() {
  }

  public static RequestSpecification baseSpec() {
    return new RequestSpecBuilder()
        .setBaseUri(EnvironmentConfig.getBaseUrl())
        .setContentType(ContentType.JSON)
        .addHeader("Accept", "application/json")
        .addFilter(new AllureRestAssured())
        .build();
  }

  public static RequestSpecification authenticatedSpec(Supplier<String> tokenSupplier) {
    return new RequestSpecBuilder()
        .addRequestSpecification(baseSpec())
        .addFilter(new AuthCookieFilter(tokenSupplier))
        .build();
  }

  public static RequestSpecification specWithCookieToken(String token) {
    return new RequestSpecBuilder()
        .addRequestSpecification(baseSpec())
        .addHeader("Cookie", "token=" + token)
        .build();
  }
}