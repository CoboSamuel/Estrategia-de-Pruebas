# Financial Testing Lab — Fase 1 Design

## Intent

Preparar un proyecto académico reproducible para demostrar pruebas unitarias, de integración y de contratos, empezando por una base Maven/Spring Boot que compile y tenga una prueba inicial ejecutable. La Fase 1 debe dejar el repositorio listo para que las fases A, B y C se implementen de forma incremental y verificable.

## Goals

- Crear un proyecto Maven de un solo módulo con Java 21 y Spring Boot.
- Configurar únicamente dependencias necesarias para las fases del enunciado.
- Crear la clase de arranque y una prueba inicial de contexto.
- Crear `.gitignore`, `README.md` inicial y la bitácora privada `docs/GUIA_DESARROLLO_LOCAL.md`.
- Ignorar la bitácora privada desde el primer momento.
- Inicializar el Git local en esta carpeta y configurar como remoto `https://github.com/CoboSamuel/Estrategia-de-Pruebas.git`, sin crear commits ni hacer push.
- Verificar con comandos reales que Java, Maven, Docker y Git están disponibles y que el proyecto compila y ejecuta su prueba inicial.

## Non-goals

- No implementar `CommissionService` ni inventar sus tramos o porcentajes.
- No implementar `TransactionRepository`, H2, PostgreSQL ni Testcontainers todavía.
- No implementar Pact, WireMock ni el cliente de pagos todavía.
- No crear frontend, microservicios ni infraestructura innecesaria.
- No tomar ni fabricar capturas de evidencia.
- No modificar el historial de Git ni publicar cambios remotamente.

## Constraints

- Java 21 es obligatorio.
- Maven y Spring Boot son obligatorios.
- La carpeta de trabajo está vacía; el repositorio GitHub remoto también está vacío.
- La rama inicial será `main`, alineada con el repositorio remoto.
- La bitácora privada no debe subirse a GitHub.
- Los commits y el push los realizará manualmente el usuario.
- Docker debe estar iniciado para las fases que ejecuten Testcontainers; la Fase 1 no debe depender de un contenedor.
- Las versiones exactas de Spring Boot y dependencias se fijarán después de verificar compatibilidad real con Java 21 y Maven, sin inventar resultados.

## Approaches considered

### A. Proyecto Maven/Spring Boot de un solo módulo — seleccionado

Un único artefacto contendrá los paquetes `commission`, `transaction` y `payment`, con pruebas organizadas por ejercicio. Es la opción más clara para una actividad universitaria de tres ejercicios relacionados, reduce configuración y permite ejecutar cada grupo de pruebas por separado.

### B. Maven multi-módulo

Separaría los ejercicios en módulos independientes. Aporta aislamiento, pero introduce más POM, configuración y puntos de fallo sin una necesidad demostrada por la rúbrica. Se descarta para evitar complejidad accidental.

### C. Trabajar usando el repositorio Git padre de la carpeta

La carpeta está dentro de `C:\Users\samue`, que Git identifica como otro repositorio con cambios ajenos. Usarlo mezclaría el proyecto con archivos personales y haría inseguros los commits. Se descarta; se usará un `.git` local propio.

## Selected architecture

La aplicación será un monolito modular sencillo con separación por dominio: `commission` para la regla pura, `transaction` para persistencia y `payment` para integración HTTP. Spring Boot solo proporcionará el arranque y la infraestructura necesaria; la lógica de negocio permanecerá testeable sin red ni estado compartido.

## Fase 1 file map

- `pom.xml`: coordenadas, Java 21, Spring Boot y dependencias iniciales.
- `src/main/java/com/financial/FinancialTestingApplication.java`: punto de entrada Spring Boot.
- `src/test/java/com/financial/FinancialTestingApplicationTests.java`: prueba mínima de contexto.
- `.gitignore`: exclusiones de Maven, IDE, sistema operativo, reportes y la bitácora privada.
- `README.md`: descripción inicial, requisitos y comandos verificados de la Fase 1.
- `docs/GUIA_DESARROLLO_LOCAL.md`: bitácora privada de decisiones, comandos, resultados y evidencias pendientes.
- `docs/superpowers/specs/2026-12-07-financial-testing-lab-phase-1-design.md`: diseño aprobado de esta fase.

## Verification

La fase solo se declarará completada después de ejecutar y registrar los resultados reales de:

```text
java --version
mvn --version
docker --version
docker info
git --version
git status --short --branch
mvn test
mvn package
```

El resultado esperado es que Java 21 y Git estén disponibles, Maven responda, Docker informe el daemon activo y Maven termine `test` y `package` correctamente. Si una herramienta no responde, se registrará como pendiente y no se presentará como verificada.

## Open decisions for later phases

- La tabla definitiva de comisiones requiere confirmación del usuario antes de implementar el servicio.
- Para la base inicial se seleccionó Spring Boot 3.5.16, compatible con Java 21; las versiones concretas de PIT, Testcontainers, Pact y WireMock se fijarán al llegar a cada fase, verificando compatibilidad con el `pom.xml` real.
- La estrategia exacta para reutilizar la suite H2/PostgreSQL se decidirá al diseñar el repositorio, evitando duplicación sin ocultar qué base de datos ejecutó cada prueba.
