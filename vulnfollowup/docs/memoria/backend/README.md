# Memoria técnica · Apartados del backend

**Proyecto:** VulnFollowUp · Proyecto Intermodular 2.º DAM (2026-2027) · Hito de Seguimiento
**Autor de estos apartados:** Víctor de Lucas Fernández

Estos apartados se integran en la memoria única del equipo (PDF):

1. Stack tecnológico, versiones e infraestructura
2. Arquitectura y datos
3. Estrategia de concurrencia y seguridad
4. Casos de uso y diagramas de flujo (el detalle completo está en [`docs/casos-de-uso`](../../casos-de-uso/README.md))

---

## 1. Stack tecnológico, versiones e infraestructura

### 1.1 Lenguaje, runtime y gestión de dependencias

| Elemento | Versión | Dónde se usa |
|---|---|---|
| JDK | **Java 21 LTS**: Eclipse Temurin 21 en Docker, JetBrains Runtime 21.0.11 en IntelliJ | Compilación y ejecución del backend |
| Gestor de dependencias | **Maven 3.9** (imagen `maven:3.9-eclipse-temurin-21` en la etapa de compilación del Dockerfile) | `backend/pom.xml` |
| IDE | IntelliJ IDEA | Desarrollo y ejecución de los tests |

### 1.2 Framework y librerías del backend

Todas las versiones las fija **Spring Boot 3.4.1** (`spring-boot-starter-parent`), así que no hay versiones sueltas en el `pom.xml` salvo springdoc.

| Módulo | Versión | Para qué |
|---|---|---|
| Spring Boot | **3.4.1** | Base de la aplicación, configuración externalizada |
| Spring Framework (Web MVC) | 6.2.1 | Controladores REST, Jackson para JSON |
| Spring Security | 6.4.2 | Autenticación, RBAC con `@PreAuthorize`, BCrypt |
| OAuth2 Resource Server (Nimbus JOSE + JWT) | 6.4.2 / Nimbus 9.37.3 | Firmar y validar los JWT HS256 |
| Spring Data JPA + Hibernate ORM | 3.4.1 + **6.6.4.Final** | Repositorios, entidades, `Specification` para filtros |
| Spring JDBC (`NamedParameterJdbcTemplate`) | 6.2.1 | DAO JDBC del informe de pendientes |
| Jakarta Bean Validation (Hibernate Validator) | 8.0.2.Final | `@Valid` en los DTOs de entrada |
| Flyway | 10.20.1 | Migraciones `V1__schema.sql` y `V2__seed_security.sql` |
| Spring Boot Actuator | 3.4.1 | `/actuator/health` |
| springdoc-openapi | **2.7.0** | Swagger UI en `/swagger-ui.html` |
| JUnit Jupiter / Mockito | 5.11.4 / 5.14.2 | Pruebas unitarias |

### 1.3 Persistencia y base de datos

| Elemento | Detalle |
|---|---|
| Motor | **PostgreSQL 16** (imagen Docker `postgres:16-alpine`) |
| Driver JDBC | `org.postgresql:postgresql` 42.7.4 |
| Pool de conexiones | HikariCP 5.1.0 (el que trae Spring Boot) |
| Esquema | Flyway lo crea al arrancar (`V1`). Hibernate solo lo valida (`ddl-auto: validate`), nunca lo modifica |
| Scripts reproducibles | `database/schema.sql` (idéntico a V1) y `database/data.sql` (datos iniciales en una transacción, con `ON_ERROR_STOP` y `client_encoding UTF8`). El test `SqlScriptsSyncTest` comprueba que no se desincronizan |
| Datos iniciales | `data/*.json`: 10 activos, 6 proveedores TIC, 23 vulnerabilidades (11 CVE reales comprobadas en NVD y 12 sintéticas) |

No se usa XAMPP ni MySQL: la base de datos va en su propio contenedor.

### 1.4 Infraestructura y despliegue local

| Elemento | Detalle |
|---|---|
| Ejecución | **Docker Compose** con 2 contenedores: `vfu-db` (PostgreSQL) y `vfu-backend` (Spring Boot con su **Tomcat embebido**) |
| Imagen del backend | Dos etapas: compila con Maven y la imagen final solo lleva el JRE 21 y el `.jar`; se ejecuta con un usuario sin privilegios (`vfu`, uid 1001) |
| Puertos | **8443/HTTPS** (API). PostgreSQL en 5432 |
| Certificado SSL | Autofirmado, generado con **keytool** (`backend/scripts/generate-cert.ps1` / `.sh`): RSA 2048, 365 días, PKCS12, alias `vulnfollowup`, SAN `localhost`, `127.0.0.1` y `10.0.2.2` (emulador Android). Solo TLS 1.3 y 1.2 |
| Secretos | Solo en variables de entorno (`.env`, que está en `.gitignore`). En el repositorio solo está la plantilla `.env.example` |
| Docker | Docker Engine 29.10.1 (Docker Desktop), Docker Compose v5.8.1 |

### 1.5 Entorno de clientes y pruebas

| Elemento | Versión |
|---|---|
| Cliente web | Ionic 9 + Angular 22.2.3 + TypeScript 6 (Aarón Hernández) |
| App Android | Kotlin 2.2.10 + Jetpack Compose (Material 3, BOM 2026.02.01), MVVM, Retrofit 3.0.0 + OkHttp 4.12.0, kotlinx.serialization 1.9.0; minSdk 26, targetSdk 37; probada en emulador Pixel 9 (API 35). Android Studio con AGP 9.5.3 y Gradle 9.6.0 |
| Postman | 12.39.2 (app de escritorio) |
| Newman | 6.2.3 |

---

## 2. Arquitectura y datos

### 2.1 Arquitectura por capas

![Arquitectura por capas](diagramas/arquitectura-capas.png)

| Capa | Paquete | Responsabilidad |
|---|---|---|
| Seguridad | `security` | Valida el JWT de cada petición, aplica las reglas por rol de `SecurityConfig` y devuelve 401/403 en JSON |
| Controladores REST | `controller` | Reciben y devuelven **DTOs** (records de Java) y validan la entrada con `@Valid`. No tienen lógica de negocio. `GlobalExceptionHandler` convierte cada excepción en un JSON de error común |
| DTOs | `dto` | Contrato con los clientes. Las entidades nunca salen de la API, así no se filtran campos internos ni se crean bucles JSON |
| Servicios | `service`, `cvss`, `importer` | Reglas de negocio y transacciones (`@Transactional`): validación CVSS, ciclo de estados, bloqueo optimista, regla "proveedor en riesgo", auditoría |
| Acceso a datos JPA | `repository` | Interfaces Spring Data JPA. Los filtros combinados se hacen con `Specification` y los listados usan `@EntityGraph` para evitar el problema N+1 |
| Acceso a datos JDBC | `repository/jdbc` | `PendingVulnerabilityDao`: interfaz + implementación con `NamedParameterJdbcTemplate` y SQL escrita a mano (`JOIN`, `GROUP BY`, `string_agg` y cálculo de "vencida") para el informe de pendientes |
| Entidades | `entity` | Mapeo JPA de las tablas, con `@Version` en las entidades que se editan |
| Arranque | `bootstrap`, `config` | `InitialDataLoader` (CU1) y la configuración del `ExecutorService` |

¿Por qué hay **JPA y JDBC** a la vez? Cada tecnología se usa donde aporta más:

- **JPA** se usa para el CRUD y las relaciones (N:M, histórico), donde trabajar con objetos ahorra código.
- **JDBC** se usa para el informe, que es una consulta de solo lectura con agregaciones. Es más claro escribirla en SQL y mapear cada fila a un `record` que cargar entidades enteras.

### 2.2 Modelo entidad-relación

![Modelo ER](diagramas/modelo-er.png)

Justificación de las decisiones principales:

- **Vulnerabilidad ↔ Activo es N:M** (`vulnerability_asset`): una misma CVE (p. ej. Spring4Shell) puede afectar a varios activos, y un activo puede tener muchas vulnerabilidades.
- **Proveedor TIC 1:N Activo** (`asset.provider_id`): cada activo lo presta como mucho un proveedor. Así el informe por proveedor se resuelve con un JOIN.
- **Histórico CVSS** (`cvss_assessment`): cada revaloración se guarda aparte, para poder explicar por qué cambió la severidad y quién la cambió.
- **Comentarios y evidencias** (`vuln_comment`): la evidencia de remediación se guarda con su autor y su fecha. DORA exige poder demostrar la remediación.
- **Auditoría** (`audit_log`): cada alta, cambio de estado o importación queda registrada con el usuario.
- **Coherencia también en la BD**: hay restricciones `CHECK` para la puntuación (0-10), que el vector empiece por la versión indicada, que la severidad cuadre con la puntuación, y los valores permitidos de estados, tipos y criticidad, y `UNIQUE` en los nombres y códigos. Aunque el backend ya valida, la base de datos es la última barrera.
- **Columna `version`** en activos, vulnerabilidades y proveedores para el **bloqueo optimista**: si dos analistas editan a la vez, el segundo recibe un 409 en lugar de sobrescribir sin saberlo.
- **Usuarios y roles N:M** (`app_user_role`), con la contraseña guardada siempre como hash BCrypt.

---

## 3. Estrategia de concurrencia y seguridad

### 3.1 Concurrencia: importación en segundo plano

La importación de un JSON grande es la tarea pesada del sistema. Si se hiciera dentro de la petición HTTP, el hilo de Tomcat quedaría bloqueado y el cliente esperaría sin respuesta.

![Concurrencia de la importación](diagramas/concurrencia-importacion.png)

| Pieza | Clase | Por qué |
|---|---|---|
| **`ExecutorService`** de tamaño fijo | `AsyncConfig` (bean `importExecutor`, 2 hilos `vfu-import-N`, configurable con `IMPORT_THREADS`) | La petición responde al momento **202 Accepted** y el trabajo se hace en segundo plano. El tamaño fijo limita los recursos que se pueden consumir. Al parar la aplicación se llama a `shutdown()` |
| **`ConcurrentHashMap`** | `ImportJobService.jobs` | Varios hilos (Tomcat y los del pool) leen y escriben el registro de trabajos a la vez sin bloquear el mapa entero |
| **`ReentrantLock(true)`** (justo) | `ImportJobService.importLock` | **Recurso compartido protegido**: la escritura de vulnerabilidades. Dos importaciones simultáneas podrían validar contra la misma BD, ver que un código "no existe" y guardarlo las dos (condición de carrera de comprobar y luego actuar). Con el lock se ejecutan de una en una y en orden de llegada (*fair*), y se libera siempre en un `finally` |
| **`AtomicInteger`** | `succeededImports`, `failedImports`, `importedRecords` | Contadores compartidos que actualizan varios hilos. `incrementAndGet()` es atómico, así que no se pierden actualizaciones |
| Métodos `synchronized` | `ImportJob.start/done/fail/snapshot` | El estado de cada trabajo lo escribe el hilo del pool y lo lee el de Tomcat; así nunca se lee un estado a medias |

**Demostración (test `ImportConcurrencyTest`):**

1. Un contador **sin sincronizar** más una `CyclicBarrier` que obliga a dos hilos a leer a la vez: el resultado es 1 en lugar de 2 (**actualización perdida**).
2. El mismo caso con `AtomicInteger`: 8 hilos × 10 000 incrementos dan exactamente 80 000.
3. 10 importaciones enviadas a la vez: nunca hay más de 1 dentro del lock, terminan las 10 y los contadores dan 230 registros.
4. Un fichero con errores queda FAILED con su informe.

Además del lock, la base de datos tiene `UNIQUE (code)` y las entidades tienen `@Version`, de modo que el último recurso ante cualquier carrera es un 409, nunca datos corruptos.

### 3.2 Transacciones y rollback de la importación

`VulnerabilityImporter.importAll` es `@Transactional`:

1. Primero se validan **todos** los registros (`VulnerabilityImportValidator`).
2. Si hay un solo error, se lanza `ImportValidationException` y no se escribe nada.
3. Si falla la BD a mitad de la escritura, la transacción se deshace entera.

El trabajo termina FAILED con un informe del tipo "Registro N (código): motivo". En la carga inicial (CU1) se usa un `TransactionTemplate`, porque `@Transactional` no actúa en llamadas dentro de la propia clase (no pasan por el proxy de Spring).

### 3.3 Seguridad

| Medida | Cómo |
|---|---|
| **SSL/TLS** | Tomcat solo en HTTPS (8443), TLS 1.3/1.2, certificado PKCS12 generado con keytool. La ruta y la contraseña llegan por variables de entorno |
| **Autenticación** | `POST /api/auth/login` → JWT **HS256** firmado con `JWT_SECRET` (32 o más caracteres; si es más corto, el backend no arranca) y caducidad de 120 min. Sesión *stateless* (sin cookies, por eso no hace falta CSRF) |
| **Contraseñas** | **BCrypt** (con sal incluida en el hash), mediante el `DelegatingPasswordEncoder` de Spring (prefijo `{bcrypt}`). Nunca se guardan ni se registran en claro |
| **RBAC en el servidor** | Primera barrera en `SecurityConfig`: `GET /api/**` para los 3 roles y escritura solo ADMIN/ANALYST. Segunda barrera con `@PreAuthorize` en cada método (p. ej. proveedores solo `hasRole('ADMIN')`, aunque un ANALYST pueda escribir en el resto). Aunque la web oculte botones, la API comprueba siempre el rol |
| **Errores** | 401/403 en JSON (`JsonSecurityErrorHandler`) y el resto con `GlobalExceptionHandler`: mismo formato, sin trazas internas |
| **Validación de entrada** | Bean Validation en todos los DTOs. Además, en el servicio se aplican las reglas de negocio (CVSS, transiciones, evidencias) |
| **Inyección SQL** | JPA con parámetros y el DAO JDBC con parámetros con nombre (`:providerId`): nunca se concatena texto en la SQL |
| **CORS** | Solo los orígenes de la web y de Ionic (`CORS_ORIGINS`) |
| **Contenedor** | El backend se ejecuta como usuario sin privilegios |
| **Secretos** | `.env`, `certs/` y `*.p12` en `.gitignore`. En el repositorio solo hay cuentas sintéticas de prueba |

---

## 4. Casos de uso y diagramas de flujo

El catálogo completo, con actores, precondiciones, flujo principal, flujos alternativos con su código HTTP, postcondiciones y un diagrama de flujo por caso, está en [`docs/casos-de-uso`](../../casos-de-uso/README.md):

| CU | Nombre | Puntos de decisión destacados |
|---|---|---|
| CU0 | Autenticación y control de acceso | BCrypt, JWT, 401 frente a 403 |
| CU1 | Preparar el entorno | Variables obligatorias, Flyway, carga solo si la tabla está vacía |
| CU2 | Registrar y mantener un activo | Validación, nombre único (409), bloqueo optimista (409) |
| CU3 | Registrar una vulnerabilidad | **Validación CVSS** (versión-vector, formato Base, rango) y severidad calculada por el backend |
| CU4 | Gestionar la remediación | Transiciones permitidas, responsable obligatorio, evidencia obligatoria, 409 |
| CU5 | Consultar evidencias | Filtros combinados, paginación, dashboard |
| CU6 | Importación masiva JSON | 202, `ExecutorService`, `ReentrantLock`, **rollback completo** e informe |
| CU7 | Proveedores TIC (DORA) | Solo ADMIN, consulta JDBC, regla "en riesgo" |

Todos se pueden reproducir con la colección de Postman de `backend/tests` (53 peticiones con tests automáticos).
