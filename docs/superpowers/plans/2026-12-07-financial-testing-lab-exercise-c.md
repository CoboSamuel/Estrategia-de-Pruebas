# Financial Testing Lab — Ejercicio C Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Implementar un consumidor de `POST /payments/authorize`, generar un contrato Pact con casos aprobado/rechazado y probar el mismo cliente contra WireMock en casos aprobado, rechazado, error del proveedor y estado HTTP inesperado.

**Architecture:** `PaymentClient` define el puerto del consumidor. `HttpPaymentClient` usa `RestClient` y un `baseUrl` inyectable para no depender de Internet. `PaymentAuthorizationRequest` y `PaymentAuthorizationResponse` son records JSON. `PaymentProviderException` normaliza respuestas no exitosas o inválidas. `PaymentClientPactTest` genera el contrato del consumidor con el mock server de Pact; `PaymentClientWireMockTest` usa una instancia WireMock con puerto dinámico para probar el comportamiento HTTP simulado. No se afirmará verificación de un proveedor externo real.

**Tech Stack:** Java 21, Spring Boot 3.5.16, `spring-boot-starter-web`, Pact JVM consumer JUnit 5 4.7.5, WireMock 3.13.2, JUnit 5 y AssertJ.

**Spec:** `docs/superpowers/specs/2026-12-07-financial-testing-lab-exercise-c-spec.md`

## Global Constraints

- El endpoint del ejercicio es `POST /payments/authorize`.
- Los cuerpos usan la propuesta del enunciado: `transactionId`, `amount`, `currency`; respuesta `authorizationId`, `status`.
- Estas estructuras pertenecen al ejercicio; no representan una API externa verificada.
- `BigDecimal` representa el monto.
- Pact verifica método, ruta, header, cuerpo, respuesta y los casos aprobado/rechazado del consumidor.
- WireMock simula aprobado, rechazado, error del proveedor y respuesta HTTP inesperada sin Internet.
- Pact y WireMock tienen responsabilidades distintas y no se sustituirán entre sí.
- Los pacts se escriben en `pacts/` y no se incluirán credenciales ni reportes temporales.
- No ejecutar commits, push ni tags; el usuario realiza el commit manual.
- No comenzar una fase posterior; C es la última fase de implementación antes de la validación general.

## Review Focus

- El cliente serializa `100.00` como número JSON y envía `Content-Type: application/json`.
- El cliente interpreta `APPROVED` y `DECLINED` sin depender de una red real.
- Los códigos no exitosos producen `PaymentProviderException` con código HTTP.
- Pact genera un archivo real con dos interacciones.
- WireMock verifica el request recibido y devuelve respuestas controladas.
- La configuración Maven pasa `pact.rootDir` al JVM de Surefire para generar pacts de forma reproducible.

### Task 1: Especificación y dependencias

**Files:**
- Create: `docs/superpowers/specs/2026-12-07-financial-testing-lab-exercise-c-spec.md`
- Modify: `pom.xml`

- [x] **Step 1: Write the Exercise C specification**

Document the proposed request/response, the distinction between Pact and WireMock, the error policy and evidence requirements.

- [x] **Step 2: Add only the required dependencies**

Add Spring Web for `RestClient`, Pact consumer JUnit 5 `4.7.5`, WireMock `3.13.2`, and Surefire system properties for `pact.rootDir` and `buildDirectory`.

- [x] **Step 3: Verify dependency resolution**

Run Maven test compilation before the new C classes exist and record actual resolution results.

### Task 2: TDD for the HTTP client and WireMock behavior

**Files:**
- Create: `src/test/java/com/financial/payment/PaymentClientWireMockTest.java`
- Create: `src/main/java/com/financial/payment/PaymentAuthorizationRequest.java`
- Create: `src/main/java/com/financial/payment/PaymentAuthorizationResponse.java`
- Create: `src/main/java/com/financial/payment/PaymentProviderException.java`
- Create: `src/main/java/com/financial/payment/PaymentClient.java`
- Create: `src/main/java/com/financial/payment/HttpPaymentClient.java`

- [x] **Step 1: Write WireMock tests first**

Use a dynamic-port WireMock JUnit 5 extension. Cover approved, declined, provider 503 and unexpected 404. Verify the request JSON and headers where relevant.

- [x] **Step 2: Run the focused tests to verify RED**

Run the WireMock test selector before production classes exist; expected result is compilation failure.

- [x] **Step 3: Implement the minimal HTTP client**

Implement records, the client port, `RestClient` adapter and domain exception. Catch HTTP/client failures and preserve the provider status when available.

- [x] **Step 4: Run WireMock tests to verify GREEN**

Run the focused WireMock suite and record the real result.

### Task 3: Pact consumer contract

**Files:**
- Create: `src/test/java/com/financial/payment/PaymentClientPactTest.java`
- Inspect/Create: `pacts/financial-testing-lab-consumer-payments-provider.json`

- [x] **Step 1: Define approved and declined interactions**

Use Pact JUnit 5 annotations and a `PactDslJsonBody` for the proposed request/response. The test must call `HttpPaymentClient` against Pact’s mock server.

- [x] **Step 2: Run the Pact test and inspect the generated contract**

Run the Pact test selector, verify the two interactions and inspect the JSON file. Do not claim provider verification.

- [x] **Step 3: Run WireMock and Pact together**

Run both focused classes and confirm that Pact generation and WireMock simulation coexist without Internet access.

### Task 4: Document C and prepare final manual commit

**Files:**
- Create: `docs/ejercicio-c-pact-wiremock.md`
- Modify: `README.md`
- Modify: `docs/GUIA_DESARROLLO_LOCAL.md`

- [x] **Step 1: Record actual Pact and WireMock results**

Document test counts, generated pact path, interactions, HTTP error behavior and any warnings.

- [x] **Step 2: Specify evidence captures**

Describe exact instructions for `C01_Contrato_Pact.png`, `C02_Archivo_Pact.png`, `C03_WireMock_Aprobado.png`, `C04_WireMock_Rechazado.png` and `C05_Pruebas_Contratos.png`. Do not create screenshots.

- [x] **Step 3: Run the complete project suite**

Run `mvn -B -ntp test` and record the actual total across A, B and C.

- [x] **Step 4: Review status and prepare manual commits**

Run `git status --short --branch` and `git diff --check`, then provide commands that add only C source, tests, pacts, POM and public docs. Do not run them.

## Completion gate

Exercise C is complete only when Pact generates the approved/rejected contract, WireMock passes all behavior cases, the full project suite passes, documentation contains real results and the user receives manual commit commands. Stop there for final validation and wait for confirmation.
