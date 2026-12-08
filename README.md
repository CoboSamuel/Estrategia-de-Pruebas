# Estrategia de Pruebas

## Financial Testing Lab

Deber universitario de la asignatura Estrategia de Pruebas. El laboratorio demuestra, de forma reproducible, cómo se diseñan y verifican pruebas unitarias, pruebas de integración y pruebas de contratos en un contexto financiero.

## Estado actual

La Fase 1 de preparación y los Ejercicios A y B están completados técnicamente y sincronizados. El Ejercicio C también está implementado y verificado técnicamente; queda pendiente únicamente el commit manual del usuario para sus cambios. La aplicación base, las pruebas unitarias, el análisis de mutaciones, las pruebas de integración y las pruebas de contratos fueron verificados.

## Objetivo académico

El proyecto se desarrollará por fases:

- Ejercicio A: `CommissionService`, JUnit 5, Mockito con una dependencia real y Mutation Testing con PIT — completado técnicamente.
- Ejercicio B: `TransactionRepository`, `@DataJpaTest`, H2 y PostgreSQL real mediante Testcontainers — completado técnicamente.
- Ejercicio C: contrato Pact para `POST /payments/authorize` y simulación HTTP con WireMock — completado técnicamente.

No se inventarán reglas de comisión ni resultados de pruebas que no hayan sido ejecutados.

## Tecnologías

- Java 21.
- Spring Boot 3.5.16.
- Maven.
- JUnit 5 mediante `spring-boot-starter-test`.
- Git.
- PIT Maven Plugin 1.30.1 y pitest-junit5-plugin 1.2.3 para el Ejercicio A.
- Spring Data JPA.
- H2 en runtime para el panel local y para la suite embebida.
- PostgreSQL 16 y Testcontainers 1.21.4 para la suite real.
- Docker Desktop para las fases que usen Testcontainers.
- Pact JVM Consumer JUnit 5 4.7.5 para el contrato del consumidor.
- WireMock 3.13.2 mediante `wiremock-jetty12` para simular el proveedor HTTP.

La Fase 1 mantuvo deliberadamente el POM mínimo. Los Ejercicios A y B agregaron PIT, JPA, H2, PostgreSQL y Testcontainers; el Ejercicio C agrega Spring Web, Pact y WireMock.

## Requisitos previos

- JDK 21.
- Maven 3.6.3 o superior.
- Git.
- Docker Desktop iniciado para la suite PostgreSQL de B. Pact y WireMock de C ejecutan servidores simulados dentro de la JVM.

En el entorno usado durante esta fase, Maven funcionó con:

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn --version
```

Si `JAVA_HOME` ya está configurado en el sistema, basta con ejecutar los comandos Maven normalmente.

## Panel local de demostración

El proyecto incluye un panel web para probar manualmente los tres ejercicios y ejecutar una comprobación automática de demostración. Su guía completa está en [docs/demo-dashboard.md](docs/demo-dashboard.md).

### 1. Activar el panel

Abre PowerShell en la raíz del repositorio. Si todavía no estás allí, usa la ruta de tu copia local:

```powershell
Set-Location 'C:\ruta\a\Estrategia de Pruebas'
```

En este equipo, la ruta es:

```powershell
Set-Location 'C:\Users\samue\OneDrive\Desktop\Deberes\Estrategia de Pruebas'
```

Configura Java 21 y arranca Spring Boot:

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
java -version
mvn -B -ntp spring-boot:run
```

Espera el mensaje `Tomcat started on port 8081` y después visita <http://localhost:8081>. Para detener la aplicación, vuelve a esa terminal y presiona `Ctrl+C`.

El panel usa H2 en memoria, por lo que no necesita Docker para arrancar. Los datos registrados desde la página se reinician al detener la aplicación. Docker sigue siendo necesario para la prueba de PostgreSQL con Testcontainers.

Si el puerto `8081` está ocupado, arranca temporalmente en otro puerto:

```powershell
mvn -B -ntp spring-boot:run '-Dspring-boot.run.arguments=--server.port=8082'
```

En ese caso abre <http://localhost:8082>.

### 2. Probar desde la página

Con el panel abierto en el navegador:

| Ejercicio | Qué hacer | Resultado esperado |
|---|---|---|
| A - Comisión | Escribe `1000.00` y pulsa **Calcular comisión**. Repite con `1000.01`, `5000.00` y `5000.01`. | Se muestra el tramo aplicado y una comisión de `10.00`, `10.00`, `25.00` y `25.00`, respectivamente. |
| B - Transacciones | Completa referencia, monto, fecha y estado. Pulsa **Guardar transacción** y luego consulta un rango con **Buscar rango**. | Se guarda la transacción y la consulta devuelve los registros dentro de las fechas, incluyendo ambos límites. |
| C - Pago | Introduce los datos y selecciona `APPROVED` o `DECLINED`. Pulsa **Simular respuesta**. | Aparece una respuesta local simulada con el estado seleccionado. No llama a un proveedor externo. |

Para verificar errores desde la página, prueba un monto vacío, texto no numérico, un monto negativo, una referencia vacía, una fecha inválida o un rango donde `from` sea posterior a `to`. El panel debe mostrar un mensaje legible sin guardar datos inválidos.

El botón **Ejecutar smoke checks** devuelve seis comprobaciones independientes. La tarjeta C es una simulación local y muestra explícitamente que no reemplaza las pruebas Pact ni WireMock.

El botón automático comprueba seis casos del backend y debe mostrar `6/6`:

1. comisión en `1000.00`;
2. comisión en `5000.01`;
3. consulta inclusiva de transacciones;
4. persistencia del repositorio real;
5. pago simulado `APPROVED`;
6. pago simulado `DECLINED`.

Este botón no ejecuta Maven ni la suite JUnit completa. Para eso se utilizan los comandos de terminal de la siguiente sección.

## Estructura principal

```text
financial-testing-lab/
├── pom.xml
├── README.md
├── .gitignore
├── src/
│   ├── main/java/com/financial/
│   ├── main/resources/static/       # panel local
│   └── test/java/com/financial/
├── pacts/
└── docs/
    ├── demo-dashboard.md
    └── superpowers/
        ├── specs/
        └── plans/
```

La bitácora privada `docs/GUIA_DESARROLLO_LOCAL.md` existe solo en el entorno local y está excluida por `.gitignore`.

## Pruebas por terminal

Las pruebas por terminal son la evidencia académica completa. Ejecuta estos comandos desde la raíz del repositorio, en una segunda terminal si el panel continúa encendido.

### Comprobar Java y Maven

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
java -version
mvn --version
```

### Ejecutar todos los ejercicios

Este es el comando principal. Ejecuta las 45 pruebas del proyecto, incluidas las 5 pruebas de los endpoints del panel:

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn -B -ntp test
```

El resultado correcto termina con `BUILD SUCCESS` y `Tests run: 45, Failures: 0, Errors: 0, Skipped: 0`.

### Activar cada ejercicio por separado

| Ejercicio | Comando | Qué verifica |
|---|---|---|
| A | `mvn -B -ntp '-Dtest=CommissionServiceTest,TieredCommissionRatePolicyTest' test` | Cálculo, límites, redondeo, validación y colaboración Mockito. |
| B con H2 | `mvn -B -ntp '-Dtest=TransactionRepositoryH2Test' test` | Persistencia y consulta inclusiva con una base embebida. |
| B con PostgreSQL | `mvn -B -ntp '-Dtest=TransactionRepositoryPostgresTest' test` | El mismo contrato contra PostgreSQL real usando Testcontainers. Requiere Docker Desktop. |
| C con Pact | `mvn -B -ntp '-Dtest=PaymentClientPactTest' test` | Contrato del consumidor y generación del archivo Pact. |
| C con WireMock | `mvn -B -ntp '-Dtest=PaymentClientWireMockTest' test` | Respuestas aprobadas, rechazadas, 503 y 404. |
| C completo | `mvn -B -ntp '-Dtest=PaymentClientWireMockTest,PaymentClientPactTest' test` | Pact y WireMock juntos. |
| Panel | `mvn -B -ntp '-Dtest=DemoControllerTest' test` | Endpoints de comisión, validación, transacciones, pago simulado y smoke checks. |

### Mutation testing de A

Este comando no solo cuenta líneas cubiertas: modifica temporalmente el código y comprueba si los tests detectan los cambios:

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn -B -ntp clean test-compile org.pitest:pitest-maven:mutationCoverage
```

El resultado esperado es `12` mutaciones eliminadas, `0` sobrevivientes y `22/22` líneas mutadas cubiertas. El reporte HTML queda dentro de `target/pit-reports/`.

Para empaquetar:

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn -B -ntp package
```

## Ejercicio A

La implementación está en `com.financial.commission`. El detalle de reglas, tests, resultados PIT y evidencias está en [docs/ejercicio-a-commission-service.md](docs/ejercicio-a-commission-service.md).

Suite enfocada:

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn -B -ntp '-Dtest=CommissionServiceTest,TieredCommissionRatePolicyTest' test
```

Resultado real: `BUILD SUCCESS`; 23 tests, 0 fallos, 0 errores, 0 omitidas.

Mutation testing:

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn -B -ntp clean test-compile org.pitest:pitest-maven:mutationCoverage
```

Resultado real: `BUILD SUCCESS`; 12 mutaciones generadas, 12 eliminadas, 0 sobrevivientes, 0 sin cobertura y 0 equivalentes. La cobertura de líneas de clases mutadas fue `22/22 (100%)`. El reporte local observado fue `target/pit-reports/202612071700/index.html` y su XML `target/pit-reports/202612071700/mutations.xml`.

## Ejercicio B

La implementación está en `com.financial.transaction`. El detalle de la entidad, la consulta inclusiva, las pruebas H2 y PostgreSQL y las evidencias está en [docs/ejercicio-b-transaction-repository.md](docs/ejercicio-b-transaction-repository.md).

Pruebas H2:

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn -B -ntp '-Dtest=TransactionRepositoryH2Test' test
```

Resultado real: `BUILD SUCCESS`; 5 tests, 0 fallos, 0 errores, 0 omitidas.

Pruebas PostgreSQL con Testcontainers:

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn -B -ntp '-Dtest=TransactionRepositoryPostgresTest' test
```

Resultado real: `BUILD SUCCESS`; 5 tests, 0 fallos, 0 errores, 0 omitidas. Se verificó la imagen `postgres:16`, PostgreSQL `16.16`, Testcontainers `1.21.4` y conexión mediante JDBC URL dinámico.

## Ejercicio C

La implementación está en `com.financial.payment`. El detalle del consumidor HTTP, el contrato Pact, los escenarios WireMock y las evidencias está en [docs/ejercicio-c-pact-wiremock.md](docs/ejercicio-c-pact-wiremock.md).

Pact:

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn -B -ntp '-Dtest=PaymentClientPactTest' test
```

Resultado real: `BUILD SUCCESS`; 2 tests, 0 fallos, 0 errores, 0 omitidas. Se generó el contrato V4 con 2 interacciones en `pacts/financial-testing-lab-consumer-payments-provider.json`.

WireMock:

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn -B -ntp '-Dtest=PaymentClientWireMockTest' test
```

Resultado real: `BUILD SUCCESS`; 4 tests, 0 fallos, 0 errores, 0 omitidas. Se verificaron respuestas aprobada y rechazada, error `503` y estado inesperado `404`.

Pact + WireMock:

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn -B -ntp '-Dtest=PaymentClientWireMockTest,PaymentClientPactTest' test
```

Resultado real: `BUILD SUCCESS`; 6 tests, 0 fallos, 0 errores, 0 omitidas. El documento de evidencias indica qué capturas reales guardar en `evidencias/ejercicio-c/`.

## Resultados comprobados hasta ahora

| Comprobación | Resultado real |
|---|---|
| Prueba RED sin clase de aplicación | Falló con `Unable to find a @SpringBootConfiguration`, como se esperaba |
| Prueba enfocada de Ejercicio A | BUILD SUCCESS; 23 tests, 0 fallos, 0 errores, 0 omitidas |
| Suite `mvn test` inicial | BUILD SUCCESS; 24 tests, 0 fallos, 0 errores, 0 omitidas |
| `mvn package` | BUILD SUCCESS; JAR ejecutable generado en `target/` |
| PIT | BUILD SUCCESS; 12 generadas, 12 eliminadas, 0 sobrevivientes, 0 sin cobertura; líneas mutadas 22/22 |
| H2 `@DataJpaTest` | BUILD SUCCESS; 5 tests, 0 fallos, 0 errores, 0 omitidas |
| PostgreSQL Testcontainers | BUILD SUCCESS; 5 tests, 0 fallos, 0 errores, 0 omitidas; PostgreSQL 16.16 |
| Suite completa después de B | BUILD SUCCESS; 34 tests, 0 fallos, 0 errores, 0 omitidas |
| Pact consumer | BUILD SUCCESS; 2 tests, 0 fallos, 0 errores, 0 omitidas; 2 interacciones V4 generadas |
| WireMock | BUILD SUCCESS; 4 tests, 0 fallos, 0 errores, 0 omitidas |
| Pact + WireMock | BUILD SUCCESS; 6 tests, 0 fallos, 0 errores, 0 omitidas |
| Suite completa después de C | BUILD SUCCESS; 40 tests, 0 fallos, 0 errores, 0 omitidas |
| Panel local de demostración | Página HTTP, flujos A/B/C y smoke checks verificados manualmente |
| Suite completa después del panel | BUILD SUCCESS; 45 tests, 0 fallos, 0 errores, 0 omitidas |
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

Este contenedor sirve como infraestructura local de apoyo. No sustituye las pruebas exigidas con Testcontainers: en el Ejercicio B, `TransactionRepositoryPostgresTest` crea y controla su propio contenedor `postgres:16` con un puerto dinámico.

Comandos útiles:

```powershell
docker ps --filter name=financial-testing-lab-postgres
docker stop financial-testing-lab-postgres
docker start financial-testing-lab-postgres
docker logs financial-testing-lab-postgres
```

Los mensajes de advertencia de Mockito sobre auto-attach se registraron como comportamiento del entorno de pruebas; no se agregó una dependencia adicional porque no resolvía la causa y esta fase no usa mocks.

## Reportes

Los reportes temporales de Maven y PIT se generan bajo `target/`, que no se sube al repositorio. El reporte de PIT del Ejercicio A se documenta en [docs/ejercicio-a-commission-service.md](docs/ejercicio-a-commission-service.md).

## Próximo paso

La implementación llega hasta el Ejercicio C. Después de revisar los cambios, el usuario debe realizar manualmente los commits y el push. Luego corresponde ejecutar la validación general de la rúbrica; no se inicia otra fase de implementación.
