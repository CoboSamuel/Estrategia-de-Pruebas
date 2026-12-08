# Panel local de demostración

El panel permite probar desde el navegador los ejercicios A, B y C sin modificar las pruebas académicas. Está servido por Spring Boot y usa los servicios y repositorios reales del proyecto.

## Arrancar la aplicación

Desde PowerShell, ubicado en la raíz del repositorio:

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn -B -ntp spring-boot:run
```

Cuando aparezca el mensaje de que Tomcat inició en el puerto `8081`, abre:

<http://localhost:8081>

Para detener la aplicación, vuelve a la terminal y presiona `Ctrl+C`.

El panel utiliza H2 en memoria. No requiere Docker para la demostración y los datos guardados se pierden al detener la aplicación. Docker Desktop sí debe estar iniciado para ejecutar la prueba académica de PostgreSQL con Testcontainers.

## Qué hace cada tarjeta

### Ejercicio A — Comisión

Escribe un monto y pulsa **Calcular comisión**. La pantalla muestra:

- monto recibido;
- tramo aplicado (`FIRST`, `SECOND` o `THIRD`);
- porcentaje usado;
- comisión redondeada a dos decimales.

Valores útiles para comprobar límites:

- `1000.00` → comisión `10.00`, primer tramo;
- `1000.01` → comisión `10.00`, segundo tramo;
- `5000.00` → comisión `25.00`, segundo tramo;
- `5000.01` → comisión `25.00`, tercer tramo.

Un monto vacío, no numérico o negativo devuelve un mensaje de error legible.

### Ejercicio B — Transacciones

Primero completa referencia, monto, fecha y estado, y pulsa **Guardar transacción**. Después puedes consultar por fecha usando **Buscar rango**.

La búsqueda usa los límites inclusivos del repositorio. Para una prueba rápida, guarda dos transacciones con fechas distintas y consulta un rango que incluya exactamente ambas.

La referencia, el monto, la fecha, el estado y el orden del rango se validan antes de persistir o consultar.

### Ejercicio C — Pago simulado

Completa el identificador, monto, moneda y resultado, y pulsa **Simular respuesta**. Puedes elegir `APPROVED` o `DECLINED`.

Esta tarjeta es una simulación local para explicar el flujo visual. No llama a un proveedor externo y no genera ni verifica Pact o WireMock; esas comprobaciones siguen ejecutándose con sus pruebas dedicadas.

## Comprobación automática

El botón **Ejecutar smoke checks** llama a `POST /api/demo/smoke` y ejecuta seis checks en el backend:

1. comisión del primer límite;
2. comisión del tercer tramo;
3. rango inclusivo del repositorio;
4. persistencia mediante el repositorio real;
5. respuesta simulada aprobada;
6. respuesta simulada rechazada.

Cada check se devuelve por separado con nombre, estado y detalle. El resultado `6/6` indica que la demostración pasó completa; no significa que se haya ejecutado `mvn test` desde el navegador.

## Verificación académica independiente

Para ejecutar todas las pruebas del proyecto, usa otra terminal en la raíz:

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn -B -ntp test
```

La última verificación ejecutó `45` pruebas: las `40` pruebas académicas existentes más `5` pruebas de los endpoints del panel, todas sin fallos.

Las pruebas de mutation testing, Pact, WireMock y PostgreSQL con Testcontainers no se ejecutan mediante el botón del panel; conservan sus comandos y evidencias documentados en el README y en los documentos específicos de cada ejercicio.
