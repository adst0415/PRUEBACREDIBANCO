# Desafio Tecnico: Automatizacion con Playwright e Integracion de IA

Framework de automatizacion E2E sobre **SauceDemo** (`https://www.saucedemo.com`) construido con **Playwright + TypeScript**, Page Object Model, Custom Fixtures, intercepcion de red, manejo global de sesion (`storageState.json`), reporte Allure/HTML e integracion con LLM (OpenAI, Anthropic u Ollama local).

> **Nota sobre el stack:** El encabezado del enunciado menciona Java 21 / Maven, pero los requisitos tecnicos y comandos de ejecucion de las secciones 2 y 4 especifican **TypeScript y Node.js v18+**. Esta solucion se implementa siguiendo dichos requisitos en TypeScript + Allure Framework.

## Requisitos previos

* **Node.js v18 LTS o superior** (probado en `v24.15.0`).
* **NPM**.
* **API Key** de OpenAI o Anthropic, o una instancia local de **Ollama** en ejecucion.

## Instalacion

```powershell
npm install
npx playwright install chromium
Copy-Item .env.example .env
```

## Variables de entorno (`.env.example`)

Edita `.env` con tus credenciales locales (archivo excluido en `.gitignore`):

| Variable | Descripcion | Ejemplo |
| :--- | :--- | :--- |
| `AI_PROVIDER` | Proveedor LLM (`openai`, `anthropic` o `ollama`) | `openai` |
| `AI_API_KEY` | Clave API del proveedor (no requerida en `ollama`) | `tu_api_key_aqui` |
| `AI_MODEL` | Modelo LLM a invocar | `gpt-4o-mini` |
| `OLLAMA_BASE_URL` | URL base cuando `AI_PROVIDER=ollama` | `http://localhost:11434` |
| `BASE_URL` | URL de la aplicacion objetivo | `https://www.saucedemo.com` |
| `SAUCE_USER` | Usuario para autenticacion global | `standard_user` |
| `SAUCE_PASS` | Contrasena para autenticacion global | `secret_sauce` |

## Opciones de IA implementadas (3 de 3)

1. **Opcion A - Selectores Auto-reparables (`src/ai/selfHealing.ts`):** Si un localizador falla por `TimeoutError`, sanitiza y recorta el DOM actual, consulta al LLM para obtener un selector CSS actualizado, adjunta la evidencia al reporte y reintenta la interaccion.
2. **Opcion B - Aserciones Semanticas (`src/ai/semanticAssertions.ts`):** Implementa `expectAI(actualText, expectedIntent)` para validar el significado e intencion del mensaje de confirmacion de compra en formato JSON estructurado (`passed`, `reason`, `confidence`).
3. **Opcion C - Generacion Sintetica de Datos (`src/ai/dataGenerator.ts`):** Solicita en tiempo real datos no deterministas de cliente (nombre, apellido, codigo postal y nota de entrega) sin valores *hardcodeados*.

## Capacidades avanzadas de Playwright

* **Custom Fixtures (`src/fixtures/testFixtures.ts`):** Extiende `test` para inyectar `aiClient`, `inventoryPage`, `checkoutPage`, `expectSemantic` y `generateCustomer`.
* **Global Setup & Teardown (`src/setup/`):** Realiza el login una sola vez y guarda `storageState.json`; al finalizar la suite lo elimina.
* **Intercepcion de Red (`tests/network-interception.spec.ts`):** Modifica respuestas reales (`route.fetch()` + `route.fulfill()`), bloquea recursos graficos (`route.abort()`) e inyecta errores HTTP `500` simulados para validar resiliencia de la UI.
* **Observabilidad (`playwright.config.ts`):** Configurado con `trace: 'retain-on-failure'`, `screenshot: 'only-on-failure'`, `video: 'retain-on-failure'`, reporte HTML y `allure-playwright`.

## Ejecucion por entorno y pruebas

```powershell
npx playwright test
$env:BASE_URL="https://www.saucedemo.com"; $env:AI_PROVIDER="ollama"; $env:AI_MODEL="qwen2.5:3b"; npx playwright test
npm run test:network
npm run test:ui
```

## Reportes

```powershell
npm run report:html
npm run report:allure
```