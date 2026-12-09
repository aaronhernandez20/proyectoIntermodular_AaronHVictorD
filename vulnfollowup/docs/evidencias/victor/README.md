# Evidencias – Víctor de Lucas Fernández

Capturas de las pruebas de la parte de Víctor (backend, Android, Docker), para la memoria y la defensa.

| Nº | Archivo | Qué demuestra | Fase |
|---|---|---|---|
| 01 | `01-tests-junit-22-ok.png` | `mvn test` / IntelliJ: 22 tests JUnit en verde (CvssValidatorTest, VulnStatusTest, JwtServiceTest), incluidos los 2 casos inválidos del enunciado | Fase 2 |
| 02 | `02-docker-backend-arrancado-cu1.png` | `docker compose up`: PostgreSQL + backend arrancados, Flyway crea la BD y CU1 carga los 10 activos de `data/assets.json` | Fase 2 |
| 03 | `03-health-up.png` | `GET /actuator/health` devuelve `{"status":"UP"}`: el servicio está levantado (primer paso de la demo) | Fase 2 |
| 04 | `04-login-analyst-200.png` | `POST /api/auth/login` como analyst: 200 con token JWT, caducidad y rol ANALYST | Fase 2 |
| 06 | `06-cvss-40-con-vector-31-400.png` | Ejemplo del enunciado: versión 4.0 con vector `CVSS:3.1/...` → 400 "Valoración CVSS incoherente" con el error explicado. En las cabeceras se ve además `content-encoding: gzip` (mejora de Sostenibilidad) | Fase 2 |
| 10 | `10-tests-junit-26-ok.png` | 26 tests JUnit en verde tras la Fase 3: se suman los 4 de `VulnerabilityImportValidatorTest`, que usan los ficheros reales de `data/` (fichero correcto sin errores, fichero con los 6 errores detectados) | Fase 3 |
| 11 | `11-cu1-carga-10-activos-23-vulnerabilidades.png` | CU1 con la BD limpia (`docker compose down -v` + `up --build`): se crean los 10 activos y el importador transaccional carga las 23 vulnerabilidades de `data/vulnerabilities_ok.json` | Fase 3 |
| 12 | `12-sin-token-401-json.png` | Petición sin token a `/api/vulnerabilities`: 401 con el JSON de error común (antes salía sin cuerpo; arreglado con `JsonSecurityErrorHandler`) | Fase 3 |
| 13 | `13-dashboard-viewer-23-vulnerabilidades.png` | `GET /api/dashboard/summary` como VIEWER (CU5): 23 en total, 9 críticas, 4 altas, 8 medias, 2 bajas; 17 pendientes y 1 vencida (ProxyLogon, fecha objetivo 25/11). Respuesta comprimida con gzip | Fase 3 |
| 14 | `14-pull-request-fase3.png` | Pull Request de `desarrollo-victor` a `main` con el resumen del trabajo, con Aarón (aaronhernandez20) como revisor y Víctor como responsable, para que lo revise y apruebe antes del merge. Evidencia de gestión del equipo (IPE) | Fase 3 |
| 15 | `15-pull-request-revision-pendiente.png` | PR de la Fase 3 creado: revisión de Aarón pendiente y sin conflictos con `main` | Fase 3 |
| 16 | `16-certificado-ssl-keytool.png` | `generate-cert.ps1`: certificado SSL local autofirmado generado con keytool (RSA 2048, SHA384withRSA, 365 días, CN=localhost) en `certs/vulnfollowup.p12` (fuera de Git) | Hito |
| 17 | `17-tests-junit-28-ok.png` | 28 tests JUnit en verde: se suman los 2 de `SqlScriptsSyncTest` (`schema.sql` idéntico a Flyway y `data.sql` con todos los registros de los JSON) | Hito |
| 18 | `18-https-8443-health-up.png` | API funcionando por **HTTPS** en `https://localhost:8443` (Docker): `/actuator/health` devuelve `UP`. Chrome marca "No es seguro" porque el certificado es autofirmado (esperado en local) | Hito |
| 19 | `19-tests-junit-37-ok.png` | 37 tests JUnit en verde: se suman los 4 de `ImportConcurrencyTest` y los 5 de `ProviderRiskEvaluatorTest` (regla "proveedor en riesgo"). En el log se ve el `ExecutorService` repartiendo las importaciones entre sus hilos (`pool-2-thread-1..4`, 23 vulnerabilidades cada una), un JSON mal formado que se rechaza y un fichero con errores que hace rollback sin guardar nada | Hito |
| 20 | `20-docker-backend-https-8443-arrancado.png` | `docker compose up -d --build` con el código nuevo: Tomcat arranca en el puerto 8443 por HTTPS con el certificado del keystore (alias `vulnfollowup`) y la aplicación arranca en ~24 s | Hito |
| 21 | `21-cu1-carga-6-proveedores-tic.png` | CU1 sobre la BD que ya existía: no duplica activos ni vulnerabilidades, pero carga los 6 proveedores TIC de `data/providers.json` y los enlaza con sus activos | Hito |
| 22 | `22-proveedores-tic-en-riesgo.png` | `GET /api/providers` como ADMIN: 6 proveedores TIC con `atRisk` y sus motivos. R1 (proveedor HIGH/CRITICAL con crítica sin resolver): DataCustodia, HostingSur (Spring4Shell en la API de pagos), MailCloud y RedSegura. R2 (revisión vencida): LogStream y RedSegura. QA Testing (LOW) no está en riesgo aunque su entorno tenga una crítica | Hito |
| 23 | `23-informe-proveedor-hostingsur-jdbc.png` | `GET /api/providers/1/report`: informe de HostingSur S.L. con la consulta SQL escrita a mano (DAO con `NamedParameterJdbcTemplate`). 7 vulnerabilidades pendientes de sus activos ordenadas de más a menos grave (Spring4Shell 9.8 la primera), VFU-0012 marcada como vencida (`overdue`) y el motivo por el que el proveedor está en riesgo | Hito |
| 24 | `24a-importacion-asincrona-202-failed.png` y `24b-importacion-asincrona-errores-rollback.png` | Importación asíncrona (PSP): `POST /api/imports/vulnerabilities` responde al momento **202** con el trabajo en `RUNNING`; al consultarlo ha terminado `FAILED` en el hilo `vfu-import-1` del `ExecutorService`, con 0 importadas (rollback) y 9 errores: los 6 previstos del fichero más 3 CVE que ya existían en la BD | Hito |
| 25 | `25-analyst-crear-proveedor-403.png` | Permisos de proveedores TIC (enunciado 11.5): un ANALYST que intenta `POST /api/providers` recibe **403** con el JSON de error común (`@PreAuthorize("hasRole('ADMIN')")` gana a la regla general que deja escribir al analyst), pero sí puede consultarlos (`GET` → 200) | Hito |
| 26 | `26-postman-coleccion-125-tests-ok.png` | Colección de Postman (`backend/tests`) ejecutada en el Runner contra `https://localhost:8443`: 51 peticiones de las carpetas 00 a 07, **125 tests correctos, 0 fallos, 0 errores**. Se ven el health y el login de los 3 roles | Hito |
| 27 | `27-postman-importacion-rollback-failed.png` | Importación masiva en la colección: el lote con 2 errores termina `FAILED` en un hilo `vfu-import-N` con el informe, la comprobación de **rollback** confirma que no se guardó ningún registro del lote y el JSON mal formado responde 202 y luego `FAILED` | Hito |
| 28 | `28-postman-grid-todas-las-peticiones.png` | Vista Grid del Runner: cada petición en verde con sus tests correctos y 0 fallidos (login, 401, 403, 400, 409, activos, vulnerabilidades…) | Hito |
| 29 | `29-android-login.png` | App Android (Kotlin + Jetpack Compose) en el emulador Pixel 9: pantalla de inicio de sesión (wireframe M1), que llama a `POST /api/auth/login` por HTTPS (`https://10.0.2.2:8443`). El emulador está en inglés, así que se ve la traducción EN | Hito |
| 30 | `30-android-panel-de-control.png` | Panel de control móvil (M5) con `GET /api/dashboard/summary`: las mismas cifras que la web (total, pendientes, críticas, vencidas) y barras por severidad y por estado | Hito |
| 31 | `31-android-vulnerabilidades.png` | Lista de vulnerabilidades (M4) con `GET /api/vulnerabilities`, ordenada por CVSS de mayor a menor, con buscador y filtros de severidad y estado | Hito |
| 32 | `32-android-activos.png` | Activos (M3) con `GET /api/assets`: totales (activos, expuestos a Internet, en producción), filtros y proveedor TIC de cada activo | Hito |
| 33 | `33-android-menu-lateral.png` | Menú lateral (M2) con las 3 secciones, el usuario con su rol y el botón de cerrar sesión | Hito |

## Capturas pendientes (siguiente paso: Docker + Swagger/Postman)
- `05-viewer-post-activo-403.png` – un VIEWER no puede crear activos
- `07-cvss-vector-mal-formado-400.png` – el backend rechaza un vector con formato incorrecto
- `08-cambio-estado-sin-evidencia-400.png` – no se puede resolver sin evidencia
- `09-edicion-concurrente-409.png` – bloqueo optimista

Nombre de los archivos: `NN-que-se-prueba-resultado.png`.
