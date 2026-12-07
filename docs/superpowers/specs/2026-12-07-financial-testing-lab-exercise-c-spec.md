# Especificación — Ejercicio C: Pact y WireMock

## Alcance

El ejercicio implementa un consumidor local de la API propuesta `POST /payments/authorize`. No se verifica ningún proveedor externo real.

## Solicitud propuesta

```json
{
  "transactionId": "TX-001",
  "amount": 100.00,
  "currency": "USD"
}
```

## Respuestas propuestas

Aprobada:

```json
{
  "authorizationId": "AUTH-001",
  "status": "APPROVED"
}
```

Rechazada:

```json
{
  "authorizationId": "AUTH-002",
  "status": "DECLINED"
}
```

Los valores son fixtures del ejercicio y no una afirmación sobre un servicio externo.

## Cliente y errores

`HttpPaymentClient` recibe un `baseUrl`, envía JSON con `Content-Type: application/json` y devuelve la respuesta deserializada. Un estado HTTP no exitoso produce `PaymentProviderException` conservando el código cuando está disponible. Una respuesta vacía o inválida también se considera error del proveedor.

## Pact

`PaymentClientPactTest` define dos interacciones del consumidor: autorización aprobada y autorización rechazada. El test ejecuta el cliente contra el mock server administrado por Pact y genera el archivo bajo `pacts/`.

Pact demuestra que el consumidor documenta y verifica sus expectativas de método, ruta, headers, cuerpo y respuesta. No demuestra que un proveedor externo real haya sido verificado.

## WireMock

`PaymentClientWireMockTest` usa un servidor WireMock de puerto dinámico para simular:

- `200 APPROVED`.
- `200 DECLINED`.
- `503` por error del proveedor.
- `404` como estado HTTP inesperado.

WireMock demuestra cómo el cliente interpreta respuestas HTTP controladas sin Internet. Es una simulación de comportamiento, no el contrato Pact.

## Evidencia

Se registrarán resultados reales y se indicarán capturas para `C01_Contrato_Pact.png`, `C02_Archivo_Pact.png`, `C03_WireMock_Aprobado.png`, `C04_WireMock_Rechazado.png` y `C05_Pruebas_Contratos.png`. No se crearán capturas falsas.
