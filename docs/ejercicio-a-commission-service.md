# Ejercicio A — CommissionService

## Estado

Implementación y verificación técnica completadas. El commit y el push quedan bajo responsabilidad manual del usuario. El Ejercicio B no comienza hasta recibir confirmación.

## Regla de negocio

La comisión es plana: se selecciona una tasa por tramo y se aplica al monto completo.

| Monto | Tasa |
| --- | ---: |
| `0.00` a `1000.00`, inclusive | `1.00%` |
| mayor que `1000.00` y hasta `5000.00`, inclusive | `0.80%` |
| mayor que `5000.00` | `0.50%` |

Por tanto, `1000.00` produce `10.00`. El cálculo usa `BigDecimal` y redondea únicamente el resultado final a dos decimales con `RoundingMode.HALF_UP`. Cero devuelve `0.00`; un monto negativo lanza `IllegalArgumentException`; una entrada nula lanza `NullPointerException`.

## Diseño y uso de Mockito

`CommissionRatePolicy` es la dependencia real que abstrae la selección de la tasa. `TieredCommissionRatePolicy` contiene la tabla de tramos y se prueba con una instancia real.

`CommissionServiceTest` mockea únicamente `CommissionRatePolicy`: configura tasas concretas para probar la aritmética y verifica que `rateFor(monto)` se invoque una sola vez. No se mockea `CommissionService` ni se crean mocks sin comportamiento. Así, Mockito prueba una colaboración real y los tests de la política cubren los límites de negocio sin duplicar la tabla en el servicio.

## Tests implementados

- `CommissionServiceTest`: 14 casos de cálculo, redondeo, validación y verificación de interacción.
- `TieredCommissionRatePolicyTest`: 9 casos de valores interiores, límites inclusivos y validación negativa.
- Suite base de Spring Boot: 1 caso.

## Verificaciones ejecutadas

### Suite enfocada

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn -B -ntp '-Dtest=CommissionServiceTest,TieredCommissionRatePolicyTest' test
```

Resultado observado: `BUILD SUCCESS`; 23 tests, 0 failures, 0 errors, 0 skipped.

### Suite completa

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn -B -ntp test
```

Resultado observado: `BUILD SUCCESS`; 24 tests, 0 failures, 0 errors, 0 skipped.

### Mutation testing con PIT

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn -B -ntp clean test-compile org.pitest:pitest-maven:mutationCoverage
```

Resultado observado: `BUILD SUCCESS`.

Reportes generados localmente:

- HTML: `target/pit-reports/202612071700/index.html`
- XML: `target/pit-reports/202612071700/mutations.xml`

| Métrica observada en PIT | Resultado |
| --- | ---: |
| Cobertura de líneas de las clases mutadas | `22/22 (100%)` |
| Mutaciones generadas | `12` |
| Mutaciones eliminadas | `12` |
| Mutaciones sobrevivientes | `0` |
| Mutaciones sin cobertura | `0` |
| Mutaciones equivalentes | `0` |
| Test strength | `100%` |
| Tests ejecutados por PIT | `24` |

La inspección de `mutations.xml` confirmó que las 12 mutaciones tienen estado `KILLED`. No hubo mutantes sobrevivientes, sin cobertura ni equivalentes. El test adicional `0.499 × 1.00% → 0.00` distingue que el monto no se redondea antes de multiplicar; `verifyNoInteractions` garantiza que la política no se consulta para entradas inválidas. PIT también mostró un mensaje informativo sobre la ausencia del plugin Spring de Arcmutate; el build y los reportes terminaron correctamente.

## Evidencias requeridas

No se han creado capturas falsas. Para la entrega, guardar las capturas reales en `evidencias/ejercicio-a/`:

| Archivo | Qué debe mostrar |
| --- | --- |
| `A01_Pruebas_Unitarias.png` | Terminal con la suite enfocada y `BUILD SUCCESS`, incluyendo 23 tests sin fallos. |
| `A02_Casos_Limite.png` | IDE o terminal mostrando los tests de límites `1000.00`, `1000.01`, `5000.00` y `5000.01`, junto con su resultado verde. |
| `A03_Reporte_PIT.png` | `target/pit-reports/202612071700/index.html` abierto, mostrando el resumen real del reporte final. |
| `A04_Analisis_Mutantes.png` | Terminal o documento con el análisis: 12 generadas, 12 eliminadas, 0 sobrevivientes, 0 sin cobertura y 0 equivalentes. |
| `A05_PIT_Final.png` | Ejecución final del comando PIT y el reporte final `target/pit-reports/202612071700/` abierto o localizado. |

Las capturas deben corresponder a ejecuciones reales del proyecto; no deben fabricarse ni editarse para alterar resultados.

