package com.credibanco.qa.api;

import static io.restassured.RestAssured.given;

import com.credibanco.qa.core.RequestSpecFactory;
import com.credibanco.qa.models.AuthRequest;
import io.restassured.response.Response;

public class AuthApi {
  private static final String AUTH_PATH = "/auth";

  public Response createToken(AuthRequest request) {
    return given()
        .spec(RequestSpecFactory.baseSpec())
        .body(request)
        .when()
        .post(AUTH_PATH);
  }
}