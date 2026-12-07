# Financial Testing Lab — Fase 1 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Dejar preparado un proyecto Maven/Spring Boot de un solo módulo con Java 21, una prueba inicial verde, documentación base y un repositorio Git local aislado del repositorio padre.

**Architecture:** Monolito modular sencillo con paquetes futuros `commission`, `transaction` y `payment`. La Fase 1 solo crea el arranque de Spring Boot y la infraestructura mínima de pruebas; no implementa lógica financiera ni integraciones externas.

**Tech Stack:** Java 21, Spring Boot 3.5.16, Maven 3.6.3+, JUnit 5 mediante `spring-boot-starter-test`, Git y Docker Desktop para verificación del entorno.

**Spec:** `docs/superpowers/specs/2026-12-07-financial-testing-lab-phase-1-design.md`

## Global Constraints

- Java 21 es obligatorio.
- Maven y Spring Boot son obligatorios.
- La carpeta de trabajo está vacía; el repositorio GitHub remoto también está vacío.
- La rama inicial será `main`, alineada con el repositorio remoto.
- La bitácora privada no debe subirse a GitHub.
- Los commits y el push los realizará manualmente el usuario.
- Docker debe estar iniciado para las fases que ejecuten Testcontainers; la Fase 1 no debe depender de un contenedor.
- No implementar `CommissionService` ni inventar sus tramos o porcentajes.
- No implementar `TransactionRepository`, Testcontainers, Pact, WireMock ni el cliente de pagos en esta fase.
- No publicar cambios, crear commits ni modificar el historial desde el agente.

## Review Focus

- La versión efectiva de Java usada por Maven debe ser 21 y no otra instalación del sistema; se verifica con `java --version`, `mvn --version` y `mvn help:evaluate -Dexpression=java.version`.
- Maven debe resolver el parent y los starters sin depender de un IDE específico; se verifica con `mvn test` desde la raíz del proyecto.
- La prueba de contexto debe localizar exactamente una configuración `@SpringBootConfiguration`; se verifica con una prueba cuyo único comportamiento es `contextLoads`.
- La bitácora privada y `target/` no deben aparecer en el estado de Git; se verifica con `git status --short --ignored` y una comprobación explícita de `.gitignore`.
- La disponibilidad de Docker debe registrarse separadamente de la compilación; se verifica con `docker info` y no se presenta como exitosa si el daemon no responde.

---

### Task 1: Aislar el repositorio local y registrar la línea base

**Files:**
- Create: `.git/` through `git init -b main` (repository metadata, not committed)
- Modify: `.git/config` through `git remote add origin https://github.com/CoboSamuel/Estrategia-de-Pruebas.git`
- Inspect: current workspace contents and the parent repository status

**Interfaces:**
- Consumes: empty workspace and the remote URL supplied by the user.
- Produces: a local Git repository on branch `main`, with `origin` configured and no commit created.

- [ ] **Step 1: Confirm the workspace is safe to initialize**

Run:

```powershell
Get-Location
Get-ChildItem -Force
Test-Path .git
git rev-parse --show-toplevel 2>$null
```

Expected: the current path is `C:\Users\samue\OneDrive\Desktop\Deberes\Estrategia de Pruebas`, the project folder has no project files, and there is no local `.git` directory. Do not use the parent repository for this project.

- [ ] **Step 2: Initialize the local repository without creating history**

Run:

```powershell
git init -b main
git remote add origin https://github.com/CoboSamuel/Estrategia-de-Pruebas.git
git remote -v
git branch --show-current
git status --short --branch
```

Expected: `origin` points to the supplied repository, the branch is `main`, and Git reports an unborn branch with no staged files.

- [ ] **Step 3: Record the baseline in the private guide after the guide exists**

The exact Git commands and their real output will be added to `docs/GUIA_DESARROLLO_LOCAL.md` in Task 3. No commit or push is performed here.

### Task 2: Create the minimal Maven/Spring Boot application and prove the test can fail

**Files:**
- Create: `pom.xml`
- Create: `src/test/java/com/financial/FinancialTestingApplicationTests.java`
- Create: `src/main/java/com/financial/FinancialTestingApplication.java`

**Interfaces:**
- Consumes: Java 21 and Maven 3.6.3 or later.
- Produces: Maven coordinates `com.financial:financial-testing-lab:0.0.1-SNAPSHOT`, an executable Spring Boot entry point, and a JUnit 5 context test.

- [ ] **Step 1: Create the minimal Maven configuration**

Create `pom.xml` with:

- Parent `org.springframework.boot:spring-boot-starter-parent:3.5.16`.
- `groupId` `com.financial`.
- `artifactId` `financial-testing-lab`.
- Version `0.0.1-SNAPSHOT`.
- Java property `21`.
- `org.springframework.boot:spring-boot-starter` as the runtime starter.
- `org.springframework.boot:spring-boot-starter-test` with test scope.
- `org.springframework.boot:spring-boot-maven-plugin`.

Do not add JPA, database, Pact, WireMock, PIT or web dependencies in this phase; those belong to the phase that first needs them.

- [ ] **Step 2: Write the initial context test before the application class**

Create `FinancialTestingApplicationTests` in package `com.financial`:

```java
@SpringBootTest
class FinancialTestingApplicationTests {

    @Test
    void contextLoads() {
    }
}
```

- [ ] **Step 3: Run the focused test to verify the expected red state**

Run:

```powershell
mvn -Dtest=FinancialTestingApplicationTests test
```

Expected: FAIL because Maven cannot find a `@SpringBootConfiguration` yet. If Maven itself does not respond or dependency resolution fails, record that environment failure separately and fix the tool invocation before interpreting the test result.

- [ ] **Step 4: Implement the minimal Spring Boot entry point**

Create `com.financial.FinancialTestingApplication` with `@SpringBootApplication` and a `public static void main(String[] args)` that calls `SpringApplication.run(FinancialTestingApplication.class, args)`.

- [ ] **Step 5: Run the focused test to verify green**

Run:

```powershell
mvn -Dtest=FinancialTestingApplicationTests test
```

Expected: PASS with one test executed and no disabled tests.

- [ ] **Step 6: Run the complete current test suite**

Run:

```powershell
mvn test
```

Expected: BUILD SUCCESS and the same context test passing. No exercise A, B or C code should exist yet.

### Task 3: Add repository hygiene and the two initial documents

**Files:**
- Create: `.gitignore`
- Create: `README.md`
- Create: `docs/GUIA_DESARROLLO_LOCAL.md`
- Modify: `docs/superpowers/specs/2026-12-07-financial-testing-lab-phase-1-design.md`

**Interfaces:**
- Consumes: the actual project coordinates and test output from Task 2.
- Produces: public project documentation, an ignored private development log, and clean repository exclusions.

- [ ] **Step 1: Create `.gitignore` before recording the private guide**

Include exclusions for `/target/`, IDE metadata (`.idea/`, `*.iml`, `.vscode/`), operating-system files, generated PIT reports under `target/`, and the exact private path `docs/GUIA_DESARROLLO_LOCAL.md`. Do not ignore `README.md`, source code, `pom.xml`, the design/plan documents, or future evidence images by broad pattern.

Keep the approved design document synchronized with the implementation decision by recording that Spring Boot `3.5.16` is the selected base version for Java 21.

- [ ] **Step 2: Create the initial README without invented results**

Document the project name, academic purpose, current Phase 1 scope, Java/Maven/Spring Boot prerequisites, project structure, commands to run the test suite, and a results table whose values are filled only from commands actually executed. Mark Exercises A, B and C as pending.

- [ ] **Step 3: Create the private local development guide**

Record the date, repository URL, selected architecture, files created, commands run, real outputs, errors and resolutions, evidence pending, and manual commit commands. Make clear that this file is ignored and must not be pushed.

- [ ] **Step 4: Verify ignore behavior**

Run:

```powershell
git check-ignore -v docs/GUIA_DESARROLLO_LOCAL.md
git check-ignore -v target/placeholder.txt
git status --short --ignored
```

Expected: the private guide and `target/` are ignored; source, POM, README and design/plan files remain visible as untracked files.

- [ ] **Step 5: Update the guide and README with actual verification results**

Only after Task 4, copy the real Java, Maven, Docker, Git and Maven test/package results into the documentation. Any failed or unavailable check must remain explicitly marked as pending or failed.

### Task 4: Verify the environment and build, then prepare the manual commit

**Files:**
- Modify: `README.md`
- Modify: `docs/GUIA_DESARROLLO_LOCAL.md`
- Inspect: `git status`, `git diff --check`, `git diff --stat`

**Interfaces:**
- Consumes: the complete Phase 1 scaffold from Tasks 1–3.
- Produces: reproducible verification evidence and exact manual commit commands, with no commit or push executed by the agent.

- [ ] **Step 1: Verify tool versions**

Run:

```powershell
java --version
mvn --version
mvn help:evaluate -Dexpression=java.version -q -DforceStdout
docker --version
docker info
git --version
```

Expected: Java 21, Maven 3.6.3 or later, Docker CLI, Git and a responding Docker daemon. If `docker info` fails, report Docker as not verified and do not claim Testcontainers readiness.

- [ ] **Step 2: Verify a clean package build**

Run:

```powershell
mvn test
mvn package
```

Expected: both commands finish with BUILD SUCCESS, the context test passes, and no compilation warnings or test skips are hidden.

- [ ] **Step 3: Review the exact workspace diff**

Run:

```powershell
git status --short --branch
git diff --check
git diff --stat -- . ':!docs/GUIA_DESARROLLO_LOCAL.md'
git status --short --ignored
```

Expected: only intended Phase 1 files are present; `docs/GUIA_DESARROLLO_LOCAL.md` and generated `target/` files are ignored; no parent-repository files appear.

- [ ] **Step 4: Update the documentation with real outcomes**

Add the actual command results, errors and resolutions to the README and private guide. Add the list of evidence that still needs to be captured manually; no screenshots are generated by this phase.

- [ ] **Step 5: Prepare, but do not execute, the manual commit**

Show the user the reviewed file list and provide commands equivalent to:

```powershell
git add .gitignore pom.xml README.md src docs/superpowers/specs/2026-12-07-financial-testing-lab-phase-1-design.md docs/superpowers/plans/2026-12-07-financial-testing-lab-phase-1.md
git status --short
git commit -m "chore: initialize financial testing lab"
git push -u origin main
```

The agent must not run `git add`, `git commit` or `git push` for the user. The private guide remains ignored and is intentionally absent from these commands.

## Completion gate

Fase 1 may be reported as complete only when the actual project compiles, the initial test passes, the repository status is reviewed, the private guide is ignored, and the user has received the manual commit commands. After reporting the phase, stop and wait for the user to confirm the manual commit before starting Exercise A.
