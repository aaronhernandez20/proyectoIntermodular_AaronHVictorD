# VulnFollowUp – Web client (desktop-client)

SPA for the ADMIN and ANALYST profiles. Created with the same template as `ionic start blank --type=angular-standalone`:
**Ionic 9 + Angular 22 (Standalone components, Signals, Reactive Forms)**, Vitest for unit tests, ESLint and Capacitor.
It consumes **only** the VulnFollowUp REST API (contract: `docs/api/README.md`); it never accesses the database.

Author: Aarón Hernández Moreno.

## Status (Hito de Seguimiento)

| Screen | Status |
|---|---|
| Login (JWT against `/api/auth/login`), side menu by role, ES/EN, light/dark mode | ✅ Working |
| Assets (CU2): KPI cards, filters, list, create, edit and deactivate | ✅ Working |
| Dashboard, Vulnerabilities, ICT providers, JSON import | 🚧 Placeholder page (designed in the wireframes, `docs/ui`) |

## Requirements

- Node.js 22 or newer (`node -v`) and npm
- Ionic CLI: `npm install -g @ionic/cli`
- The backend running over **HTTPS on `https://localhost:8443`** (see the root README: `docker compose up --build`)
- The backend's self-signed certificate **accepted once in the browser**: open
  <https://localhost:8443/actuator/health>, accept the warning and check that it shows `{"status":"UP"}`.
  Without this step the browser blocks the API calls and the login shows a connection error.

The backend allows the origin `http://localhost:8100` through `CORS_ORIGINS` (see `.env.example`).

## Install and run

```bash
cd desktop-client
npm install
ionic serve          # http://localhost:8100
```

The API URL is configured in `src/environments/environment.ts` (`apiUrl: 'https://localhost:8443/api'`).
Test users: `admin / admin123`, `analyst / analyst123`, `viewer / viewer123` (synthetic, development only).
The production build (`environment.prod.ts`) uses `/api`, to be served behind a reverse proxy (Nginx, final phase).

## Tests, lint and build

```bash
npm test             # unit tests with Vitest (37 tests)
npm run lint         # ESLint (angular-eslint)
ionic build          # production build in www/
```

## Structure

```
src/
├── app/
│   ├── app.component.*      root component (ion-app + ion-router-outlet)
│   ├── app.routes.ts        lazy-loaded routes with guards
│   ├── core/
│   │   ├── guards/          auth.guard.ts (authGuard, guestGuard), role.guard.ts
│   │   ├── interceptors/    auth.interceptor.ts (JWT), error.interceptor.ts (401/403/404/409/5xx)
│   │   ├── services/        auth, asset, dashboard, notification (toasts), language (ES/EN), theme (light/dark)
│   │   └── utils/           cvss.util.ts (version ↔ vector ↔ score ↔ severity)
│   ├── models/              *.model.ts interfaces and enums: same fields as the backend DTOs
│   ├── components/          shell (side menu by role), page-header (common header), asset-form, page-placeholder
│   └── pages/               login, dashboard, vulnerabilities, assets, providers, import, forbidden
├── assets/i18n/             es.json / en.json
├── environments/            environment.ts / environment.prod.ts
├── scss/                    styles with the Sass 7-1 pattern (see below)
├── global.scss              Ionic CSS (+ dark palette class)
└── main.ts                  bootstrap: IonicRouteStrategy, router, HttpClient, translations, language and theme
```

### Styles (Sass 7-1 pattern)

```
src/scss/
├── 1-abstracts/   variables, functions (to-rem), mixins (respond-to, flex-center, pill-variant), placeholders
├── 2-base/        base styles and accessibility (sr-only, skip link, focus ring)
├── 3-components/  cards (KPI), pills, table, toolbar (filters)
├── 4-layout/      shell: side menu, header, content
├── 5-pages/       login
├── 6-themes/      theme-light (:root) and theme-dark (.ion-palette-dark)
└── main.scss      manifest: only @use lines (loaded from angular.json)
```

Colours, contrast ratios and components are documented in the style guide: [`docs/di/style-guide.md`](../docs/di/style-guide.md).

## Design decisions

| Decision | Reason | Alternative discarded |
|---|---|---|
| Ionic + Angular Standalone (`ionic start` template) | Framework and project structure used in class; Ionic components include accessibility (ARIA, focus) | Angular Material: good option but new for the team |
| Signals for the session | Simple reactive state without extra libraries | NgRx: too complex for this size |
| JWT in `sessionStorage` | The session ends when the browser closes | `localStorage`: persists after closing |
| Functional interceptors | One place for the token and for user-friendly errors | Handling errors in every component |
| Lazy-loaded pages | Smaller initial download (sustainability) | One big bundle |
| ngx-translate (ES/EN) | Change language at runtime with JSON files | Angular i18n: one build per language |
| Roles checked in guards **and** in the backend | The UI hides what you cannot do; the API is the real security | Trusting the client |
| Sass 7-1 pattern | Global styles organised by responsibility (seen in class); component files stay small | All styles in `global.scss` |
| Light and dark mode with `ThemeService` | Class `ion-palette-dark` (same as Ionic's dark palette); choice saved in `localStorage`; every colour pair contrast-checked | Ionic's automatic dark palette (colours not checked) |
