# Especificación — Ejercicio A: CommissionService

## Alcance

El Ejercicio A implementa y prueba un cálculo unitario de comisiones. La solución separa la selección de la tasa por tramo (`CommissionRatePolicy`) del cálculo de la comisión (`CommissionService`).

## Regla de negocio confirmada

La comisión es plana: se elige una tasa según el monto y esa tasa se aplica al monto completo.

| Monto | Tasa | Inclusividad |
| --- | ---: | --- |
| `0.00` a `1000.00` | `1.00%` | ambos límites incluidos |
| mayor que `1000.00` a `5000.00` | `0.80%` | `5000.00` incluido |
| mayor que `5000.00` | `0.50%` | sin límite superior |

El ejemplo de referencia es `1000.00 × 1.00% = 10.00`.

## Reglas técnicas

- Los montos y tasas se representan con `BigDecimal`; no se usa `double` ni `float`.
- La comisión se redondea únicamente al final a dos decimales con `RoundingMode.HALF_UP`.
- Un monto `0.00` devuelve `0.00`.
- Un monto negativo lanza `IllegalArgumentException`.
- Una entrada `null` lanza `NullPointerException`.
- La política de tramos compara valores con precisión decimal y mantiene los límites confirmados.
- El monto no se redondea antes de multiplicar; se multiplica con su precisión de entrada y solo después se redondea la comisión.

## Estrategia de pruebas

`CommissionServiceTest` usa un mock de la dependencia real `CommissionRatePolicy`. Cada caso configura una tasa, ejecuta el servicio y verifica que `rateFor(monto)` se invoca exactamente una vez. Esto prueba la aritmética, el redondeo, la validación y la colaboración sin mockear la clase bajo prueba.

`TieredCommissionRatePolicyTest` usa una instancia real de la política para cubrir los valores interiores, los valores inmediatamente anteriores y posteriores, y los límites inclusivos de `1000.00` y `5000.00`.

Los tests siguen Arrange, Act y Assert de forma explícita. Las comparaciones monetarias ignoran diferencias de escala cuando solo importa el valor.

## Mutation testing

PIT se ejecutará sobre `com.financial.commission.*` y sus tests. El reporte final debe registrar únicamente los conteos observados en `target/pit-reports/`; no se asumirá una cobertura ni una tasa de mutación antes de leer el informe generado.
