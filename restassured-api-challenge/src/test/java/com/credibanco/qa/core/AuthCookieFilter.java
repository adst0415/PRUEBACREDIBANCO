package com.credibanco.qa.core;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import java.util.function.Supplier;

public class AuthCookieFilter implements Filter {
  private final Supplier<String> tokenSupplier;

  public AuthCookieFilter(Supplier<String> tokenSupplier) {
    this.tokenSupplier = tokenSupplier;
  }

  @Override
  public Response filter(
      FilterableRequestSpecification requestSpec,
      FilterableResponseSpecification responseSpec,
      FilterContext ctx) {
    requestSpec.removeHeader("Cookie");
    requestSpec.header("Cookie", "token=" + tokenSupplier.get());
    return ctx.next(requestSpec, responseSpec);
  }
}