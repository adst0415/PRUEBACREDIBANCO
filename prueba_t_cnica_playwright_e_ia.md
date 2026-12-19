
# Desafío Técnico: Automatización con Playwright e Integración de IA

### Stack Tecnológico Requerido
* **Lenguaje:** Java 21.
* **Core Test Library:** playwrigth.
* **Test Runner:** JUnit 5 (Jupiter) o TestNG.
* **Gestor de Dependencias:** Maven o Gradle.
* **Reporte:** Allure Framework 


## 1. Contexto y Escenario de la Prueba

**Aplicación Objetivo:** [SauceDemo](https://www.saucedemo.com/?utm_source=gemini) / [Automation Exercise](https://automationexercise.com/?utm_source=gemini) / [Restful-Booker Platform](https://automationintesting.online/?utm_source=gemini)

**Escenario de Negocio:**
Las plataformas web y e-commerce modernas presentan contenido altamente dinámico, actualizaciones repentinas en la interfaz de usuario (UI) y flujos asistidos por lenguaje natural. En este escenario, los enfoques tradicionales de automatización basados en selectores rígidos (IDs, XPaths) fallan con frecuencia debido a las variaciones en la UI o respuestas no estructuradas de las APIs.

**Objetivo:**
El candidato debe automatizar un flujo completo de compra o reserva de principio a fin, superando tres obstáculos complejos:

1. Cambios deliberados en los selectores del DOM que requieren resiliencia por parte del framework.

2. Validación de descripciones o reseñas donde el texto varía dinámicamente pero debe mantener una intención semántica o sentimiento específico.

3. Generación en tiempo real de datos sintéticos válidos para los formularios de registro o pago sin utilizar valores estáticos (*hardcoded*).

## 2. Requisitos Técnicos (Playwright Avanzado)

El proyecto debe estar desarrollado en TypeScript y demostrar dominio de las siguientes capacidades avanzadas de Playwright:

* **Custom Fixtures:** Extender el objeto `test` de Playwright para inyectar instancias personalizadas (por ejemplo: un cliente de IA encapsulado, un helper de aserciones avanzadas o un estado de sesión).

* **Intercepción de Red (Network Interception):** Capturar y modificar respuestas de la API en tiempo de ejecución (por ejemplo: simular respuestas dinámicas del backend o inyectar errores de red para probar el manejo de excepciones en la UI).

* **Configuración Global (Global Setup & Teardown):** Implementar la preservación del estado de autenticación (`storageState.json`) para omitir pasos de inicio de sesión repetitivos en las diferentes suites de prueba.

* **Observabilidad y Depuración:** Configurar el archivo `playwright.config.ts` para capturar automáticamente:

  * *Traces* completos (`trace: 'retain-on-failure'`).

  * Capturas de pantalla (`screenshot: 'only-on-failure'`).

  * Grabación de video (`video: 'retain-on-failure'`).

  * Reporte HTML detallado.

## 3. Retos de Integración con Inteligencia Artificial

El candidato debe integrar la API de un LLM (OpenAI, Anthropic) o un modelo alojado localmente mediante API REST/SDK (por ejemplo, Ollama) para resolver **al menos dos (2)** de los siguientes desafíos dentro de la suite de pruebas:

### Opción A: Selectores Auto-reparables (Self-Healing Selectors)

Implementar un mecanismo de respaldo (*fallback*): Si un localizador estándar falla con un `TimeoutError`, el framework extrae la estructura actual del DOM o el árbol de accesibilidad del contenedor objetivo, lo envía al LLM y solicita el selector CSS/XPath actualizado más probable para completar la interacción sin detener la ejecución.

### Opción B: Aserciones Semánticas con IA (Semantic AI Assertions)

Desarrollar una aserción personalizada del tipo `expectAI(actualText, expectedIntent)` que envíe el texto de la UI a la API de IA para verificar si el contenido cumple con la intención semántica esperada (por ejemplo: confirmar que un mensaje de confirmación de compra contiene el resumen y tono adecuados, en lugar de realizar una coincidencia exacta de cadenas de texto).

### Opción C: Generación Sintética de Datos de Prueba

Diseñar una utilidad basada en IA que genere payloads o datos de entrada válidos y no deterministas (por ejemplo: nombres reales, formatos de dirección válidos según el país objetivo, instrucciones de entrega específicas o perfiles de usuario según el escenario).

## 4. Instrucciones de Configuración y Ejecución

### Requisitos Previos

* Node.js v18 LTS o superior.

* Gestor de paquetes: NPM / PNPM / Yarn.

* API Key válida para el proveedor de IA elegido (OpenAI, Anthropic, etc.) o una instancia local de Ollama en ejecución.

### Pasos de Configuración Local y Empresarial

1. **Clonar el repositorio e instalar dependencias:**

   ```
   git clone <URL_DEL_REPOSITORIO>
   cd playwright-ai-challenge
   npm install
   npx playwright install --with-deps
   
   ```

2. **Configurar Variables de Entorno:**
   Copiar el archivo de entorno de ejemplo y establecer las credenciales correspondientes:

   ```
   cp .env.example .env
   
   ```

   Editar el archivo `.env`:

   ```
   AI_PROVIDER=openai # openai | anthropic | ollama
   AI_API_KEY=tu_api_key_aqui
   AI_MODEL=gpt-4o-mini # o modelo equivalente
   BASE_URL=https://www.saucedemo.com
   
   ```

3. **Ejecutar las Pruebas:**

   * Ejecución en modo sin cabeza (*headless*):

     ```
     npx playwright test
     
     ```

   * Ejecución en modo interfaz (*UI Mode*):

     ```
     npx playwright test --ui
     
     ```

   * Ver el reporte HTML:

     ```
     npx playwright show-report
     
     ```



### Entregables
1. **Repositorio público (GitHub / GitLab):** Código fuente completo con historial de commits limpio.
2. **Reporte de Ejecución:** Proyecto configurado con Allure u otro framework, incluyendo captura de peticiones/respuestas adjuntas al reporte.
3. **Archivo `README.md`:** Deberá incluir:
   * Requisitos previos de instalación (Java 21, Maven).
   * Comandos de consola para ejecutar las pruebas por entorno
   *Archivo `.env.example` documentado (sin claves secretas expuestas).
   * Resumen en el archivo `README.md` explicando qué opciones de IA se implementaron y las instrucciones para ejecutarlas.

