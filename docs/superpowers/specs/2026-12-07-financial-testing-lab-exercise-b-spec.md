# Especificación — Ejercicio B: TransactionRepository

## Entidad

`Transaction` representa una transacción financiera persistida con:

- `Long id` generado por la base de datos.
- `BigDecimal amount` con precisión monetaria y escala 2.
- `LocalDateTime transactionDate` como fecha/hora de negocio del ejercicio.
- `TransactionStatus status` persistido como texto.
- `String reference` no nula y única.

`LocalDateTime` evita introducir una conversión de zona horaria que el ejercicio no solicita; los escenarios usan valores de fecha/hora explícitos y deterministas.

## Consulta por rango

`TransactionRepository` debe consultar por fecha con límites inclusivos:

```text
transactionDate >= fromInclusive
transactionDate <= toInclusive
```

Los resultados se ordenan por `transactionDate` ascendente.

## Estrategia de integración

La clase abstracta `TransactionRepositoryContractTest` contiene una única suite de comportamiento. `TransactionRepositoryH2Test` la ejecuta con `@DataJpaTest` y la base embebida H2. `TransactionRepositoryPostgresTest` hereda los mismos métodos, usa `@DataJpaTest`, `@Testcontainers`, `@Container` y `@DynamicPropertySource`, y fuerza la conexión al contenedor `postgres:16` con `@AutoConfigureTestDatabase(replace = NONE)`.

Las pruebas no usan Mockito: el objetivo es verificar la integración real entre Spring Data JPA, Hibernate y cada motor de base de datos.

## Casos obligatorios

- Guardar y recuperar una transacción conservando sus campos.
- Incluir el registro exactamente en el límite inferior.
- Incluir el registro exactamente en el límite superior.
- Excluir registros inmediatamente antes y después del rango.
- Devolver una lista vacía para un rango sin coincidencias.
- Mantener escenarios aislados mediante limpieza y la transacción de `@DataJpaTest`.

## Evidencia

Se registrarán únicamente los resultados reales de H2, del contenedor PostgreSQL y de la suite completa. Las capturas requeridas son `B01_Pruebas_H2.png`, `B02_Contenedor_Postgres.png`, `B03_Pruebas_Postgres.png` y `B04_Consulta_Rango_Fechas.png`; no se crearán capturas falsas.
