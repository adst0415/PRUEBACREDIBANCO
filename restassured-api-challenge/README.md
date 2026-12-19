# Rest Assured API Automation Challenge (Restful-Booker)

Framework de automatizacion de APIs REST construido en **Java 21**, **Rest Assured 5.5**, **JUnit 5 (paralelo)**, **Maven**, **Jackson**, **Lombok**, **Datafaker** y **Allure**.

## Arquitectura

* **Patron hibrido Screenplay + API Object + Builder:**
  * `screenplay/`: `Actor`, `Performable`, `Question`, `CallRestfulBooker`, `BookingTasks`, `BookingQuestions`.
  * `api/`: `AuthApi` y `BookingApi` (separacion limpia de contratos HTTP).
  * `models/` y `builders/`: DTOs con Lombok `@Builder` y `BookingDataFactory` (`ThreadLocal<Faker>`).
  * `core/`: `RequestSpecFactory`, `ResponseSpecFactory`, `AuthCookieFilter` y `AuthTokenManager` (cache thread-safe).
  * `config/`: `EnvironmentConfig` con lectura de `config/<env>.properties` y sobrescritura por variables de entorno (`BOOKER_BASE_URL`, `BOOKER_USERNAME`, `BOOKER_PASSWORD`, `BOOKER_SLA_MAX_MS`).
* **Nota tecnica sobre Escenario 3:** El endpoint publico `GET /booking` de Restful-Booker unicamente retorna `bookingid` (no incluye `totalprice`). La prueba extrae los IDs con Groovy GPath, crea dos reservas aisladas (alta y baja), consulta el subconjunto sin bucles `for` en Java y aplica `findAll { it.totalprice > 300 }.bookingid` con `JsonPath` antes de mapear a `Booking.class`.
* **Seguridad:** No hay tokens hardcodeados. El token se genera en tiempo de ejecucion via `/auth` y se inyecta con `AuthCookieFilter`.

## Requisitos previos

* **Java 21 (JDK)** configurado en `JAVA_HOME`.
* **Apache Maven 3.9+** disponible en `PATH`.
* Conexion a internet hacia `https://restful-booker.herokuapp.com`.

## Ejecucion por entorno

```powershell
# PowerShell - Ambiente QA (por defecto)
mvn clean test "-Denv=qa"

# PowerShell - Ambiente DEV
mvn clean test "-Denv=dev"
```

## Reporte Allure

```powershell
mvn allure:serve
```

Los resultados crudos se generan en `target/allure-results` e incluyen cada peticion y respuesta adjunta automaticamente mediante `AllureRestAssured`.
