# Casos de uso del backend y diagramas de flujo

**Proyecto:** VulnFollowUp · Hito de Seguimiento (60-70 %)
**Autor de este apartado:** Víctor de Lucas Fernández (backend)

Catálogo de los casos de uso implementados en la API REST. Cada uno indica actores, precondiciones, flujo principal, flujos alternativos con su respuesta HTTP y postcondiciones, y va acompañado de su diagrama de flujo.

- CU1 a CU5 son los casos obligatorios del enunciado (apartado 4.1).
- CU0 (autenticación), CU6 (importación masiva) y CU7 (proveedores TIC) completan lo que pide el Hito.

Todos los errores devuelven el mismo JSON, para que la web y el Android muestren mensajes comprensibles:

```json
{ "timestamp": "2026-12-08T10:00:00Z", "status": 400, "error": "Bad Request",
  "message": "Datos de entrada no válidos", "fields": { "cvssScore": "debe ser menor que o igual a 10.0" } }
```

Cada caso se puede reproducir con la colección de Postman de [`backend/tests`](../../backend/tests): en la última fila de cada tabla se indica la carpeta.

Los diagramas están en [`diagramas/`](diagramas) como PNG. Sus fuentes Mermaid editables están en [`diagramas/src/`](diagramas/src).

| CU | Nombre | Actor principal | Endpoints |
|---|---|---|---|
| CU0 | Autenticación y control de acceso | Cualquier usuario | `POST /api/auth/login`, `GET /api/auth/me` |
| CU1 | Preparar el entorno | ADMIN / equipo técnico | Arranque del backend |
| CU2 | Registrar y mantener un activo | ANALYST | `/api/assets` |
| CU3 | Registrar una vulnerabilidad | ANALYST | `POST /api/vulnerabilities` |
| CU4 | Gestionar la remediación (ciclo de vida) | ANALYST | `PATCH /api/vulnerabilities/{id}/status`, `POST …/assessment` |
| CU5 | Consultar evidencias | VIEWER | `GET /api/vulnerabilities`, `GET /api/dashboard/summary` |
| CU6 | Importación masiva JSON | ANALYST / ADMIN | `/api/imports` |
| CU7 | Proveedores TIC e informe de pendientes | ADMIN (gestión), todos (consulta) | `/api/providers`, `/api/reports/pending` |

---

## CU0 · Autenticación y control de acceso

| | |
|---|---|
| **Actores** | ADMIN, ANALYST, VIEWER (a través de la web o del Android) |
| **Precondiciones** | El backend está arrancado por HTTPS (CU1). El usuario existe en `app_user` y está activo. |
| **Flujo principal** | 1. El cliente envía usuario y contraseña a `POST /api/auth/login`. 2. `AuthenticationManager` carga el usuario y compara la contraseña con el hash **BCrypt**. 3. `JwtService` firma un **JWT HS256** con el usuario y sus roles, con caducidad de 120 min. 4. Responde **200** con `accessToken`, `expiresAt` y `roles`. 5. En cada petición posterior el cliente envía `Authorization: Bearer <token>`; Spring Security valida la firma y la caducidad, y comprueba el rol (`SecurityConfig` + `@PreAuthorize`). |
| **Flujos alternativos** | A1. Falta el usuario o la contraseña → **400** con `fields`. A2. Contraseña incorrecta o usuario inexistente → **401** "Credenciales incorrectas" (el mismo mensaje en los dos casos, para no revelar qué usuarios existen). A3. Petición sin token, con un token manipulado o caducado → **401** con el JSON común (`JsonSecurityErrorHandler`). A4. El rol no tiene permiso (p. ej. un VIEWER que intenta escribir, o un ANALYST que intenta gestionar proveedores) → **403**. |
| **Postcondiciones** | El cliente tiene un token válido durante 120 minutos. El servidor no guarda sesión (*stateless*). |
| **Postman** | Carpetas 01 y 02 |

![CU0](diagramas/cu0-autenticacion.png)

---

## CU1 · Preparar el entorno

| | |
|---|---|
| **Actores** | ADMIN / equipo técnico |
| **Precondiciones** | Fichero `.env` creado a partir de `.env.example`, con `DB_PASSWORD`, `JWT_SECRET` (32 o más caracteres) y `SSL_KEYSTORE_PASSWORD`. Certificado generado con `backend/scripts/generate-cert.ps1`. Docker Desktop arrancado. |
| **Flujo principal** | 1. `docker compose up -d --build` arranca PostgreSQL 16 y el backend. 2. Spring Boot lee `application.yml` y las variables de entorno. 3. **Flyway** crea el esquema (V1) y los roles y usuarios de prueba con hash BCrypt (V2). 4. Hibernate comprueba que las entidades cuadran con las tablas (`ddl-auto: validate`). 5. `InitialDataLoader` carga, **solo si cada tabla está vacía** y cada fichero en su propia transacción: `data/assets.json` (10 activos), `data/providers.json` (6 proveedores TIC enlazados a sus activos) y `data/vulnerabilities_ok.json` (23 vulnerabilidades, mediante el importador transaccional de CU6). 6. Tomcat escucha en **https://localhost:8443** y `/actuator/health` devuelve `UP`. |
| **Flujos alternativos** | A1. Falta una variable obligatoria en `.env` → `docker compose` no arranca y dice cuál falta. A2. `JWT_SECRET` con menos de 32 caracteres → el backend no arranca (`IllegalStateException`). A3. Un fichero inicial tiene un registro inválido → se registra en el log qué registro y qué campo fallan, y **no se guarda ninguno** de ese fichero; el backend sigue arrancando. A4. La base de datos ya tiene datos → no se carga nada, así que reiniciar no duplica. |
| **Postcondiciones** | BD creada con 3 usuarios, 10 activos, 6 proveedores y 23 vulnerabilidades. Los mismos datos se pueden crear a mano con `database/schema.sql` + `database/data.sql`. |
| **Postman** | Carpeta 00 (*health*) |

![CU1](diagramas/cu1-preparar-entorno.png)

---

## CU2 · Registrar y mantener un activo

| | |
|---|---|
| **Actores** | ANALYST (también ADMIN) |
| **Precondiciones** | Usuario autenticado con rol ADMIN o ANALYST (CU0). |
| **Flujo principal** | 1. `POST /api/assets` con nombre, tipo, responsable, entorno y exposición. 2. Bean Validation comprueba los obligatorios, las longitudes y los valores permitidos. 3. El servicio comprueba que el nombre no existe (sin distinguir mayúsculas). 4. Se guarda el activo como `ACTIVE` y queda registrado en `audit_log`. 5. Responde **201** con el activo, su `id` y su `version`. Después se puede consultar (`GET`, con filtros `type`, `environment`, `status` y `owner`), editar (`PUT`, enviando la `version` leída) o desactivar (`PATCH …/deactivate`). |
| **Flujos alternativos** | A1. VIEWER → **403**. A2. Faltan campos o hay valores no permitidos → **400** con `fields`. A3. Nombre repetido → **409**. A4. Al editar, otro usuario lo había modificado antes (la `version` no coincide) → **409** por bloqueo optimista. A5. Activo inexistente → **404**. |
| **Postcondiciones** | El activo queda disponible para asociarlo a vulnerabilidades y proveedores. Un activo desactivado no se puede asociar a vulnerabilidades nuevas. |
| **Postman** | Carpeta 03 |

![CU2](diagramas/cu2-registrar-activo.png)

---

## CU3 · Registrar una vulnerabilidad

| | |
|---|---|
| **Actores** | ANALYST (también ADMIN) |
| **Precondiciones** | Usuario ADMIN o ANALYST autenticado. Existe al menos un activo `ACTIVE`. |
| **Flujo principal** | 1. `POST /api/vulnerabilities` con código (CVE o VFU interno), título, descripción, fecha de publicación, versión CVSS, vector Base, puntuación y activos afectados. 2. Bean Validation comprueba el formato del código (`CVE-AAAA-NNNN` o `VFU-NNNN`), que la fecha no sea futura, que la puntuación esté entre 0.0 y 10.0 con un decimal y que haya al menos un activo. 3. Se comprueba que el código no existe. 4. **`CvssValidator`** comprueba la versión (3.1 o 4.0), que el prefijo del vector coincide con la versión y que el vector tiene todas las métricas Base. 5. Se comprueba que los activos existen y están activos. 6. **El backend calcula la severidad** a partir de la puntuación (9.8 → CRITICAL), así no puede quedar incoherente. 7. En una transacción se guardan la vulnerabilidad en estado **OPEN**, la relación N:M con los activos, la primera valoración del histórico CVSS y el registro de auditoría. 8. Responde **201**. |
| **Flujos alternativos** | A1. VIEWER → **403**. A2. Formato o rango incorrecto → **400** con `fields`. A3. CVSS incoherente, p. ej. versión 4.0 con un vector `CVSS:3.1/…` (ejemplo del enunciado) → **400** "Valoración CVSS incoherente" con la lista de errores. A4. Código repetido → **409**. A5. Activo inexistente o desactivado → **400**. |
| **Postcondiciones** | La vulnerabilidad queda **ABIERTA (OPEN)**, asociada a sus activos y con su primera valoración en `cvss_assessment`. |
| **Postman** | Carpeta 04 (las cuatro primeras peticiones) |

![CU3](diagramas/cu3-registrar-vulnerabilidad.png)

---

## CU4 · Gestionar la remediación (ciclo de vida)

| | |
|---|---|
| **Actores** | ANALYST (también ADMIN) |
| **Precondiciones** | La vulnerabilidad existe y no está CERRADA. El cliente tiene su `version` actual (leída en el `GET`). |
| **Flujo principal** | 1. El analista consulta las pendientes (CU5) y abre una. 2. `PATCH /api/vulnerabilities/{id}/status` con el nuevo estado, el responsable (`assigneeId`), la fecha objetivo, un comentario, la evidencia y la `version`. 3. Se comprueba que la transición está permitida en el ciclo. 4. Se comprueba la `version` (bloqueo optimista). 5. El responsable tiene que ser un usuario activo con rol ADMIN o ANALYST. 6. Para pasar a **PENDING_REMEDIATION** hace falta un responsable; para pasar a **RESOLVED**, una evidencia. 7. Se guardan el comentario y la evidencia en el historial, se cambia el estado y se registra en `audit_log`. 8. Responde **200** con el detalle actualizado. Con `POST …/assessment` se puede **revalorar** el CVSS (pasa por las mismas validaciones que en CU3 y queda en el histórico). |
| **Flujos alternativos** | A1. VIEWER → **403**. A2. Transición no permitida (p. ej. RESOLVED → OPEN) o vulnerabilidad CERRADA → **400**, indicando a qué estados se puede pasar. A3. Otro analista la cambió antes → **409**. A4. PENDING_REMEDIATION sin responsable → **400**. A5. RESOLVED sin evidencia → **400**. A6. El responsable es un VIEWER o un usuario desactivado → **400**. A7. Revaloración con CVSS incoherente → **400**. |
| **Postcondiciones** | El estado cambia siguiendo el ciclo, con su comentario, su evidencia y quién lo hizo. CERRADA es definitiva. |
| **Postman** | Carpeta 04 (desde "Responsables asignables" hasta el final) |

Estados permitidos:

![CU4 estados](diagramas/cu4-estados.png)

![CU4](diagramas/cu4-ciclo-de-vida.png)

---

## CU5 · Consultar evidencias

| | |
|---|---|
| **Actores** | VIEWER / cliente (también ANALYST y ADMIN) |
| **Precondiciones** | Usuario autenticado con cualquier rol. |
| **Flujo principal** | 1. `GET /api/vulnerabilities` con los filtros que se quieran: `severity`, `status`, `assetId`, `assigneeId`, `minScore`, `maxScore` y texto libre `q` (busca en código y título). 2. Una `Specification` de JPA añade al `WHERE` solo los filtros que llegan. 3. Responde **200** con una página ordenada por CVSS de mayor a menor (como máximo 100 por página). 4. `GET /api/vulnerabilities/{id}` muestra el detalle con el vector, los comentarios y las evidencias. 5. `GET /api/dashboard/summary` resume el total por severidad y por estado, las pendientes y las vencidas (consultas `GROUP BY`). |
| **Flujos alternativos** | A1. Sin token → **401**. A2. Valor no permitido (p. ej. `severity=URGENTE`), `minScore` mayor que `maxScore` o campo de orden no permitido → **400**. A3. Detalle de un id inexistente → **404**. |
| **Postcondiciones** | Ninguna: es solo lectura. Permite explicar qué riesgos siguen abiertos y cuáles se han cerrado con evidencia. |
| **Postman** | Carpeta 04 (filtros y búsqueda) y carpeta 07 |

![CU5](diagramas/cu5-consultar-evidencias.png)

---

## CU6 · Importación masiva JSON (asíncrona y transaccional)

| | |
|---|---|
| **Actores** | ANALYST o ADMIN |
| **Precondiciones** | Usuario ADMIN o ANALYST autenticado. Un fichero JSON con el formato de `data/vulnerabilities_ok.json` y un máximo de 2 MB. Los activos que nombra existen. |
| **Flujo principal** | 1. `POST /api/imports/vulnerabilities`, con el fichero en el campo multipart `file` o con el JSON en el cuerpo. 2. `ImportJobService` crea un `ImportJob` en estado PENDING, lo guarda en un `ConcurrentHashMap` y lo envía al **`ExecutorService`**. 3. La API responde al momento **202 Accepted** con el `jobId` y la cabecera `Location`; la petición HTTP no espera a que termine la importación. 4. En un hilo `vfu-import-N`: se parsea el JSON y se toma el **`ReentrantLock`** (justo), así que dos importaciones nunca escriben a la vez. 5. `VulnerabilityImportValidator` valida **todos** los registros: código, duplicados en el fichero y en la BD, CVSS (versión, vector, puntuación y severidad), activos, responsable y evidencia según el estado. 6. Si todo es correcto, se guardan todos en una transacción y el trabajo queda **DONE** con el número de importadas. 7. Se actualizan los contadores atómicos (`AtomicInteger`) y se libera el lock en un `finally`. 8. El cliente consulta `GET /api/imports/{jobId}` hasta que el estado sea DONE o FAILED. |
| **Flujos alternativos** | A1. VIEWER → **403**. A2. Falta el fichero → **400**; pesa más de 2 MB → **413**. A3. El JSON está mal formado → el trabajo queda **FAILED** con "El fichero no es un JSON válido". A4. Algún registro tiene errores → **rollback completo**: no se guarda ninguno, y el trabajo queda FAILED con un informe "Registro N (código): motivo" por cada error. A5. Falla la BD a mitad de la escritura → la transacción se deshace entera y el trabajo queda FAILED. A6. `jobId` inexistente → **404**. |
| **Postcondiciones** | O se han guardado **todas** las vulnerabilidades del fichero, o **ninguna**. El trabajo y su informe quedan consultables (se guardan los últimos 100). |
| **Postman** | Carpeta 05 (y la 08, opcional, con subida de fichero) |

![CU6](diagramas/cu6-importacion-json.png)

---

## CU7 · Proveedores TIC (DORA) e informe de vulnerabilidades pendientes

| | |
|---|---|
| **Actores** | ADMIN (alta y edición); ANALYST y VIEWER (consulta) |
| **Precondiciones** | Usuario autenticado. Para crear o editar, rol ADMIN. |
| **Flujo principal** | 1. El ADMIN da de alta un proveedor (`POST /api/providers`) con su criticidad, contrato, fecha de revisión, contacto y los activos que presta (`assetIds`). 2. Cualquier rol consulta `GET /api/providers`: cada proveedor indica `atRisk` y sus motivos. 3. `GET /api/providers/{id}/report` ejecuta una consulta SQL escrita a mano mediante **JDBC** (`PendingVulnerabilityDao` con `NamedParameterJdbcTemplate`), que devuelve las vulnerabilidades OPEN o PENDING_REMEDIATION de sus activos, de más a menos grave y marcando las vencidas. 4. `ProviderRiskEvaluator` aplica la regla de riesgo: **R1**, proveedor HIGH o CRITICAL con alguna vulnerabilidad CRITICAL pendiente; **R2**, fecha de revisión del contrato vencida. 5. `GET /api/reports/pending` da el mismo informe para toda la empresa. |
| **Flujos alternativos** | A1. ANALYST o VIEWER intenta crear o editar → **403** (`@PreAuthorize("hasRole('ADMIN')")`). A2. Nombre repetido o `version` desactualizada → **409**. A3. Datos no válidos (p. ej. un email mal escrito o un activo inexistente) → **400**. A4. Proveedor inexistente → **404**. |
| **Postcondiciones** | El proveedor queda enlazado a sus activos. El informe permite justificar ante el cliente financiero qué proveedores críticos tienen riesgo abierto. |
| **Postman** | Carpeta 06 y la última petición de la carpeta 02 |

![CU7](diagramas/cu7-proveedores-tic.png)
