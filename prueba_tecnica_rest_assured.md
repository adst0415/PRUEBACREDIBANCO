# PRUEBA TÉCNICA: AUTOMATIZACIÓN DE APIS REST 

** 
**Enfoque:** Rest Assured + Java 21 + Maven + Patron de Diseño Screenplay 

---

## 1. Contexto y Arquitectura Requerida

El objetivo de esta prueba es diseñar un framework de automatización desde cero que evalúe patrones de diseño avanzados, legibilidad, escalabilidad y buenas prácticas en la automatización de servicios REST.

El framework debe construirse bajo el **API Object Pattern** combinado con el **Builder Pattern** (Lombok) para la generación de objetos de prueba, garantizando una clara separación entre los contratos de las peticiones, los datos y la capa de aserciones.

### Stack Tecnológico Requerido
* **Lenguaje:** Java 21.
* **Core Test Library:** Rest Assured 5.x+.
* **Test Runner:** JUnit 5 (Jupiter) o TestNG.
* **Gestor de Dependencias:** Maven o Gradle.
* **Mapeo de Datos:** Jackson Databind.
* **Reporte:** Allure Framework o ExtentReports.
* **Lombok:** Para reducir código de relleno (*boilerplate*) en DTOs/POJOs.

### Requisitos de Arquitectura
* **Gestión de Entornos:** Manejo de URLs base y credenciales mediante archivos de configuración (`application.conf`, `config.properties` o `env.yaml`). El framework debe permitir cambiar de ambiente desde la línea de comandos (ej. `-Denv=qa`).
* **Seguridad y Red:** Utilizar únicamente la API pública provista. No almacenar tokens hardcodeados en el código fuente.

---

## 2. API de Trabajo

Utilizaremos **Restful-Booker** (`https://restful-booker.herokuapp.com/apidoc/index.html`), una API pública orientada a la gestión de reservas de hotel que soporta flujos completos de CRUD y autenticación vía Token/Cookie.

| Método | Endpoint | Descripción |
| :--- | :--- | :--- |
| `POST` | `/auth` | Generación de token de autenticación. |
| `POST` | `/booking` | Creación de una nueva reserva. |
| `GET` | `/booking/{id}` | Consulta de detalles de una reserva. |
| `GET` | `/booking` | Filtrado de reservas por parámetros de consulta (*Query Params*). |
| `PUT` | `/booking/{id}` | Actualización completa de reserva (Requiere Auth Token). |
| `DELETE` | `/booking/{id}` | Eliminación de reserva (Requiere Auth Token). |

---

## 3. Escenarios de Pruebas a Automatizar

Se deben implementar 5 casos de prueba automatizados independientes que demuestren el dominio avanzado de Rest Assured:

### Escenario 1: Autenticación Dinámica y Reutilización de Sesión
1. Consumir `/auth` enviando las credenciales predeterminadas (`admin` / `password123`).
2. Deserializar la respuesta a un POJO y extraer el `token`.
3. Reutilizar dinámicamente este token mediante un *Filter* de Rest Assured o la inyección del header `Cookie: token=<val>` en peticiones subsecuentes de modificación (`PUT` / `DELETE`).

### Escenario 2: Creación de Payload Dinámico mediante Builder Pattern
1. Construir el cuerpo de solicitud para `/booking` utilizando un **POJO con Lombok (`@Builder`)**, asegurando que los campos como `firstname`, `lastname`, `totalprice` y `bookingdates` se generen dinámicamente (puedes apoyarte en la librería *JavaFaker*).
2. Evitar el uso de JSONs estáticos hardcodeados o strings manipuladas a mano.
3. Validar un `200 OK` y deserializar la respuesta al objeto `BookingResponse` para verificar la coherencia de los datos enviados contra los retornados.

### Escenario 3: Serialización, Deserialización y Groovy Path Expressions
1. Obtener la lista general de reservas consumiendo `GET /booking`.
2. Utilizar **Groovy path expressions / JsonPath** dentro de Rest Assured para:
   * Filtrar reservas cuya propiedad `totalprice` sea mayor a un umbral específico.
   * Extraer un subconjunto de IDs sin iterar mediante bucles `for` en Java.
3. Consultar uno de los IDs filtrados y mapear la respuesta anidada a una clase Java tipada (`Booking.class`).

### Escenario 4: Validaciones Avanzadas (Contract, SLA & Security Headers)
1. Ejecutar una consulta `GET /booking/{id}` sobre una reserva existente.
2. Validar que la respuesta cumpla estrictamente con el contrato esperado mediante **JSON Schema Validation** (`matchesJsonSchemaInClasspath`).
3. Assert del tiempo de respuesta: la petición debe responder en un tiempo inferior a **2000 ms** (`time(lessThan(...))`).
4. Validar la presencia de headers de seguridad o servidor en la respuesta (`Content-Type: application/json; charset=utf-8`).

### Escenario 5: Manejo Negativo y Edge Cases
1. Intentar actualizar una reserva con `PUT /booking/{id}` sin enviar el token de autenticación (o enviando un token caducado/inválido).
2. Validar el Status Code `403 Forbidden`.
3. Intentar consultar una reserva con un ID inexistente (ej. `9999999`) y verificar la respuesta esperada (`404 Not Found`).

---

## 4. Criterios de Evaluación y Entregables

### Criterios de Calidad de Código
* **Clean Code & SOLID:** Nombres descriptivos, métodos pequeños, principio de responsabilidad única en las clases de servicio.
* **DRY (Don't Repeat Yourself):** Reutilización de especificaciones de petición y respuesta (`RequestSpecBuilder` / `ResponseSpecBuilder`).
* **Ejecución Paralela:** El proyecto debe estar configurado para ejecutar los tests de forma concurrente/paralela (TestNG Parallel Execution o JUnit 5 Parallel Execution).
* **Logs & Debugging:** Configuración de logs en Rest Assured (`log().ifValidationFails()`) para facilitar el diagnóstico de fallos.

### Entregables
1. **Repositorio público (GitHub / GitLab):** Código fuente completo con historial de commits limpio.
2. **Reporte de Ejecución:** Proyecto configurado con Allure u otro framework, incluyendo captura de peticiones/respuestas adjuntas al reporte.
3. **Archivo `README.md`:** Deberá incluir:
   * Requisitos previos de instalación (Java 21, Maven).
   * Comandos de consola para ejecutar las pruebas por entorno (ej. `mvn clean test -Denv=qa`).
   * Comando para generar y abrir el reporte de pruebas localmente (`mvn allure:serve`).