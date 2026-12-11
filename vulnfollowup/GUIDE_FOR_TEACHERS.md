# VulnFollowUp – Step-by-step guide for teachers

This guide explains how to run and check the **Hito de Seguimiento (60-70 %)** on a clean computer, from zero, without changing any source code.
It takes about **15 minutes**, and most of that time is spent downloading the Docker images the first time.

- Authors: Aarón Hernández Moreno and Víctor de Lucas Fernández (2.º DAM, 2026-2027)
- Full technical details: [`README.md`](README.md) · Project report (PDF): [`docs/memoria/Memoria_VulnFollowUp_Hito_Seguimiento.pdf`](docs/memoria/Memoria_VulnFollowUp_Hito_Seguimiento.pdf)

---

## 0. What you need

| Tool | Needed for | Required? |
|---|---|---|
| **Docker Desktop** (running) | Database + backend | Yes |
| **Postman** (desktop app) | API tests | Yes (or Newman) |
| Node.js 22+ and Newman (`npm install -g newman`) | API tests from the command line | Optional |
| Node.js 22+ and Ionic CLI (`npm install -g @ionic/cli`) | Web client | Optional |
| Android Studio + an emulator | Android app | Optional |

You do **not** need Java or Maven installed: the backend is compiled inside Docker. If no JDK is installed, the certificate script also uses Docker.

> All commands are for **Windows PowerShell** and must be run from the `vulnfollowup` folder.
> On Linux or macOS, use the `.sh` scripts mentioned next to each step.

Before starting, make sure that ports **8443** and **5432** are free (stop any other PostgreSQL or old VulnFollowUp containers).

---

## Step 1 – Get the project

Clone the repository (or unzip the delivered zip) and open a terminal in the `vulnfollowup` folder:

```powershell
git clone https://github.com/aaronhernandez20/proyectoIntermodular_AaronHVictorD.git
cd proyectoIntermodular_AaronHVictorD\vulnfollowup
```

![Project unzipped: ENTREGA_LEEME and the vulnfollowup folder](docs/guide-images/01-project-unzipped.png)

## Step 2 – Create the configuration file (`.env`)

The repository contains no passwords. Copy the template:

```powershell
copy .env.example .env
notepad .env
```

Change these three values (any values work, they are only for your computer):

| Variable | Example | Rule |
|---|---|---|
| `DB_PASSWORD` | `Teacher2026db` | any text |
| `JWT_SECRET` | `this-is-a-long-random-secret-for-the-teacher-test-2026` | **32 characters or more**, otherwise the backend does not start |
| `SSL_KEYSTORE_PASSWORD` | `Teacher2026ssl` | 6 characters or more |

Save and close the file.

## Step 3 – Create the local SSL certificate

```powershell
powershell -ExecutionPolicy Bypass -File backend\scripts\generate-cert.ps1
# Linux / macOS:  bash backend/scripts/generate-cert.sh
```

✅ **Expected:** two green lines, `Certificado listo: ...\certs\vulnfollowup.p12` and `Certificado público para Android: ...vulnfollowup_local.crt`.

The script uses `keytool` (from a local JDK or, if there is none, from the `eclipse-temurin:21-jre` Docker image). It creates a self-signed certificate (RSA 2048, 365 days) for `localhost`, `127.0.0.1` and `10.0.2.2` (Android emulator).

![Certificate created with keytool](docs/evidencias/victor/16-certificado-ssl-keytool.png)

## Step 4 – Start the database and the backend

```powershell
docker compose up -d --build
docker compose logs -f backend
```

Wait until the log shows that `VulnFollowUpApplication` has started (the first build takes a few minutes). Press `Ctrl + C` to stop following the log; the containers keep running.

✅ **Expected in the log:**
- Flyway applies migrations `V1` (schema) and `V2` (test users).
- The initial data is loaded: **10 assets, 6 ICT providers and 23 vulnerabilities** (the vulnerabilities go through the transactional importer).
- Tomcat started on port **8443 (https)**.

![Backend started in Docker on HTTPS port 8443](docs/evidencias/victor/20-docker-backend-https-8443-arrancado.png)

## Step 5 – Check that the API is up (HTTPS)

Open <https://localhost:8443/actuator/health> in the browser.
The certificate is self-signed, so the browser shows a warning: choose **Advanced → Continue to localhost**.

✅ **Expected:** `{"status":"UP"}`

![Health check over HTTPS](docs/evidencias/victor/18-https-8443-health-up.png)

Interactive API documentation (Swagger): <https://localhost:8443/swagger-ui.html>

## Step 6 – Run the Postman collection

1. Open Postman → **Import** → select both files in `backend/tests/`:
   - `VulnFollowUp.postman_collection.json`
   - `VulnFollowUp.local.postman_environment.json`
2. Top right, select the environment **VulnFollowUp local (HTTPS 8443)**.
3. **Settings (⚙) → General →** turn **SSL certificate verification** **OFF** (local self-signed certificate).
4. Right-click the collection → **Run collection** → run folders **00 to 07** → **Run**.

✅ **Expected:** all tests pass (**125 checks, 0 failures**).
The collection can be run again and again: every run creates new names and codes, so the database does not need to be reset.

![Postman runner: 125 checks passed, 0 failed](docs/evidencias/victor/26-postman-coleccion-125-tests-ok.png)

Folder **08 (optional)** uploads `data/vulnerabilities_with_errors.json` as a file. In the Postman app, select that file in the request body if Postman asks for it. With Newman it works automatically:

```powershell
powershell -ExecutionPolicy Bypass -File backend\tests\run-newman.ps1
```

## Step 7 – What each part of the collection proves

| Folder | Hito requirement it checks |
|---|---|
| 00 · Preparación | API running over HTTPS |
| 01 · Autenticación (CU0) | Login with the **three roles** (JWT), wrong password → 401, missing field → 400 |
| 02 · Seguridad | No token → 401, tampered token → 401, **VIEWER cannot write** → 403, **ANALYST cannot manage providers** → 403 |
| 03 · Activos (CU2) | Create and **filter assets**, duplicated name → 409, invalid data → 400, optimistic locking → 409 |
| 04 · Vulnerabilidades (CU3-CU5) | Create and **filter vulnerabilities**, **CVSS validation** (version 4.0 with a 3.1 vector → 400, score 11.5 → 400), life cycle and state changes |
| 05 · Importación JSON (CU6) | **Import of 20 vulnerabilities** in the background (202 → DONE); a batch with 2 errors → **FAILED with a report and full rollback** (the 18 valid records are not saved) |
| 06 · Proveedores TIC (CU7) | Provider list, report with the **JDBC DAO**, only ADMIN can create providers |
| 07 · Dashboard | Summary by severity and state |

![All requests of the collection in green](docs/evidencias/victor/28-postman-grid-todas-las-peticiones.png)

## Step 8 – Manual checks (optional)

You can also log in from Postman, Swagger, the web client or the Android app with these **synthetic test users**:

| User | Password | Role | Can do |
|---|---|---|---|
| `admin` | `admin123` | ADMIN | Everything, including ICT providers |
| `analyst` | `analyst123` | ANALYST | Assets, vulnerabilities, state changes, JSON import |
| `viewer` | `viewer123` | VIEWER | Read only |

Passwords are stored as **BCrypt** hashes. You can check it in the database:

```powershell
docker exec -it vfu-db psql -U vfu -d vulnfollowup -c "select username, password from app_user;"
```

## Step 9 – Backend unit tests (optional, needs Java 21 + Maven 3.9)

```powershell
cd backend
mvn test
```

✅ **Expected:** `Tests run: 37, Failures: 0, Errors: 0`. They include the concurrency tests (`ImportConcurrencyTest`: lost update without synchronisation vs. `AtomicInteger` and `ReentrantLock`).
In IntelliJ: right-click `backend/src/test/java` → **Run 'All Tests'**.

## Step 10 – Clients (optional)

**Web client (Ionic + Angular)** – login, side menu by role and the Assets screen working against the API:

```powershell
cd desktop-client
npm install
ionic serve
```

Open <http://localhost:8100> and log in with `analyst / analyst123`.
Step 5 must be done first in the same browser (accept the certificate), otherwise the login shows a connection error.

![Web client connected to the backend (Assets screen)](docs/evidencias/aaron/03-web-conectada-al-backend.png)

**Android app (Kotlin + Jetpack Compose)** – login, dashboard, vulnerabilities, assets and side menu:

1. Make sure Step 3 has been done (it creates `android-app/app/src/debug/res/raw/vulnfollowup_local.crt`).
2. Open the `android-app` folder in **Android Studio**, wait for the Gradle sync and press **Run** with an emulator (tested with Pixel 9, API 35).
3. Log in with `analyst / analyst123`. The app connects to `https://10.0.2.2:8443/api` and trusts only the local certificate (TLS checks are not disabled).

<p><img src="docs/evidencias/victor/29-android-login.png" width="180" alt="Android login"> <img src="docs/evidencias/victor/30-android-panel-de-control.png" width="180" alt="Android dashboard"> <img src="docs/evidencias/victor/31-android-vulnerabilidades.png" width="180" alt="Android vulnerabilities"></p>

## Step 11 – Stop and clean up

```powershell
docker compose down        # stop the containers (keeps the data)
docker compose down -v     # stop and delete the database (next start loads the initial data again)
```

---

## Troubleshooting

| Problem | Solution |
|---|---|
| `Define DB_PASSWORD / JWT_SECRET / SSL_KEYSTORE_PASSWORD en el fichero .env` | The `.env` file is missing or a value is empty (Step 2). |
| The backend stops right after starting | `JWT_SECRET` has fewer than 32 characters, or the certificate is missing (Step 3). See `docker compose logs backend`. |
| `port is already allocated` (8443 or 5432) | Another PostgreSQL or an old VulnFollowUp container is running. Stop it, or run `docker compose down` in the other folder. |
| `Ya existe ...vulnfollowup.p12` | The certificate already exists. If `SSL_KEYSTORE_PASSWORD` was changed afterwards, delete the `certs` folder and run Step 3 again. |
| Postman: `Error: self signed certificate` | Turn off **SSL certificate verification** (Step 6.3). |
| Web: login shows a connection error | Open <https://localhost:8443/actuator/health> in the same browser and accept the certificate (Step 5). |
| Android: TLS or connection error | Run Step 3 again so that the `.crt` is exported, rebuild the app, and check that the backend is running. |
