# Financial Testing Lab — Ejercicio A Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Implementar `CommissionService` con tramos confirmados, pruebas unitarias JUnit 5 + Mockito, límites y redondeo, y Mutation Testing reproducible con PIT.

**Architecture:** `CommissionService` recibirá una dependencia de dominio `CommissionRatePolicy`, que separa la selección del tramo de la aritmética. `TieredCommissionRatePolicy` contendrá la tabla confirmada; las pruebas de `CommissionService` usarán Mockito para aislar y verificar la interacción con esa política, mientras las pruebas de la política real cubrirán los límites. Ambos componentes usarán `BigDecimal` y AAA.

**Tech Stack:** Java 21, Spring Boot 3.5.16, JUnit 5, AssertJ/JUnit assertions de `spring-boot-starter-test`, PIT Maven Plugin 1.30.1 y `pitest-junit5-plugin` 1.2.3.

**Spec:** `docs/superpowers/specs/2026-12-07-financial-testing-lab-exercise-a-spec.md`

## Global Constraints

- La tabla de comisiones confirmada es plana, no progresiva.
- `0.00` a `1000.00` inclusive usa `1.00%`.
- Mayor que `1000.00` y hasta `5000.00` inclusive usa `0.80%`.
- Mayor que `5000.00` usa `0.50%` sin límite superior.
- `1000.00` debe producir `10.00`.
- El cálculo usa `BigDecimal`; no usar `double` ni `float`.
- El resultado se redondea a dos decimales con `RoundingMode.HALF_UP`.
- Monto cero devuelve `0.00`.
- Monto negativo lanza `IllegalArgumentException`.
- Entrada nula lanza `NullPointerException`.
- Usar Mockito únicamente para aislar la dependencia real `CommissionRatePolicy`; no mockear la clase bajo prueba ni usar mocks artificiales sin comportamiento.
- No inventar estadísticas PIT; registrar únicamente los resultados reales.
- No ejecutar commits, push ni tags; el usuario realiza el commit manual.
- No comenzar el Ejercicio B hasta cerrar y confirmar esta fase.

## Review Focus

- Comparaciones exactas en `1000.00`, `1000.01`, `5000.00` y `5000.01`; cada límite debe seleccionar el tramo correcto.
- Valores inmediatamente inferiores a los límites (`999.99` y `4999.99`) deben conservar el tramo anterior y redondear correctamente.
- Puntos medios de redondeo (`0.50` y `1.50`) deben demostrar `HALF_UP` sin depender de escala accidental de `BigDecimal`.
- Montos con más de dos decimales deben calcular primero y redondear solo el resultado final.
- Nulo y negativo deben producir errores explícitos, sin devolver valores silenciosos.

---

### Task 1: Especificación executable y pruebas RED de la política y CommissionService

**Files:**
- Create: `docs/superpowers/specs/2026-12-07-financial-testing-lab-exercise-a-spec.md`
- Create: `src/test/java/com/financial/commission/CommissionServiceTest.java`
- Create: `src/test/java/com/financial/commission/TieredCommissionRatePolicyTest.java`

**Interfaces:**
- Consumes: la tabla de comisiones confirmada por el usuario.
- Produces: la especificación trazable y suites RED que definen `CommissionService.calcular(BigDecimal)` y `TieredCommissionRatePolicy.rateFor(BigDecimal)` antes de existir producción.

- [x] **Step 1: Write the Exercise A specification**

Document the confirmed tiers, inclusivity, flat-rate behavior, `HALF_UP`, null/negative behavior, the professor's `1000.00 -> 10.00` example, and the explicit use of Mockito to isolate `CommissionRatePolicy` without mocking the class under test.

- [x] **Step 2: Write the failing unit tests in AAA form**

Create `CommissionServiceTest` with a Mockito mock of `CommissionRatePolicy`. Stub the policy to return `1.00%` for arithmetic tests and verify `rateFor(monto)` is called exactly once. Use these behavior names and assertions:

- `calcular_monto_dentro_del_primer_tramo`: `500.00` → `5.00`.
- `calcular_en_el_limite_superior_del_primer_tramo`: `1000.00` → `10.00`.
- `calcular_inmediatamente_antes_del_limite_de_mil`: `999.99` → `10.00`.
- `calcular_inmediatamente_despues_del_limite_de_mil`: `1000.01` → `8.00`.
- `calcular_en_el_limite_superior_del_segundo_tramo`: `5000.00` → `40.00`.
- `calcular_inmediatamente_antes_del_limite_de_cinco_mil`: `4999.99` → `40.00`.
- `calcular_inmediatamente_despues_del_limite_de_cinco_mil`: `5000.01` → `25.00`.
- `calcular_cero`: `0.00` → `0.00`.
- `calcular_redondeo_half_up_en_primer_punto_medio`: `0.50` → `0.01`.
- `calcular_redondeo_half_up_en_segundo_punto_medio`: `1.50` → `0.02`.
- `calcular_monto_con_mas_de_dos_decimales_redondea_el_resultado`: `100.005` → `1.00`.
- `calcular_no_redondea_el_monto_antes_de_multiplicar`: `0.499` at `1.00%` → `0.00`.
- `calcular_monto_negativo_lanza_excepcion`: `-0.01` → `IllegalArgumentException`.
- `calcular_entrada_nula_lanza_excepcion`: `null` → `NullPointerException`.

Create `TieredCommissionRatePolicyTest` with a real policy instance and these tier behaviors: `0.00`, `500.00`, `999.99`, `1000.00` return `1.00%`; `1000.01`, `4999.99`, `5000.00` return `0.80%`; `5000.01` returns `0.50%`. Use `compareTo` or AssertJ `isEqualByComparingTo` for monetary assertions so scale does not obscure value equality. Keep Arrange, Act and Assert visible in every test.

- [x] **Step 3: Run the focused tests to verify RED**

Run:

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn -B -ntp -Dtest=CommissionServiceTest test
```

Expected: compilation/test failure because `CommissionService`, `CommissionRatePolicy` and `TieredCommissionRatePolicy` do not exist yet. Do not implement production code before observing this failure.

### Task 2: Implement the tier policy and CommissionService with Mockito isolation

**Files:**
- Create: `src/main/java/com/financial/commission/CommissionService.java`
- Create: `src/main/java/com/financial/commission/CommissionRatePolicy.java`
- Create: `src/main/java/com/financial/commission/TieredCommissionRatePolicy.java`
- Test: `src/test/java/com/financial/commission/CommissionServiceTest.java`
- Test: `src/test/java/com/financial/commission/TieredCommissionRatePolicyTest.java`

**Interfaces:**
- Consumes: the failing Mockito-based service tests and real policy boundary tests.
- Produces: `public BigDecimal calcular(BigDecimal monto)` plus the injectable policy interface and its real tiered implementation.

- [x] **Step 1: Implement the policy contract and real tier table after RED**

Create `CommissionRatePolicy` with `BigDecimal rateFor(BigDecimal monto)`. Implement `TieredCommissionRatePolicy` with explicit constants for `1000.00`, `5000.00`, `0.01`, `0.008` and `0.005`, using `compareTo` and the confirmed inclusivity rules.

- [x] **Step 2: Implement the minimal service after RED**

Implement `CommissionService(CommissionRatePolicy ratePolicy)` and `calcular(BigDecimal monto)`. Validate null and negative inputs, ask the policy for one rate, multiply the full amount by that rate, and call `setScale(2, RoundingMode.HALF_UP)` once on the final commission. Do not duplicate tier comparisons in the service.

- [x] **Step 3: Run the focused unit suite to verify GREEN**

Run the same focused Maven command from Task 1. Expected: all CommissionService and tier-policy tests pass with zero failures, errors or skips, and Mockito verification confirms the policy is called once by the service.

- [x] **Step 4: Run the complete project test suite**

Run:

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn -B -ntp test
```

Expected: the original context test plus all CommissionService, Mockito interaction and tier-policy tests pass.

### Task 3: Configure and run PIT against CommissionService

**Files:**
- Modify: `pom.xml`
- Inspect: `target/pit-reports/`

**Interfaces:**
- Consumes: green unit tests, `CommissionService` and `TieredCommissionRatePolicy`.
- Produces: reproducible HTML/XML PIT reports limited to CommissionService and its tests.

- [x] **Step 1: Add explicit PIT plugin configuration**

Add `org.pitest:pitest-maven:1.30.1` to the build plugins with the `org.pitest:pitest-junit5-plugin:1.2.3` plugin dependency, target classes `com.financial.commission.*`, target tests `com.financial.commission.*Test`, output formats `HTML` and `XML`, and timestamped reports. Do not set an artificial mutation threshold.

- [x] **Step 2: Run mutation testing**

Run:

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn -B -ntp clean test-compile org.pitest:pitest-maven:mutationCoverage
```

Expected: BUILD SUCCESS or a documented PIT failure with its real cause, and a report under `target/pit-reports/` containing the generated, killed, survived and no-coverage mutation results.

- [x] **Step 3: Inspect the HTML/XML report**

Record the actual report path, mutation counts, killed mutations, surviving mutations, no-coverage mutations and any equivalent-looking mutations. Do not infer a percentage without reading the report.

### Task 4: Strengthen tests from PIT findings and document Exercise A

**Files:**
- Modify: `src/test/java/com/financial/commission/CommissionServiceTest.java`
- Create: `docs/ejercicio-a-commission-service.md`
- Modify: `README.md`
- Modify: `docs/GUIA_DESARROLLO_LOCAL.md`

**Interfaces:**
- Consumes: the actual PIT report from Task 3.
- Produces: final tests, a justified mutation analysis and the evidence instructions for Exercise A.

- [x] **Step 1: Classify every surviving or uncovered mutation**

For each result, classify it as killed, surviving, no coverage, equivalent-looking or configuration/tooling issue. For a meaningful surviving mutation, write the smallest missing behavior test first and run it RED against the mutation-sensitive implementation before changing production code.

- [x] **Step 2: Re-run the focused tests and PIT after any test improvement**

Run the focused suite, the complete suite and the same PIT command. Compare the real before/after counts; do not claim 100% unless the report proves it.

- [x] **Step 3: Write the Exercise A report**

Document the business table, flat-rate decision, BigDecimal/rounding policy, AAA examples, how Mockito isolates and verifies `CommissionRatePolicy`, commands, report location, actual PIT statistics, survivors and their justification.

- [x] **Step 4: Update README and private guide**

Add only verified Exercise A commands/results to the public README. Put detailed errors, decisions and evidence status in the ignored private guide.

- [x] **Step 5: Review status and prepare the manual commit**

Review `git status --short --branch`, `git diff --check` and the exact file list. Provide commands for the user to commit the Exercise A implementation and documentation; do not run them.

## Completion gate

Exercise A is complete only when the unit suite, full project suite and PIT run have real results recorded, the required evidence instructions are delivered, the workspace diff is reviewed, and the user receives the manual commit commands. Stop there and wait for confirmation before Exercise B.
