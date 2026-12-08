# VulnFollowUp API — HTTP contract

This is the contract shared by the web client (Angular) and the Android app.
Both clients talk **only** to this API; they never access the database.

- Base URL (local): `https://localhost:8443` (HTTPS only, self-signed certificate)
- Android emulator: `https://10.0.2.2:8443` (the certificate includes this IP)
- Interactive docs (Swagger UI): `https://localhost:8443/swagger-ui.html`
- Format: JSON, UTF-8. Dates `YYYY-MM-DD`, timestamps ISO-8601.

Status legend: ✅ implemented · 🔜 planned (shape agreed, use mock data until it is ready)

---

## 1. Authentication

All endpoints except login, `/actuator/health` and Swagger require a JWT:

```
Authorization: Bearer <accessToken>
```

The token expires after 120 minutes (configurable). When the API returns `401`, the client must go back to the login screen.

### ✅ `POST /api/auth/login`

Request:
```json
{ "username": "analyst", "password": "analyst123" }
```
Response `200`:
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "expiresAt": "2026-11-24T20:15:00Z",
  "username": "analyst",
  "fullName": "Ana Analista",
  "roles": ["ANALYST"]
}
```
Wrong credentials → `401`.

### ✅ `GET /api/auth/me`
Returns `{ "username", "fullName", "roles" }` for the current token.

### Test users

| Username | Password | Role |
|---|---|---|
| `admin` | `admin123` | ADMIN |
| `analyst` | `analyst123` | ANALYST |
| `viewer` | `viewer123` | VIEWER |

### Permissions

| Action | ADMIN | ANALYST | VIEWER |
|---|:-:|:-:|:-:|
| Read anything (`GET`) | ✔ | ✔ | ✔ |
| Create/edit assets and vulnerabilities, change status | ✔ | ✔ | ✘ (403) |
| Create/edit ICT providers | ✔ | ✘ (403) | ✘ (403) |

Roles are always checked in the backend. Hiding buttons in the UI is only for usability.

---

## 2. Error format (all endpoints, including 401 and 403)

```json
{
  "timestamp": "2026-11-24T18:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Datos de entrada no válidos",
  "fields": { "name": "must not be blank" }
}
```

| Code | When |
|---|---|
| 400 | Validation error (`fields` contains the details), malformed JSON, invalid enum value, incoherent CVSS |
| 401 | No token, invalid or expired token, wrong login. Body: `"message": "Autenticación requerida o token no válido"` |
| 403 | Authenticated but the role is not allowed. Body: `"message": "No tiene permisos para realizar esta operación"` |
| 404 | Resource not found |
| 409 | Duplicate (e.g. asset name), or **optimistic lock**: someone else modified the record. Reload and retry. |

---

## 3. Assets

Enums:
- `type`: `API`, `SERVER`, `DATABASE`, `WEB_APP`, `MOBILE_APP`, `NETWORK`, `OTHER`
- `environment`: `PRODUCTION`, `STAGING`, `TEST`, `DEVELOPMENT`
- `status`: `ACTIVE`, `INACTIVE`
- `exposure`: `INTERNET`, `INTERNAL`

### ✅ `GET /api/assets?type=&environment=&status=&owner=`
All filters are optional. `owner` is a partial, case-insensitive match.

Response `200`:
```json
[
  {
    "id": 1,
    "name": "API de pagos",
    "type": "API",
    "owner": "Equipo Pagos",
    "environment": "PRODUCTION",
    "status": "ACTIVE",
    "exposure": "INTERNET",
    "providerId": null,
    "providerName": null,
    "version": 0,
    "createdAt": "2026-11-24T18:00:00",
    "updatedAt": "2026-11-24T18:00:00"
  }
]
```

### ✅ `GET /api/assets/{id}`
Returns one asset, or `404`.

### ✅ `POST /api/assets` (ADMIN, ANALYST)
```json
{
  "name": "Servidor de backups",
  "type": "SERVER",
  "owner": "Equipo Sistemas",
  "environment": "PRODUCTION",
  "exposure": "INTERNAL",
  "providerName": null
}
```
Returns `201` with the asset. Duplicate name returns `409`.

### ✅ `PUT /api/assets/{id}` (ADMIN, ANALYST)
Send **all** the fields plus the `version` you received in the GET:
```json
{
  "name": "Servidor de backups",
  "type": "SERVER",
  "owner": "Equipo Sistemas",
  "environment": "PRODUCTION",
  "exposure": "INTERNAL",
  "status": "ACTIVE",
  "version": 0
}
```
If someone saved first, the API returns `409`. Show "modified by another user, reload".

### ✅ `PATCH /api/assets/{id}/deactivate` (ADMIN, ANALYST)
No body. Sets `status` to `INACTIVE`; assets are never deleted.

---

## 4. Vulnerabilities ✅

Enums:
- `status`: `OPEN`, `PENDING_REMEDIATION`, `RESOLVED`, `CLOSED`
- `severity`: `NONE`, `LOW`, `MEDIUM`, `HIGH`, `CRITICAL`
- `cvssVersion`: `"3.1"`, `"4.0"`

CVSS rules (validated by the API and also by the database):

| Score | Severity |
|---|---|
| 0.0 | NONE |
| 0.1 – 3.9 | LOW |
| 4.0 – 6.9 | MEDIUM |
| 7.0 – 8.9 | HIGH |
| 9.0 – 10.0 | CRITICAL |

- Version `3.1` requires a vector starting with `CVSS:3.1/`; version `4.0` requires `CVSS:4.0/`.
- The severity is **derived from the score** by the API. The client can show it in the form, but the API decides.

### ✅ `GET /api/vulnerabilities`
Query params (all optional, combinable): `severity`, `status`, `assetId`, `assigneeId`, `minScore`, `maxScore`, `q` (text in code/title), `page` (0-based), `size` (default 25, max 100), `sort` (default `cvssScore,desc`).

Sortable fields: `cvssScore`, `publishedDate`, `targetDate`, `code`, `title`, `status`, `createdAt`, `updatedAt`. Any other field returns `400`.

Response `200` (paginated):
```json
{
  "content": [
    {
      "id": 12,
      "code": "CVE-2021-44228",
      "title": "Log4Shell - RCE in Apache Log4j",
      "status": "PENDING_REMEDIATION",
      "cvssVersion": "3.1",
      "cvssScore": 10.0,
      "severity": "CRITICAL",
      "assets": [{ "id": 4, "name": "Servidor de aplicaciones Tomcat" }],
      "assignee": { "id": 2, "username": "analyst", "fullName": "Ana Analista" },
      "targetDate": "2026-12-01"
    }
  ],
  "page": 0,
  "size": 25,
  "totalElements": 23,
  "totalPages": 1
}
```

### ✅ `GET /api/vulnerabilities/{id}`
Full detail:
```json
{
  "id": 12,
  "code": "CVE-2021-44228",
  "title": "Log4Shell - RCE in Apache Log4j",
  "description": "Apache Log4j2 JNDI features do not protect against attacker controlled LDAP...",
  "publishedDate": "2021-12-10",
  "status": "PENDING_REMEDIATION",
  "cvssVersion": "3.1",
  "cvssVector": "CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:C/C:H/I:H/A:H",
  "cvssScore": 10.0,
  "severity": "CRITICAL",
  "assets": [{ "id": 4, "name": "Servidor de aplicaciones Tomcat" }],
  "assignee": { "id": 2, "username": "analyst", "fullName": "Ana Analista" },
  "targetDate": "2026-12-01",
  "references": ["https://nvd.nist.gov/vuln/detail/CVE-2021-44228"],
  "comments": [
    {
      "id": 3,
      "author": "analyst",
      "text": "Patch scheduled for Friday",
      "evidence": "Change request CR-1042",
      "createdAt": "2026-11-24T18:00:00"
    }
  ],
  "version": 2,
  "createdAt": "2026-11-20T10:00:00",
  "updatedAt": "2026-11-24T18:00:00"
}
```

### ✅ `POST /api/vulnerabilities` (ADMIN, ANALYST) — CU3
```json
{
  "code": "VFU-0021",
  "title": "Weak TLS configuration in payments API",
  "description": "TLS 1.0 is still enabled",
  "publishedDate": "2026-11-20",
  "cvssVersion": "3.1",
  "cvssVector": "CVSS:3.1/AV:N/AC:H/PR:N/UI:N/S:U/C:H/I:N/A:N",
  "cvssScore": 5.9,
  "assetIds": [1],
  "references": []
}
```
It is created with `status: OPEN`. Returns `201`.

Validation:
- `code`: a CVE (`CVE-2021-44228`) or an internal id (`VFU-0001`). Duplicate code returns `409`.
- `assetIds`: at least one; all must exist and be `ACTIVE`, otherwise `400`.
- `publishedDate`: today or in the past.

Incoherent CVSS returns `400` with every problem listed in `errors`:
```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Valoración CVSS incoherente",
  "errors": ["El vector es de la versión 3.1 pero se ha indicado la versión 4.0"]
}
```

### ✅ `PUT /api/vulnerabilities/{id}` (ADMIN, ANALYST)
Same body as POST plus `version` (required). If the CVSS data changes, a new entry is added to the assessment history. A `CLOSED` vulnerability cannot be edited (`400`).

### ✅ `PATCH /api/vulnerabilities/{id}/status` (ADMIN, ANALYST) — CU4
```json
{
  "status": "RESOLVED",
  "assigneeId": 2,
  "targetDate": "2026-12-01",
  "comment": "Updated log4j to 2.17.1",
  "evidence": "Deployment #455",
  "version": 2
}
```
Only `status` and `version` are required.

Business rules (all return `400` with a clear `message`):
1. Allowed transitions: `OPEN → PENDING_REMEDIATION → RESOLVED → CLOSED`, and `RESOLVED → PENDING_REMEDIATION` (reopen). Keeping the same status is allowed (e.g. only change the assignee or add evidence). `CLOSED` is final: nothing can be changed.
2. To move to `PENDING_REMEDIATION`, the vulnerability must have an assignee (already assigned, or sent in `assigneeId`).
3. To move to `RESOLVED`, `evidence` is required.
4. The assignee must be an enabled user with role `ADMIN` or `ANALYST` (see `GET /api/users/assignable`).

`comment` and `evidence` are saved as a remediation comment. A stale `version` returns `409`.

### ✅ `POST /api/vulnerabilities/{id}/assessment` (ADMIN, ANALYST)
New CVSS assessment (the previous one is kept in the history):
```json
{ "cvssVersion": "4.0", "cvssVector": "CVSS:4.0/AV:N/AC:L/AT:N/PR:N/UI:N/VC:H/VI:H/VA:H/SC:N/SI:N/SA:N", "cvssScore": 9.3 }
```
Returns the updated detail. The severity is recalculated.

### ✅ `GET /api/vulnerabilities/{id}/assessments`
CVSS assessment history, newest first:
```json
[
  { "id": 2, "cvssVersion": "4.0", "cvssVector": "CVSS:4.0/...", "cvssScore": 9.3, "severity": "CRITICAL",
    "assessedBy": "analyst", "assessedAt": "2026-11-26T18:00:00" }
]
```

### ✅ `GET /api/users/assignable` (ADMIN, ANALYST)
Users that can be assigned as responsible for a remediation (for the "Assign" dropdown):
```json
[ { "id": 2, "username": "analyst", "fullName": "Ana Analista", "roles": ["ANALYST"] } ]
```

---

## 5. Dashboard ✅

### `GET /api/dashboard/summary` (any role)
Counts are calculated by the database (`GROUP BY`). All keys are always present (0 if there is none), ordered from most to least severe.
```json
{
  "total": 23,
  "bySeverity": { "CRITICAL": 9, "HIGH": 4, "MEDIUM": 8, "LOW": 2, "NONE": 0 },
  "byStatus": { "OPEN": 9, "PENDING_REMEDIATION": 8, "RESOLVED": 3, "CLOSED": 3 },
  "pending": 17,
  "overdue": 2
}
```
- `pending`: `OPEN` + `PENDING_REMEDIATION` (risk that is still open).
- `overdue`: pending vulnerabilities whose `targetDate` has already passed.

---

## 6. ICT providers (DORA) ✅

`criticality`: `LOW`, `MEDIUM`, `HIGH`, `CRITICAL`. Everybody can read; **only ADMIN** creates and edits
(an ANALYST gets `403`). Six providers are loaded at start-up from `data/providers.json`.

**"At risk" rule** (`atRisk` + `riskReasons`), checked every time a provider is read:

- **R1.** A `HIGH` or `CRITICAL` provider has a `CRITICAL` vulnerability still `OPEN` or `PENDING_REMEDIATION` in one of its assets.
- **R2.** `nextReviewDate` is already in the past (any criticality).

### ✅ `GET /api/providers` · `GET /api/providers/{id}`
```json
[
  {
    "id": 1,
    "name": "HostingSur S.L.",
    "serviceProvided": "Alojamiento cloud de la API de pagos y del portal web",
    "criticality": "CRITICAL",
    "contractRef": "HS-2025-014",
    "contractEnd": "2027-06-30",
    "nextReviewDate": "2027-03-15",
    "contactName": "Laura Méndez",
    "contactEmail": "soporte@hostingsur.example",
    "active": true,
    "atRisk": true,
    "riskReasons": ["Vulnerabilidad crítica CVE-2022-22965 (CVSS 9.8) sigue PENDING_REMEDIATION en API de pagos, API de pagos (preproducción)"],
    "assets": [
      { "id": 1, "name": "API de pagos" },
      { "id": 9, "name": "API de pagos (preproducción)" },
      { "id": 2, "name": "Portal web de clientes" }
    ],
    "version": 0
  }
]
```

### ✅ `POST /api/providers` (ADMIN) → `201` · `PUT /api/providers/{id}` (ADMIN) → `200`
```json
{
  "name": "CloudNorte S.L.",
  "serviceProvided": "Copias de seguridad externas",
  "criticality": "HIGH",
  "contractRef": "CN-2026-001",
  "contractEnd": "2028-01-31",
  "nextReviewDate": "2027-06-30",
  "contactName": "Iván Ruiz",
  "contactEmail": "soporte@cloudnorte.example",
  "active": true,
  "assetIds": [5],
  "version": 0
}
```
- Required: `name`, `serviceProvided`, `criticality`. `contactEmail` must be a valid e-mail.
- `assetIds`: the assets this provider serves. It **replaces** the previous list (`[]` = no assets; omit it to leave them as they are). Unknown id → `400`.
- `version` is required in `PUT` (the one read in the `GET`). Different version → `409` (someone else edited it).
- Duplicate name (case-insensitive) → `409`.

### ✅ `GET /api/providers/{id}/report`
Pending vulnerabilities (`OPEN` + `PENDING_REMEDIATION`) of the provider's assets, most severe first.
It is a hand-written SQL query run with **JDBC** (`JdbcPendingVulnerabilityDao`).
```json
{
  "provider": "HostingSur S.L.",
  "criticality": "CRITICAL",
  "nextReviewDate": "2027-03-15",
  "atRisk": true,
  "riskReasons": ["Vulnerabilidad crítica CVE-2022-22965 (CVSS 9.8) sigue PENDING_REMEDIATION en API de pagos, API de pagos (preproducción)"],
  "pendingCount": 7,
  "pending": [
    { "code": "CVE-2022-22965", "title": "Spring4Shell: ejecución remota de código en Spring Framework",
      "cvssScore": 9.8, "severity": "CRITICAL", "status": "PENDING_REMEDIATION", "targetDate": "2026-12-10",
      "overdue": false, "assignee": "Ana Analista", "assets": "API de pagos, API de pagos (preproducción)" }
  ],
  "generatedAt": "2026-12-07T19:30:00Z"
}
```

---

## 7. Imports and reports

### ✅ `POST /api/imports/vulnerabilities` (ADMIN, ANALYST)
Upload a JSON file with the same format as `data/vulnerabilities_ok.json` (multipart, field `file`, max 2 MB).
The import runs **in the background** (`ExecutorService`) and the answer is immediate:
`202 Accepted`, header `Location: /api/imports/{jobId}` and the job snapshot.

```bash
curl -k -H "Authorization: Bearer $TOKEN" -F "file=@data/vulnerabilities_with_errors.json" \
     https://localhost:8443/api/imports/vulnerabilities
```

The same file can also be sent as the **request body** (`Content-Type: application/json`, max 2 MB).
The Postman collection uses this form because it generates unique codes on every run:

```bash
curl -k -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
     --data-binary "@data/vulnerabilities_with_errors.json" https://localhost:8443/api/imports/vulnerabilities
```

### ✅ `GET /api/imports/{jobId}` (ADMIN, ANALYST)
```json
{
  "jobId": "7f0c…", "fileName": "vulnerabilities_with_errors.json", "requestedBy": "analyst",
  "status": "FAILED", "imported": 0,
  "errors": ["Registro 5 (VFU-0902): …", "…"],
  "createdAt": "…", "startedAt": "…", "finishedAt": "…", "thread": "vfu-import-1"
}
```
`status`: `PENDING` → `RUNNING` → `DONE` | `FAILED`. If one record fails, **nothing is saved** (rollback).
Two imports never write at the same time (a fair `ReentrantLock` serialises them).

### ✅ `GET /api/imports` · `GET /api/imports/stats` (ADMIN, ANALYST)
The latest jobs (most recent first) and the shared counters:
`{ "succeededImports": 3, "failedImports": 1, "importedRecords": 46, "jobsInMemory": 4 }`.

### ✅ `GET /api/reports/pending` (any role)
Same rows as `pending` in the provider report, but for the whole company (JDBC query without filter).

### 🔜 `POST /api/reports` · `GET /api/reports/{jobId}`
CSV/HTML report generated by an external process (`ProcessBuilder`); returns `202` with a `jobId`.

---

## 8. Health

`GET /actuator/health` returns `{ "status": "UP" }` (public). It is the first step of the demo.
