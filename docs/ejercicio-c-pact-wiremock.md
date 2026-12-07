# Ejercicio C — Pact y WireMock

## Estado

Implementación y verificación técnica completadas. El commit y el push quedan bajo responsabilidad manual del usuario. No se afirma verificación contra un proveedor externo real: Pact y WireMock ejecutan servidores simulados dentro de las pruebas.

## Diseño

El consumidor se modela con el puerto `PaymentClient` y el adaptador `HttpPaymentClient`. El adaptador usa `RestClient` con un `baseUrl` inyectable, por lo que las pruebas no dependen de Internet ni de una URL externa.

El contrato del ejercicio usa el endpoint propuesto `POST /payments/authorize` con esta estructura:

```json
{
  "transactionId": "TX-001",
  "amount": 100.00,
  "currency": "USD"
}
```

La respuesta contiene `authorizationId` y `status`. Los valores de las pruebas son fixtures académicos del proyecto; no representan un contrato externo verificado.

Pact comprueba las expectativas contractuales del consumidor y genera un archivo versionable. WireMock simula respuestas HTTP controladas para comportamiento aprobado, rechazado y errores del proveedor. Son responsabilidades complementarias.

## Archivos principales

- `src/main/java/com/financial/payment/PaymentClient.java`
- `src/main/java/com/financial/payment/HttpPaymentClient.java`
- `src/main/java/com/financial/payment/PaymentAuthorizationRequest.java`
- `src/main/java/com/financial/payment/PaymentAuthorizationResponse.java`
- `src/main/java/com/financial/payment/PaymentProviderException.java`
- `src/test/java/com/financial/payment/PaymentClientPactTest.java`
- `src/test/java/com/financial/payment/PaymentClientWireMockTest.java`
- `pacts/financial-testing-lab-consumer-payments-provider.json`

## Casos implementados

### Pact

`PaymentClientPactTest` define dos interacciones V4:

| Interacción | Request | Response | Resultado |
| --- | --- | --- | --- |
| approved payment authorization | `POST /payments/authorize`, `TX-APPROVED`, `100.00 USD` | `200`, `AUTH-APPROVED`, `APPROVED` | Verde |
| declined payment authorization | `POST /payments/authorize`, `TX-DECLINED`, `100.00 USD` | `200`, `AUTH-DECLINED`, `DECLINED` | Verde |

El archivo generado contiene 2 interacciones, consumidor `financial-testing-lab-consumer`, proveedor `payments-provider` y especificación Pact `4.0`.

### WireMock

`PaymentClientWireMockTest` usa un puerto dinámico y cubre:

- respuesta aprobada `200`;
- respuesta rechazada `200`;
- error del proveedor `503`, convertido en `PaymentProviderException` con código `503`;
- estado inesperado `404`, convertido en `PaymentProviderException` con código `404`.

Los casos aprobado y rechazado verifican el cuerpo JSON recibido. El caso aprobado también verifica que se hizo exactamente una solicitud.

La variante Maven usada es `org.wiremock:wiremock-jetty12:3.13.2`, porque el entorno resolvió Jetty 12 para WireMock 3.13.2. La clase de prueba usa `WireMockExtension` con puerto dinámico.

## Verificaciones ejecutadas

### Compilación de dependencias

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn -B -ntp -DskipTests test-compile
```

Resultado: `BUILD SUCCESS`; Maven resolvió Spring Web, Pact JUnit 5 `4.7.5` y WireMock `3.13.2`.

### Fase RED de WireMock

Antes de crear las clases de producción se ejecutó el selector de WireMock. El resultado fue un fallo de compilación por las clases de consumidor inexistentes, como esperaba el ciclo TDD.

Después de crear el cliente, el primer arranque reveló que el artefacto `org.wiremock:wiremock:3.13.2` no encontraba un `HttpServerFactory` compatible con Jetty 11 en este classpath. Se cambió al módulo oficial `org.wiremock:wiremock-jetty12:3.13.2` y la suite pasó.

### WireMock

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn -B -ntp '-Dtest=PaymentClientWireMockTest' test
```

Resultado real: `BUILD SUCCESS`; 4 tests, 0 failures, 0 errors, 0 skipped.

### Pact

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn -B -ntp '-Dtest=PaymentClientPactTest' test
```

Resultado real: `BUILD SUCCESS`; 2 tests, 0 failures, 0 errors, 0 skipped. La primera versión del test usaba el DSL legado con una firma `RequestResponsePact`; Pact JUnit 5 `4.7.5` exigió la firma pública `V4Pact` con `PactBuilder`. Se ajustó la prueba y volvió a pasar.

Archivo generado:

```text
pacts/financial-testing-lab-consumer-payments-provider.json
```

### Pact + WireMock

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn -B -ntp '-Dtest=PaymentClientWireMockTest,PaymentClientPactTest' test
```

Resultado real: `BUILD SUCCESS`; 6 tests, 0 failures, 0 errors, 0 skipped.

Durante Pact se mostró el aviso informativo de métricas anónimas de la librería. Durante WireMock se mostró el aviso de una clase Jetty obsoleta y el cliente reintentó una respuesta `503` antes de que la prueba verificara la excepción de dominio; ninguno impidió el resultado verde.

### Suite completa del proyecto

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn -B -ntp test
```

Resultado real: `BUILD SUCCESS`; 40 tests, 0 failures, 0 errors, 0 skipped. Incluye las suites unitarias de A, H2 y PostgreSQL/Testcontainers de B, y las 6 pruebas de C.

## Política de errores

- HTTP no exitoso: `PaymentProviderException` conserva el código HTTP.
- Respuesta vacía o fallo de interpretación/conectividad: `PaymentProviderException` usa código `-1`.
- La implementación no hace llamadas a Internet durante las pruebas.

## Evidencias requeridas

No se han creado capturas falsas. Guardar capturas reales en `evidencias/ejercicio-c/`:

| Archivo | Qué debe mostrar |
| --- | --- |
| `C01_Contrato_Pact.png` | Ejecución de `PaymentClientPactTest` con `BUILD SUCCESS` y 2 tests correctos. |
| `C02_Archivo_Pact.png` | `pacts/financial-testing-lab-consumer-payments-provider.json` abierto, mostrando consumidor, proveedor y las 2 interacciones. |
| `C03_WireMock_Aprobado.png` | Prueba o código WireMock del caso `200` aprobado, cuerpo de respuesta y resultado verde. |
| `C04_WireMock_Rechazado.png` | Prueba o código WireMock del caso `200` rechazado, cuerpo de respuesta y resultado verde. |
| `C05_Pruebas_Contratos.png` | Ejecución conjunta de Pact + WireMock con `BUILD SUCCESS` y 6 tests correctos. |

Las capturas deben corresponder a ejecuciones reales y no deben editarse para alterar resultados. Los casos `503` y `404` pueden mostrarse adicionalmente en la misma evidencia de WireMock o en una captura complementaria.

## Referencias técnicas consultadas

- [Pact JVM Consumer JUnit 5](https://docs.pact.io/implementation_guides/jvm/consumer/junit5)
- [Pact JVM](https://github.com/pact-foundation/pact-jvm)
- [WireMock con Jetty 12](https://wiremock.org/docs/jetty-12/)
- [WireMock JUnit Jupiter](https://wiremock.org/docs/junit-jupiter/)
