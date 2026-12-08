# Pruebas de la API con Postman / Newman

| Fichero | Qué es |
|---|---|
| `VulnFollowUp.postman_collection.json` | Colección: 53 peticiones con tests automáticos |
| `VulnFollowUp.local.postman_environment.json` | Entorno local: `baseUrl` = `https://localhost:8443` y los 3 usuarios de prueba |
| `run-newman.ps1` / `run-newman.sh` | Ejecución por línea de comandos con Newman |

Los usuarios del entorno son las **cuentas sintéticas de prueba** (las mismas del README). No hay ninguna contraseña real ni secreto.

## Ejecutarla en Postman

1. Arranca el backend (`docker compose up -d --build` en `vulnfollowup`).
2. Postman → **Import** → arrastra los dos `.json` de esta carpeta.
3. Arriba a la derecha selecciona el entorno **VulnFollowUp local (HTTPS 8443)**.
4. **Settings → General → SSL certificate verification: OFF** (el certificado local es autofirmado).
5. En la colección, **Run** → deja marcadas las carpetas 00 a 07 en orden → **Run VulnFollowUp API**.

La colección es **repetible**: la primera petición genera un `runId` y todo lo que se crea (activo, códigos `VFU-…`, proveedor) lo lleva, así que se puede ejecutar muchas veces sin limpiar la base de datos.

## Qué prueba

| Carpeta | Pruebas |
|---|---|
| 00 Preparación | `/actuator/health` = UP y genera el `runId` |
| 01 Autenticación | Login de **ADMIN, ANALYST y VIEWER** (guarda los 3 tokens), `/me`, contraseña incorrecta (401) y petición sin contraseña (400) |
| 02 Seguridad | Sin token (401), token manipulado (401), VIEWER crea activo (403), VIEWER importa (403), ANALYST crea proveedor (403) |
| 03 Activos | Alta (201), nombre repetido (409), datos incompletos (400), **filtro** por tipo y entorno, edición con versión (200) y con versión antigua (409, bloqueo optimista) |
| 04 Vulnerabilidades | Alta (201, OPEN, severidad calculada), **CVSS 4.0 con vector 3.1 (400)**, puntuación 11.5 (400), código repetido (409), **filtro** CRITICAL + OPEN ordenado por CVSS, búsqueda por texto, PENDING sin responsable (400), PENDING con responsable (200), revaloración CVSS incoherente (400) y correcta (200), histórico, RESOLVED sin evidencia (400) y con evidencia (200), transición no permitida (400), VIEWER cambia estado (403) |
| 05 Importación JSON | Lote de **20 válidas** → 202 → DONE con 20; lote de 20 con 2 errores → 202 → **FAILED con el informe y rollback** (no se guarda ninguna); JSON mal formado → FAILED; contadores atómicos |
| 06 Proveedores TIC | Listado con `atRisk`, informe JDBC de HostingSur, informe general de pendientes, alta por ADMIN (201), nombre repetido (409), email no válido (400) |
| 07 Dashboard | Los totales por severidad y estado cuadran |
| 08 (opcional) | La misma importación subiendo el fichero `data/vulnerabilities_with_errors.json` como multipart |

La importación es asíncrona: las peticiones "Estado del lote…" se repiten solas (máx. 20 veces) mientras el trabajo siga `PENDING` o `RUNNING`. Esto solo funciona en el **Runner**; si se lanza a mano y sale `RUNNING`, basta con volver a enviarla.

## Ejecutarla con Newman

```powershell
npm install -g newman
cd vulnfollowup
powershell -ExecutionPolicy Bypass -File backend\tests\run-newman.ps1
```
