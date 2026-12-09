# VulnFollowUp

> Platform to manage and prioritise vulnerabilities — Proyecto Intermodular 2º DAM (2026-2027), Instituto Nebrija.

## Authors
- Aarón Hernández Moreno — web client (DI), UI/UX, cross-cutting modules
- Víctor de Lucas Fernández — backend REST API, database, security and concurrency

## Description
VulnFollowUp helps a financial company follow the vulnerabilities of its IT assets from the moment they are found until they are fixed and closed with evidence:

- **Assets** (APIs, servers, databases…) and the **ICT providers** that run them (DORA).
- **Vulnerabilities** with a validated **CVSS** assessment (version, Base vector, score and severity must be consistent).
- **Life cycle** `OPEN → PENDING_REMEDIATION → RESOLVED → CLOSED`, with an owner, a target date and evidence.
- **Bulk JSON import** that runs in the background and is all-or-nothing (rollback).
- **Three roles** checked on the server: `ADMIN`, `ANALYST` and `VIEWER`.

All data in this repository is synthetic or public (real CVEs from NVD). There is no personal data.

## Architecture

```
 Android app ─┐                                         ┌─ JPA / Hibernate (repositories)
              ├── HTTPS + JSON + JWT ──> Spring Boot API ┤                                ──> PostgreSQL 16
 Web (Ionic) ─┘          :8443                          └─ JDBC DAO (hand-written SQL)
                                            │
                                            └─ ExecutorService: background JSON imports
```

- The clients **only** talk to the REST API. They never access the database.
- The backend is split into layers: `controller` (REST + DTOs) → `service` (business rules) → `repository` (Spring Data JPA) and `repository/jdbc` (DAO with `NamedParameterJdbcTemplate`) → `entity`.
- Use cases and flow diagrams: [`docs/casos-de-uso`](docs/casos-de-uso/README.md).
- API contract with examples: [`docs/api/README.md`](docs/api/README.md). Interactive docs: `https://localhost:8443/swagger-ui.html`.
- Data model (ER diagram) and SQL scripts: [`database/README.md`](database/README.md).

## Repository structure
```
vulnfollowup/
├── backend/                 Spring Boot REST API (PSP + AD + SGE)
│   ├── src/main/java/…      controller, service, repository (JPA), repository/jdbc (DAO), entity, dto,
│   │                        security, importer, cvss, config, bootstrap
│   ├── src/main/resources/  application.yml and Flyway migrations (db/migration)
│   ├── src/test/java/…      JUnit 5 tests
│   ├── scripts/             generate-cert.ps1 / generate-cert.sh (local SSL certificate)
│   ├── tests/               Postman collection + environment, Newman scripts
│   └── Dockerfile
├── database/                schema.sql, data.sql and the ER model
├── data/                    initial JSON files (assets, providers, 23 vulnerabilities, file with errors)
├── desktop-client/          Web client: Ionic + Angular (DI)
├── android-app/             Android app: Kotlin + Jetpack Compose (PMDM), see android-app/README.md
├── docs/                    API, use cases, UI/UX, evidence, sustainability, English, IPE, SGE…
├── docker-compose.yml       PostgreSQL + backend
├── .env.example             template for the secrets (the real .env is never committed)
└── README.md
```

## Tech stack

| Part | Technology and version |
|---|---|
| Language / runtime | Java 21 (LTS) |
| Build | Maven 3.9 (inside the Docker image `maven:3.9-eclipse-temurin-21`) |
| Framework | Spring Boot 3.4.1: Web, Validation, Data JPA (Hibernate 6.6), Security, OAuth2 Resource Server (JWT HS256), Actuator |
| Database | PostgreSQL 16 (Docker), PostgreSQL JDBC driver, Flyway migrations |
| API docs | springdoc-openapi 2.7.0 (Swagger UI) |
| Infrastructure | Docker Engine 29.10 + Docker Compose v5.8, embedded Tomcat on **HTTPS port 8443**, certificate created with **keytool** (PKCS12) |
| Tests | JUnit 5.11, Mockito 5.14, Spring Security Test; Postman 12.39 / Newman 6.2 |
| Web client | Ionic 9 + Angular 22 (see [`desktop-client/README.md`](desktop-client/README.md)) |
| Android app | Kotlin 2.2 + Jetpack Compose (Material 3, Compose BOM 2026.02.01), Retrofit 3 + OkHttp 4.12, kotlinx.serialization 1.9, minSdk 26 / targetSdk 37 (see [`android-app/README.md`](android-app/README.md)) |

## Requirements
- **Docker Desktop** (recommended). Nothing else is needed to run the backend.
- Optional, to run the backend without Docker: Java 21, Maven 3.9 and PostgreSQL 16.
- Optional, for the API tests: Postman, or Node.js + Newman (`npm install -g newman`).

## Step-by-step setup

All commands run from the `vulnfollowup` folder (Windows PowerShell; on Linux/macOS use the `.sh` scripts).

### 1. Configure the secrets
```powershell
copy .env.example .env
```
Edit `.env` and set your own values for `DB_PASSWORD`, `JWT_SECRET` (32 or more random characters) and `SSL_KEYSTORE_PASSWORD`.
`.env` is in `.gitignore`: it is never uploaded to the repository.

### 2. Create the local SSL certificate
```powershell
powershell -ExecutionPolicy Bypass -File backend\scripts\generate-cert.ps1
# Linux / macOS / Git Bash:  bash backend/scripts/generate-cert.sh
```
The script uses `keytool` to create a self-signed certificate (RSA 2048, valid for 365 days, for `localhost`, `127.0.0.1` and `10.0.2.2`, the Android emulator) in `certs/vulnfollowup.p12`, protected with `SSL_KEYSTORE_PASSWORD`. The `certs/` folder is in `.gitignore`.
The same script also exports the **public** certificate to `android-app/app/src/debug/res/raw/vulnfollowup_local.crt`, so the Android app (debug build) trusts this local server over HTTPS without turning off TLS checks.

### 3. Start the database and the backend
```powershell
docker compose up -d --build
docker compose logs -f backend      # wait for "Started VulnFollowUpApplication"
```
On start-up (use case CU1):
- **Flyway** creates the schema and the three test users (BCrypt hashes).
- The backend loads `data/assets.json` (10 assets), `data/providers.json` (6 ICT providers) and `data/vulnerabilities_ok.json` (23 vulnerabilities). Each file is loaded **only if its table is empty**, so restarting does not duplicate anything.

Check that the API is up: open <https://localhost:8443/actuator/health>. It should show `{"status":"UP"}`.
The certificate is self-signed, so the browser shows a warning the first time: choose *Advanced → Continue to localhost*.

### 4. (Alternative) Create the database with the SQL scripts
The same schema and data can be created by hand on an **empty** database (for example after `docker compose down -v` and starting only the database with `docker compose up -d db`):
```powershell
docker cp database vfu-db:/tmp/database
docker exec vfu-db psql -U vfu -d vulnfollowup -f /tmp/database/schema.sql
docker exec vfu-db psql -U vfu -d vulnfollowup -f /tmp/database/data.sql
```
`data.sql` runs in a single transaction and stops at the first error.

### 5. (Optional) Run the backend without Docker
Start PostgreSQL 16 yourself, create the database and set the same variables as in `.env` (`DB_URL`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET`, `SSL_KEYSTORE_PASSWORD`). Then:
```powershell
cd backend
mvn spring-boot:run
```
For debugging only, you can turn HTTPS off with `SSL_ENABLED=false` and `SERVER_PORT=8080`.

### 6. Reset everything
```powershell
docker compose down -v      # -v also deletes the database volume
```

## Test users

| User | Role | Password | Can do |
|---|---|---|---|
| `admin` | ADMIN | `admin123` | Everything, including ICT providers |
| `analyst` | ANALYST | `analyst123` | Create and edit assets and vulnerabilities, change states, import JSON |
| `viewer` | VIEWER | `viewer123` | Read only (lists, details, dashboard, reports) |

These are synthetic test accounts for local development. Passwords are stored as BCrypt hashes, never in plain text.

## Running the tests

### Backend unit tests (JUnit 5)
```powershell
cd backend
mvn test
```
They cover the CVSS validator, the state machine, the JWT service, the JSON import validator (using the real files in `data/`), the concurrency of the imports (lost update without synchronisation vs. `AtomicInteger` / `ReentrantLock`), the provider risk rule and the sync between the SQL scripts and the JSON files.
In IntelliJ: right-click `backend/src/test/java` → *Run 'All Tests'*.

### API tests (Postman / Newman)
The collection is in [`backend/tests`](backend/tests/README.md): 53 requests with automatic checks. It tests login with the three roles, assets and vulnerabilities (create, filter, invalid data), CVSS validation, state changes, JSON import with rollback, ICT providers, and rejected requests (401, 403, 400, 409).

**Postman:**
1. *Import* `backend/tests/VulnFollowUp.postman_collection.json` and `VulnFollowUp.local.postman_environment.json`.
2. Select the environment **VulnFollowUp local (HTTPS 8443)**.
3. *Settings → General →* turn **SSL certificate verification** off (local self-signed certificate).
4. *Run collection* (folders 00 to 07).

**Newman (command line):**
```powershell
npm install -g newman
powershell -ExecutionPolicy Bypass -File backend\tests\run-newman.ps1
```
The collection can run again and again without resetting the database: every run uses new names and codes.

## Main endpoints

| Method | Path | Roles |
|---|---|---|
| `POST` | `/api/auth/login` | public |
| `GET` | `/api/assets`, `/api/vulnerabilities`, `/api/dashboard/summary`, `/api/providers` | all roles |
| `POST` / `PUT` | `/api/assets`, `/api/vulnerabilities` | ADMIN, ANALYST |
| `PATCH` | `/api/vulnerabilities/{id}/status` | ADMIN, ANALYST |
| `POST` | `/api/vulnerabilities/{id}/assessment` | ADMIN, ANALYST |
| `POST` / `GET` | `/api/imports/vulnerabilities`, `/api/imports/{jobId}` | ADMIN, ANALYST |
| `POST` / `PUT` | `/api/providers` | ADMIN only |
| `GET` | `/api/providers/{id}/report`, `/api/reports/pending` | all roles |

The full contract, with request and response examples, is in [`docs/api/README.md`](docs/api/README.md).

## UI/UX Design & Prototypes
- **Figma (public, read-only):** [VulnFollowUp – Wireframes](https://www.figma.com/design/58M06ufFitoNzHNUolLmsS/VulnFollowUp-%E2%80%93-Wireframes) — by Aarón Hernández
- Low-fidelity wireframes of the main screens, for desktop (1440×900) and mobile (390×844):

| Desktop | Mobile |
|---|---|
| D1 Login · D2 Dashboard · D3 Vulnerabilities · D4 New vulnerability (CVSS) · D5 Assets · D6 ICT providers (DORA) · D7 JSON import | M1 Login · M2 Side menu · M3 Assets · M4 Vulnerabilities · M5 Dashboard |

- Static export of the wireframes (SVG + PNG): [`docs/ui`](docs/ui)
- Style guide of the web client: [`docs/di/style-guide.md`](docs/di/style-guide.md)

## Security notes
- HTTPS only (TLS 1.2 / 1.3), self-signed certificate for local use.
- Stateless JWT authentication; role checks on the server (`SecurityConfig` + `@PreAuthorize`).
- BCrypt password hashes. No secrets in the repository: everything comes from environment variables (`.env`).
- The same JSON error format for every error (400, 401, 403, 404, 409, 413), without stack traces.
- Logs never include passwords or tokens.
