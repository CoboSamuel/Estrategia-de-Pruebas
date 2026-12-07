# Financial Testing Lab

Proyecto universitario para la asignatura Diseño y Arquitectura de Software. El objetivo es demostrar, de forma reproducible, cómo se diseñan y verifican pruebas unitarias, pruebas de integración y pruebas de contratos en un contexto financiero.

## Estado actual

La Fase 1 de preparación está completada técnicamente y queda pendiente únicamente el commit manual del usuario. La aplicación base, la prueba de contexto, la compilación y el empaquetado fueron verificados.

Los ejercicios A, B y C todavía no están implementados.

## Objetivo académico

El proyecto se desarrollará por fases:

- Ejercicio A: `CommissionService`, JUnit 5, Mockito cuando exista una dependencia real y Mutation Testing con PIT.
- Ejercicio B: `TransactionRepository`, `@DataJpaTest`, H2 y PostgreSQL real mediante Testcontainers.
- Ejercicio C: contrato Pact para `POST /payments/authorize` y simulación HTTP con WireMock.

No se inventarán reglas de comisión ni resultados de pruebas que no hayan sido ejecutados.

## Tecnologías

- Java 21.
- Spring Boot 3.5.16.
- Maven.
- JUnit 5 mediante `spring-boot-starter-test`.
- Git.
- Docker Desktop para las fases que usen Testcontainers.

La Fase 1 mantiene deliberadamente el POM mínimo: todavía no agrega JPA, bases de datos, Pact, WireMock ni PIT.

## Requisitos previos

- JDK 21.
- Maven 3.6.3 o superior.
- Git.
- Docker Desktop iniciado para las fases B y C que lo requieran.

En el entorno usado durante esta fase, Maven funcionó con:

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn --version
```

Si `JAVA_HOME` ya está configurado en el sistema, basta con ejecutar los comandos Maven normalmente.

## Estructura inicial

```text
financial-testing-lab/
├── pom.xml
├── README.md
├── .gitignore
├── src/
│   ├── main/java/com/financial/FinancialTestingApplication.java
│   └── test/java/com/financial/FinancialTestingApplicationTests.java
└── docs/
    └── superpowers/
        ├── specs/
        └── plans/
```

La bitácora privada `docs/GUIA_DESARROLLO_LOCAL.md` existe solo en el entorno local y está excluida por `.gitignore`.

## Ejecutar la prueba actual

Desde la raíz del proyecto:

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn -B -ntp test
```

Para empaquetar:

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn -B -ntp package
```

## Resultados comprobados hasta ahora

| Comprobación | Resultado real |
|---|---|
| Prueba RED sin clase de aplicación | Falló con `Unable to find a @SpringBootConfiguration`, como se esperaba |
| Prueba enfocada después de crear la aplicación | BUILD SUCCESS; 1 prueba, 0 fallos, 0 errores, 0 omitidas |
| Suite `mvn test` | BUILD SUCCESS; 1 prueba, 0 fallos, 0 errores, 0 omitidas |
| `mvn package` | BUILD SUCCESS; JAR ejecutable generado en `target/` |
| Java | OpenJDK 21.0.12.1, Eclipse Adoptium |
| Maven | Apache Maven 3.9.9 |
| Versión efectiva de Java en Maven | 21.0.12.1 |
| Git | 2.47.1.windows.1 |
| Docker CLI | 29.9.2 |
| Docker daemon | Verificado; Docker Desktop 29.9.2, contexto `desktop-linux` |

## Contenedor PostgreSQL local de apoyo

Se creó un contenedor independiente para este proyecto; no reutiliza `investigaci-n-so`:

- Nombre: `financial-testing-lab-postgres`.
- Imagen: `postgres:16`.
- Estado verificado: `healthy`.
- Host: `127.0.0.1`.
- Puerto local: `5433`.
- Base de datos: `financial_testing_lab`.
- Usuario: `financial`.
- Contraseña: configurada solo en el entorno local; no se publica en este README.

Conexión JDBC local:

```text
jdbc:postgresql://localhost:5433/financial_testing_lab
```

La contraseña local se conserva únicamente en la bitácora privada ignorada y no debe incluirse en GitHub.

Este contenedor sirve como infraestructura local de apoyo. No sustituye las pruebas exigidas con Testcontainers, que deberán crear y controlar su propio contenedor durante el Ejercicio B.

Comandos útiles:

```powershell
docker ps --filter name=financial-testing-lab-postgres
docker stop financial-testing-lab-postgres
docker start financial-testing-lab-postgres
docker logs financial-testing-lab-postgres
```

Los mensajes de advertencia de Mockito sobre auto-attach se registraron como comportamiento del entorno de pruebas; no se agregó una dependencia adicional porque no resolvía la causa y esta fase no usa mocks.

## Reportes

Los reportes temporales de Maven se generan bajo `target/`, que no se sube al repositorio. Los reportes PIT y Pact se documentarán en sus respectivas fases.

## Próximas fases

La siguiente fase será el Ejercicio A, pero solo comenzará después de que el usuario confirme que realizó los commits manuales y el push que considere necesario.
