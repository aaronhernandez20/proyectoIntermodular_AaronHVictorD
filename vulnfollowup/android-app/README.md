# VulnFollowUp · App Android

Cliente Android de VulnFollowUp: **Kotlin + Jetpack Compose (Material 3)** con arquitectura **MVVM**.
Consume la **misma API REST por HTTPS** que la web (`desktop-client`), con los mismos usuarios, datos y reglas de roles.
Las pantallas siguen los wireframes móviles M1-M5 de Figma (`docs/ui`).

| Pantalla | Wireframe | Endpoint |
|---|---|---|
| Iniciar sesión | M1 | `POST /api/auth/login` (JWT) |
| Menú lateral con usuario y rol | M2 | datos de la sesión |
| Panel de control | M5 | `GET /api/dashboard/summary` |
| Vulnerabilidades (buscador + filtros de severidad y estado) | M4 | `GET /api/vulnerabilities` |
| Activos (totales + filtros de estado, tipo y entorno) | M3 | `GET /api/assets` |

Proveedores TIC e importación JSON se gestionan desde la web.

## Estructura
```
app/src/main/java/com/vulnfollowup/android/
├── MainActivity.kt              sin sesión → login; con sesión → menú y secciones
├── data/                        capa de datos
│   ├── Models.kt                DTOs de la API (kotlinx.serialization)
│   ├── VulnFollowUpApi.kt       endpoints (Retrofit)
│   ├── ApiClient.kt             OkHttp + AuthInterceptor (Bearer JWT; 401 → cerrar sesión)
│   ├── SessionManager.kt        sesión en memoria (el token no se guarda en disco)
│   └── Repository.kt            llamadas + traducción de errores HTTP/TLS/red a mensajes
└── ui/                          capa de presentación (Compose + ViewModel)
    ├── login/  dashboard/  vulnerabilities/  assets/   pantalla + ViewModel de cada sección
    ├── shell/AppShell.kt        menú lateral (ModalNavigationDrawer) + barra superior
    ├── components/              tarjetas KPI, etiquetas, estados de carga / error / vacío
    ├── Labels.kt                textos y colores de severidad, estado, tipo, entorno y rol
    └── theme/                   colores de la guía de estilos de la web, modo claro y oscuro
```
Textos en `res/values/strings.xml` (español) y `res/values-en/strings.xml` (inglés): la app usa el idioma del móvil.

## HTTPS con el certificado local
El backend usa un certificado **autofirmado** (`backend/scripts/generate-cert.*`). La app **no desactiva la verificación TLS**:
- `src/debug/res/xml/network_security_config.xml`: en debug, solo para `10.0.2.2` y `localhost`, confía además en **ese certificado concreto** (`src/debug/res/raw/vulnfollowup_local.crt`).
- `src/main/res/xml/network_security_config.xml`: en release, solo autoridades del sistema y nada de HTTP.
- El `.crt` lo exporta el mismo script que crea el certificado del backend. Es la parte pública (sin clave privada), pero cada equipo tiene el suyo, así que está en `.gitignore`.

## Cómo ejecutarla
1. Backend arrancado (`docker compose up -d --build` en `vulnfollowup`).
2. Exportar el certificado para Android (también lo hace al crear el certificado; si ya existe, solo exporta):
   ```powershell
   powershell -ExecutionPolicy Bypass -File backend\scripts\generate-cert.ps1
   ```
3. Abrir la carpeta `android-app` en **Android Studio**, esperar al *Gradle sync* y pulsar ▶ **Run** con un emulador (probado con Pixel 9, API 35).
4. Entrar con `analyst` / `analyst123` (o `admin` / `admin123`, `viewer` / `viewer123`).

En un móvil físico, cambiar `API_BASE_URL` en `app/build.gradle.kts` por la IP del PC y regenerar el certificado con esa IP en el SAN.

## Versiones
Android Studio (AGP 9.5.3, Gradle 9.6.0), Kotlin 2.2.10, Compose BOM 2026.02.01, compileSdk/targetSdk 37, minSdk 26,
Retrofit 3.0.0, OkHttp 4.12.0, kotlinx.serialization 1.9.0, Lifecycle 2.11.0.

Autor: Víctor de Lucas Fernández.
