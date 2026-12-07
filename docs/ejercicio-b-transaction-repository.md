# Ejercicio B — TransactionRepository

## Estado

Implementación y verificación técnica completadas. El commit y el push quedan bajo responsabilidad manual del usuario. El Ejercicio C no comienza hasta recibir confirmación.

## Diseño

`Transaction` contiene:

- `Long id` generado por JPA.
- `BigDecimal amount` con precisión `19` y escala `2`.
- `LocalDateTime transactionDate` para una fecha/hora de negocio determinista.
- `TransactionStatus status`, persistido como texto.
- `String reference`, no nula y única.

`TransactionRepository` usa una consulta JPQL explícita con límites inclusivos:

```text
transactionDate >= fromInclusive
transactionDate <= toInclusive
```

Los resultados se ordenan por fecha ascendente.

La clase abstracta `TransactionRepositoryContractTest` contiene los casos una sola vez. `TransactionRepositoryH2Test` y `TransactionRepositoryPostgresTest` heredan exactamente esos cinco tests, de modo que el mismo comportamiento se comprueba sobre H2 y PostgreSQL real.

No se usa Mockito en B: el objetivo es verificar la integración real entre Spring Data JPA, Hibernate y cada motor de base de datos.

## Verificaciones ejecutadas

### Dependencias y compilación

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn -B -ntp -DskipTests test-compile
```

Resultado: `BUILD SUCCESS`. Spring Boot administró Testcontainers `1.21.4`.

### Fase RED

Antes de crear la entidad y el repositorio se ejecutó:

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn -B -ntp '-Dtest=TransactionRepositoryH2Test' test
```

Resultado: `BUILD FAILURE` durante `testCompile`, porque aún no existían `Transaction`, `TransactionStatus` ni `TransactionRepository`. También se corrigió un import inicial de `@DataJpaTest` al paquete correcto de JPA antes de continuar.

### H2

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn -B -ntp '-Dtest=TransactionRepositoryH2Test' test
```

Resultado real: `BUILD SUCCESS`; 5 tests, 0 failures, 0 errors, 0 skipped. El log confirmó H2 `2.3.232` y creación de la tabla `transactions`.

### PostgreSQL con Testcontainers

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn -B -ntp '-Dtest=TransactionRepositoryPostgresTest' test
```

Resultado real: `BUILD SUCCESS`; 5 tests, 0 failures, 0 errors, 0 skipped. El log confirmó:

- Testcontainers `1.21.4`.
- Imagen `postgres:16`.
- Docker Server `29.9.2`.
- PostgreSQL `16.16`.
- JDBC URL dinámico del contenedor.
- Hibernate creó y eliminó el esquema `transactions` en PostgreSQL.
- Hikari cerró correctamente después de `@DirtiesContext`.

El contenedor manual `financial-testing-lab-postgres` no fue reutilizado para esta prueba; Testcontainers creó y controló su propio contenedor.

### Suite completa

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn -B -ntp test
```

Resultado real: `BUILD SUCCESS`; 34 tests, 0 failures, 0 errors, 0 skipped:

- 24 del proyecto base y Ejercicio A.
- 5 de `TransactionRepositoryH2Test`.
- 5 de `TransactionRepositoryPostgresTest`.

## Evidencias requeridas

No se han creado capturas falsas. Guardar capturas reales en `evidencias/ejercicio-b/`:

| Archivo | Qué debe mostrar |
| --- | --- |
| `B01_Pruebas_H2.png` | Terminal con `TransactionRepositoryH2Test`, `BUILD SUCCESS` y 5 tests correctos. |
| `B02_Contenedor_Postgres.png` | Docker Desktop o terminal mostrando el contenedor Testcontainers activo durante la prueba, o el log de Testcontainers indicando `postgres:16` iniciado. |
| `B03_Pruebas_Postgres.png` | Terminal con `TransactionRepositoryPostgresTest`, PostgreSQL 16.16 y 5 tests correctos. |
| `B04_Consulta_Rango_Fechas.png` | Código/log que muestre la consulta con `>=` y `<=`, junto con el caso de límites `TX-START` y `TX-END` incluido y registros externos excluidos. |

Las capturas deben corresponder a ejecuciones reales y no deben editarse para alterar resultados.
