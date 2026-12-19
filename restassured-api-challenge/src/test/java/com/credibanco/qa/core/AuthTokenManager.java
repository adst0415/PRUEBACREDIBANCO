package com.credibanco.qa.core;

import com.credibanco.qa.api.AuthApi;
import com.credibanco.qa.config.EnvironmentConfig;
import com.credibanco.qa.models.AuthRequest;
import com.credibanco.qa.models.AuthResponse;
import java.util.concurrent.atomic.AtomicReference;

public class AuthTokenManager {
  private final AuthApi authApi;
  private final AtomicReference<String> cachedToken = new AtomicReference<>();

  public AuthTokenManager(AuthApi authApi) {
    this.authApi = authApi;
  }

  public String getToken() {
    String existing = cachedToken.get();
    if (existing != null && !existing.isBlank()) {
      return existing;
    }
    synchronized (this) {
      existing = cachedToken.get();
      if (existing == null || existing.isBlank()) {
        existing = fetchFreshAuthResponse().getToken();
        cachedToken.set(existing);
      }
      return existing;
    }
  }

  public AuthResponse fetchFreshAuthResponse() {
    AuthRequest credentials = AuthRequest.builder()
        .username(EnvironmentConfig.getUsername())
        .password(EnvironmentConfig.getPassword())
        .build();

    AuthResponse authResponse = authApi.createToken(credentials)
        .then()
        .log().ifValidationFails()
        .spec(ResponseSpecFactory.okJsonSpec())
        .extract()
        .as(AuthResponse.class);

    if (authResponse.getToken() == null || authResponse.getToken().isBlank()) {
      throw new IllegalStateException("La respuesta de /auth no devolvio un token valido");
    }
    return authResponse;
  }
}