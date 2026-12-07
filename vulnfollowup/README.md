# VulnFollowUp

> Platform to manage and prioritise vulnerabilities — Proyecto Intermodular 2º DAM (2026-2027), Instituto Nebrija.

## Authors
- Aarón Hernández Moreno
- Víctor de Lucas Fernández

## Description
_TODO_

## Architecture
_TODO_ (backend REST API + desktop/web client + Android app + relational database)

## Repository structure
```
backend/          REST API and ICT providers (PSP + AD + SGE)
desktop-client/   Desktop client / web SPA (DI)
android-app/      Android app (PMDM)
database/         SQL scripts and initial data
data/             JSON/CSV files for initial load
docs/             Documentation (API, English, IPE, SGE, digitalisation, sustainability)
```

## Requirements
- Docker Desktop (recommended), **or**
- Java 21 + Maven 3.9 + PostgreSQL 16 (to run the backend without Docker)

## Installation and configuration
The API runs **only over HTTPS** (port 8443) with a local self-signed certificate.

```powershell
cd vulnfollowup
copy .env.example .env        # then edit DB_PASSWORD, JWT_SECRET and SSL_KEYSTORE_PASSWORD

# 1. Create the local SSL certificate (keytool, PKCS12) -> certs/vulnfollowup.p12
powershell -ExecutionPolicy Bypass -File backend\scripts\generate-cert.ps1
#    (Linux/macOS/Git Bash: bash backend/scripts/generate-cert.sh)

# 2. Start PostgreSQL + backend
docker compose up --build
```
- Health check: https://localhost:8443/actuator/health
- API docs (Swagger UI): https://localhost:8443/swagger-ui.html
- API contract with examples: [`docs/api/README.md`](docs/api/README.md)
- Data model and SQL scripts: [`database/README.md`](database/README.md)

The certificate is self-signed, so the browser shows a warning the first time: choose *Advanced → Continue to localhost*. In Postman, turn off *SSL certificate verification* in Settings (or add `certs/vulnfollowup.p12` as a client certificate).
The certificate file and its password are never committed to Git (`certs/` and `.env` are in `.gitignore`).

On start-up the backend creates the database with Flyway and loads `data/assets.json`, `data/providers.json` and `data/vulnerabilities_ok.json` (use case CU1). The same schema and data are also available as plain SQL scripts: `database/schema.sql` and `database/data.sql`.

To run the backend without HTTPS (only for debugging), set `SSL_ENABLED=false` and `SERVER_PORT=8080`.

Run the backend tests: `cd backend && mvn test`

## Usage
_TODO_

## Test users
| User | Role | Password |
|------|------|----------|
| admin | ADMIN | admin123 |
| analyst | ANALYST | analyst123 |
| viewer | VIEWER | viewer123 |

These are synthetic test accounts. Passwords are stored as BCrypt hashes.
