package com.credibanco.qa.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

public final class EnvironmentConfig {
  private static final String ENV = System.getProperty("env", "qa").trim().toLowerCase();
  private static final Properties PROPERTIES = loadProperties(ENV);

  private EnvironmentConfig() {
  }

  private static Properties loadProperties(String env) {
    String resourcePath = "config/" + env + ".properties";
    Properties props = new Properties();
    try (InputStream is = EnvironmentConfig.class.getClassLoader().getResourceAsStream(resourcePath)) {
      if (is == null) {
        throw new IllegalArgumentException(
            "Ambiente no encontrado: '" + env + "'. Verifica que exista " + resourcePath);
      }
      props.load(is);
      return props;
    } catch (IOException ex) {
      throw new UncheckedIOException("Error leyendo " + resourcePath, ex);
    }
  }

  public static String getEnvName() {
    return ENV;
  }

  public static String getBaseUrl() {
    return getOverrideOrProperty("BOOKER_BASE_URL", "base.url");
  }

  public static String getUsername() {
    return getOverrideOrProperty("BOOKER_USERNAME", "auth.username");
  }

  public static String getPassword() {
    return getOverrideOrProperty("BOOKER_PASSWORD", "auth.password");
  }

  public static long getMaxSlaMs() {
    return Long.parseLong(getOverrideOrProperty("BOOKER_SLA_MAX_MS", "sla.max.response.ms"));
  }

  private static String getOverrideOrProperty(String envVar, String propKey) {
    String fromEnv = System.getenv(envVar);
    if (fromEnv != null && !fromEnv.isBlank()) {
      return fromEnv.trim();
    }
    String value = PROPERTIES.getProperty(propKey);
    if (value == null || value.isBlank()) {
      throw new IllegalStateException("Propiedad faltante '" + propKey + "' en ambiente " + ENV);
    }
    return value.trim();
  }
}