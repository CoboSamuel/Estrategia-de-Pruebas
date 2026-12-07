# Financial Testing Lab — Ejercicio B Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Implementar `Transaction` y `TransactionRepository` con Spring Data JPA, probar la misma suite de contrato con `@DataJpaTest` sobre H2 y PostgreSQL 16 mediante Testcontainers, y documentar resultados reales.

**Architecture:** `Transaction` será una entidad JPA en `com.financial.transaction`, con `BigDecimal` para dinero, `LocalDateTime` para el instante de negocio usado en los rangos de este ejercicio, `TransactionStatus` como enum persistido como texto y una referencia única. `TransactionRepository` expondrá una consulta explícita con límites inclusivos. Un contrato de pruebas abstracto contendrá los casos una sola vez; `TransactionRepositoryH2Test` y `TransactionRepositoryPostgresTest` lo ejecutarán con configuraciones separadas.

**Tech Stack:** Java 21, Spring Boot 3.5.16, Spring Data JPA, H2, PostgreSQL JDBC, Testcontainers 1.21.4 administrado por Spring Boot, JUnit 5 y AssertJ.

**Spec:** `docs/superpowers/specs/2026-12-07-financial-testing-lab-exercise-b-spec.md`

## Global Constraints

- La entidad contiene identificador, monto, fecha de transacción, estado y referencia.
- El monto usa `BigDecimal`; no usar `double` ni `float`.
- La fecha usa `LocalDateTime` porque los rangos del ejercicio representan una fecha/hora de negocio sin conversión de zona horaria.
- El rango es inclusivo en ambos extremos: `transactionDate >= from` y `transactionDate <= to`.
- `@DataJpaTest` debe probar la integración JPA, no mocks del repositorio.
- La suite de contrato se reutiliza sin copiar los métodos: H2 y PostgreSQL ejecutan los mismos tests heredados.
- PostgreSQL debe ser el contenedor de Testcontainers; el contenedor manual existente solo es apoyo local y no sustituye esta prueba.
- La prueba PostgreSQL debe conectar al JDBC URL dinámico del contenedor y crear el esquema real con Hibernate.
- No inventar resultados de PostgreSQL; documentar solo logs observados.
- No ejecutar commits, push ni tags; el usuario realiza el commit manual.
- No comenzar el Ejercicio C hasta cerrar y confirmar esta fase.

## Review Focus

- Persistencia y recuperación conservan monto, fecha, estado y referencia.
- Los registros exactamente en `from` y `to` aparecen en el resultado.
- Los registros inmediatamente antes y después quedan fuera.
- El resultado se ordena por fecha ascendente.
- El escenario sin resultados devuelve una lista vacía.
- La misma suite pasa bajo H2 y PostgreSQL 16.
- El test PostgreSQL muestra conexión al contenedor y no a H2.

### Task 1: Especificación y configuración de dependencias

**Files:**
- Create: `docs/superpowers/specs/2026-12-07-financial-testing-lab-exercise-b-spec.md`
- Modify: `pom.xml`

- [x] **Step 1: Write the Exercise B specification**

Document the entity fields, type decisions, inclusive range semantics, H2/Testcontainers strategy and evidence requirements.

- [x] **Step 2: Add only the required dependencies**

Add Spring Data JPA, H2 for the embedded slice tests, PostgreSQL JDBC for the real database driver, and Testcontainers JUnit/PostgreSQL modules using the versions managed by Spring Boot.

- [x] **Step 3: Verify dependency resolution**

Run Maven test compilation or dependency resolution before production classes exist. Record only actual output and stop if dependency compatibility fails.

### Task 2: Implement the entity and repository contract

**Files:**
- Create: `src/main/java/com/financial/transaction/Transaction.java`
- Create: `src/main/java/com/financial/transaction/TransactionStatus.java`
- Create: `src/main/java/com/financial/transaction/TransactionRepository.java`
- Create: `src/test/java/com/financial/transaction/TransactionRepositoryContractTest.java`

- [x] **Step 1: Write repository integration tests first**

Create the abstract contract with AAA tests for save/retrieve, inclusive range, outside-range exclusion, empty result and test isolation. The test class must use an injected real repository and no Mockito.

- [x] **Step 2: Run the focused tests to verify RED**

Run the H2 test selector after adding the concrete test class; expected failure is compilation or missing entity/repository before production implementation.

- [x] **Step 3: Implement the entity and explicit inclusive query**

Use JPA annotations, a generated `Long` identifier, `BigDecimal` amount precision/scale, enum string persistence, non-null fields and a JPQL query with `>=`/`<=` plus ascending date order.

### Task 3: Execute the same contract with H2 and PostgreSQL Testcontainers

**Files:**
- Create: `src/test/java/com/financial/transaction/TransactionRepositoryH2Test.java`
- Create: `src/test/java/com/financial/transaction/TransactionRepositoryPostgresTest.java`

- [x] **Step 1: Add H2 and PostgreSQL test configurations**

Annotate both concrete classes with `@DataJpaTest`; let H2 use the embedded replacement and configure PostgreSQL with `@AutoConfigureTestDatabase(replace = NONE)`, `@Testcontainers`, a static `PostgreSQLContainer<>("postgres:16")`, and `@DynamicPropertySource`.

- [x] **Step 2: Run the H2 contract**

Run the H2 class and record the actual test count and result.

- [x] **Step 3: Run the PostgreSQL contract**

Run the PostgreSQL class with Docker available. Verify the PostgreSQL container starts, Spring connects through its dynamic properties, Hibernate creates the schema, and the inherited tests pass.

- [x] **Step 4: Run the complete project suite**

Run `mvn -B -ntp test` and record the real total, including Exercise A and both database configurations.

### Task 4: Document Exercise B and prepare the manual commit

**Files:**
- Create: `docs/ejercicio-b-transaction-repository.md`
- Modify: `README.md`
- Modify: `docs/GUIA_DESARROLLO_LOCAL.md`

- [x] **Step 1: Record actual H2 and PostgreSQL evidence**

Document commands, test counts, container image, dynamic connection verification and any warnings or failures without inventing results.

- [x] **Step 2: Specify evidence captures**

Describe exact instructions for `B01_Pruebas_H2.png`, `B02_Contenedor_Postgres.png`, `B03_Pruebas_Postgres.png` and `B04_Consulta_Rango_Fechas.png`. Do not create screenshots.

- [x] **Step 3: Review the workspace**

Run `git status --short --branch`, `git diff --check` and inspect the exact files before giving manual commit commands.

- [x] **Step 4: Prepare the manual commit**

Provide commands that add only verified Exercise B source, tests, POM and public documentation. Do not run them.

## Completion gate

Exercise B is complete only when the same repository contract passes on H2 and PostgreSQL Testcontainers, the full suite passes, the connection is evidenced, documentation contains real results and the user receives manual commit commands. Stop there and wait for confirmation before Exercise C.
