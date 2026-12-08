# Financial Testing Lab Demo Dashboard Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Agregar un panel web local para probar manualmente A, B y C y ejecutar una batería automática de demostración sin reemplazar las suites académicas.

**Architecture:** Spring Boot servirá un frontend estático desde `src/main/resources/static`. Controladores bajo `/api/demo` expondrán la lógica real de comisión y repositorio, una simulación explícita de pago y un endpoint de smoke checks. H2 en memoria estará disponible solo al arrancar la aplicación local; PostgreSQL, Pact y WireMock conservarán sus alcances de prueba.

**Tech Stack:** Java 21, Spring Boot 3.5.16, Spring Web, Spring Data JPA, H2 runtime para demo, JUnit 5, MockMvc, HTML/CSS/JavaScript sin framework.

**Spec:** `docs/superpowers/specs/2026-12-07-financial-testing-lab-demo-dashboard-design.md`

## Global Constraints

- No ejecutar Maven desde el navegador ni usar `ProcessBuilder`.
- No afirmar que la simulación del panel reemplaza Pact o WireMock.
- No conectar con proveedores externos.
- No modificar las reglas de negocio ya verificadas.
- Mantener en verde la suite existente de 40 pruebas y agregar las 5 pruebas del panel.
- El botón automático ejecuta checks de demostración en backend, no la suite JUnit completa.
- No ejecutar `git add`, `git commit`, `git push` ni tags; el usuario conserva esos pasos.

## Review Focus

- Monto nulo, vacío, negativo y no numérico deben producir error legible en A.
- Fechas inválidas o rango invertido deben producir error legible en B.
- El estado de transacción y la referencia deben validarse antes de persistir.
- La simulación C debe mostrar explícitamente que su respuesta no es Pact/WireMock.
- El smoke endpoint debe devolver checks independientes y no ocultar un fallo parcial.

### Task 1: Configuración de demo y contratos REST

**Files:**
- Modify: `pom.xml`
- Create: `src/main/resources/application.properties`
- Create: `src/main/java/com/financial/demo/DemoErrorResponse.java`
- Create: `src/main/java/com/financial/demo/DemoExceptionHandler.java`
- Create: `src/test/java/com/financial/demo/DemoControllerTest.java`

- [x] **Step 1: Write failing endpoint tests**

Test that the demo application exposes the commission, transaction and payment routes and returns JSON errors for invalid input.

- [x] **Step 2: Run `DemoControllerTest` to verify RED**

Expected: compilation or endpoint failure because the demo controllers do not exist.

- [x] **Step 3: Add runtime H2 configuration and common error response**

Keep H2 available for local application startup and use `@RestControllerAdvice` for readable `400` responses.

- [x] **Step 4: Run focused tests and verify GREEN**

Run `mvn -B -ntp '-Dtest=DemoControllerTest' test`.

### Task 2: Manual commission and transaction flows

**Files:**
- Create: `src/main/java/com/financial/demo/CommissionDemoController.java`
- Create: `src/main/java/com/financial/demo/TransactionDemoController.java`
- Create: `src/main/java/com/financial/demo/CommissionDemoRequest.java`
- Create: `src/main/java/com/financial/demo/CommissionDemoResponse.java`
- Create: `src/main/java/com/financial/demo/TransactionDemoRequest.java`
- Create: `src/main/java/com/financial/demo/TransactionDemoResponse.java`
- Modify: `src/test/java/com/financial/demo/DemoControllerTest.java`

- [x] **Step 1: Add failing tests for commission calculation and transaction range search**

Use the real `CommissionService`, `TieredCommissionRatePolicy` and `TransactionRepository`; assert valid responses and validation errors.

- [x] **Step 2: Run focused tests to verify RED**

Expected: missing controller or route behavior.

- [x] **Step 3: Implement the minimal controllers and DTOs**

Commission uses `BigDecimal`; transaction creation uses the existing entity and repository; range query uses the existing inclusive repository method.

- [x] **Step 4: Run focused tests and verify GREEN**

Run the demo controller selector and confirm the existing repository tests still pass.

### Task 3: Payment simulation and automatic smoke checks

**Files:**
- Create: `src/main/java/com/financial/demo/PaymentDemoController.java`
- Create: `src/main/java/com/financial/demo/SmokeDemoController.java`
- Create: `src/main/java/com/financial/demo/PaymentDemoRequest.java`
- Create: `src/main/java/com/financial/demo/PaymentDemoResponse.java`
- Create: `src/main/java/com/financial/demo/SmokeCheckResponse.java`
- Modify: `src/test/java/com/financial/demo/DemoControllerTest.java`

- [x] **Step 1: Add failing tests for approved/declined simulation and smoke response**

Assert that the payment response is clearly marked as simulated and that smoke checks report independent statuses.

- [x] **Step 2: Run focused tests to verify RED**

Expected: missing payment and smoke endpoints.

- [x] **Step 3: Implement simulation and smoke checks**

Use existing domain services and repository behavior. Keep the C simulation separate from Pact/WireMock and return check names, status and detail.

- [x] **Step 4: Run focused tests and verify GREEN**

Run `mvn -B -ntp '-Dtest=DemoControllerTest' test`.

### Task 4: Frontend and documentation

**Files:**
- Create: `src/main/resources/static/index.html`
- Create: `src/main/resources/static/app.js`
- Create: `src/main/resources/static/styles.css`
- Modify: `README.md`
- Create: `docs/demo-dashboard.md`

- [x] **Step 1: Add frontend smoke test expectations to documentation**

Document the URL, controls, sample values and the distinction between demo smoke checks and JUnit/Pact/WireMock.

- [x] **Step 2: Implement the static dashboard**

Provide three cards for A, B and C plus an automatic test card. Show success/error messages without external libraries.

- [x] **Step 3: Start the application and verify manual flows**

Run `mvn -B -ntp spring-boot:run`, open `http://localhost:8080`, exercise each card and capture actual results if needed.

- [x] **Step 4: Run the complete project suite**

Run `mvn -B -ntp test` and verify the original 40 tests plus the new demo tests pass.

### Completion gate

The dashboard is complete when the app starts, all three manual cards work, the automatic button reports green checks, documentation explains the difference from the academic suites, and the complete Maven suite is green. Stop before any commit and wait for the user's manual Git commands.
