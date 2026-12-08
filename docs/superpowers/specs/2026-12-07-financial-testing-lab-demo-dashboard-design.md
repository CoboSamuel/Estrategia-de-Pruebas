# Diseño: panel local de demostración del Financial Testing Lab

## Objetivo

Agregar un panel web local para que una persona pueda introducir valores, observar resultados y ejecutar una batería automática de demostración de los ejercicios A, B y C.

El panel será una herramienta de demostración manual. No reemplazará las suites JUnit, PIT, Pact ni WireMock que ya validan la entrega académica.

## Usuario y resultado esperado

Una persona ejecuta la aplicación Spring Boot, abre `http://localhost:8080` y encuentra tres secciones:

- **Ejercicio A - Comisión:** introduce un monto y obtiene tasa, comisión y tramo.
- **Ejercicio B - Transacciones:** registra una transacción y consulta un rango de fechas.
- **Ejercicio C - Autorización:** introduce una transacción de pago y elige una respuesta simulada aprobada o rechazada.
- **Prueba automática:** ejecuta casos representativos de A, B y C y muestra una lista de checks verdes o rojos.

## Alcance

### Incluido

- Frontend estático servido por Spring Boot.
- Endpoints REST locales bajo `/api/demo`.
- Uso de `CommissionService` y `TieredCommissionRatePolicy` reales en A.
- Uso de `TransactionRepository` real con una base H2 en memoria para la demostración de B.
- Simulación local explícita de respuestas aprobada/rechazada para C.
- Validaciones de entrada y mensajes de error legibles.
- Pruebas automatizadas del backend del demo.
- Documentación de arranque, uso manual y limitaciones.

### No incluido

- No se ejecutará Maven desde el navegador ni desde `ProcessBuilder`.
- No se afirmará que la simulación del panel es Pact o WireMock.
- No se conectará a un proveedor de pagos externo.
- No se modificará la lógica de negocio ya validada por A, B y C.
- No se agregará autenticación, usuarios ni persistencia permanente.

## Arquitectura propuesta

```text
Browser
  -> static/index.html + app.js + styles.css
  -> REST controllers bajo /api/demo
  -> servicios de demostración
  -> CommissionService / TransactionRepository / payment fixture
```

### Ejercicio A

`CommissionDemoController` recibirá `amount`, llamará al servicio real de comisión y devolverá monto, tasa seleccionada, comisión y nombre del tramo.

Endpoint:

```text
POST /api/demo/commission
{
  "amount": 1000.00
}
```

### Ejercicio B

Se configurará H2 en memoria solo para ejecutar la aplicación como demo. El frontend podrá guardar transacciones y consultar el rango inclusivo del repositorio real.

Endpoints:

```text
POST /api/demo/transactions
GET  /api/demo/transactions?from=2026-01-01T00:00:00&to=2026-12-31T23:59:59
```

### Ejercicio C

El panel mostrará una simulación explícita de proveedor. La persona podrá seleccionar `APPROVED` o `DECLINED` y observar la respuesta con la misma estructura JSON propuesta por el contrato. Las pruebas Pact/WireMock seguirán ejecutándose con sus comandos Maven independientes.

Endpoint:

```text
POST /api/demo/payment
{
  "transactionId": "TX-DEMO",
  "amount": 100.00,
  "currency": "USD",
  "outcome": "APPROVED"
}
```

### Prueba automática

`POST /api/demo/smoke` ejecutará checks deterministas:

- A: monto `1000.00` y monto `5000.01`.
- B: guardar dos transacciones y consultar un rango inclusivo.
- C: respuesta aprobada y respuesta rechazada.

La respuesta incluirá el nombre de cada check, estado, detalle y cantidad total.

## Decisiones y razones

- **Frontend estático sin framework:** reduce dependencias, arranca con Spring Boot y es suficiente para un panel académico.
- **Endpoints `/api/demo`:** separan la interfaz de la lógica y permiten probar también con curl o Postman.
- **H2 en memoria para la app:** permite que B funcione al arrancar manualmente sin depender del contenedor PostgreSQL; las pruebas reales de B no se cambian.
- **Simulación explícita para C:** evita fingir que un botón del panel ejecuta Pact/WireMock. El contrato real continúa verificándose con Maven.
- **Smoke checks en backend:** son demostraciones rápidas del comportamiento, no una segunda implementación de JUnit.

## Verificación prevista

Antes de implementar cada endpoint se escribirá una prueba fallida. Después se ejecutarán:

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn -B -ntp '-Dtest=DemoControllerTest' test
mvn -B -ntp test
```

También se arrancará la aplicación con:

```powershell
mvn -B -ntp spring-boot:run
```

y se verificará manualmente el panel en `http://localhost:8080`.

## Criterio de aceptación

- El panel carga sin errores.
- A calcula un monto válido y muestra errores para entradas inválidas.
- B guarda y consulta transacciones usando el repositorio real.
- C muestra claramente que la respuesta es simulada.
- El botón automático devuelve todos los checks verdes.
- La suite existente de 40 pruebas continúa verde.
- La documentación explica cómo arrancar el panel y qué no sustituye.
