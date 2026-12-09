# VulnFollowUp – Style guide (web client)

Author: Aarón Hernández Moreno · Module: Desarrollo de Interfaces · Version 0.2 (Hito de Seguimiento)

Visual base of the web client (Ionic 9 + Angular 22 Standalone). All colours are CSS variables, so changing a colour
means changing it in one place only. The styles are organised with the **Sass 7-1 pattern** (section 7).

**Changes from version 0.1:** new palette with light and dark mode, status pills instead of solid colours,
new layout (side menu, common header, KPI cards, data tables), spacing scale and Sass 7-1 structure.

## 1. Design principles

1. **Clarity before decoration.** It is a daily work tool for ADMIN and ANALYST: dense information, few distractions.
2. **Colour never alone.** Severity and status always show a colour **and** a text label (WCAG 1.4.1).
3. **Same words everywhere.** The severity scale and the status names are the same in the web, the Android app and the API.
4. **Bilingual from day one.** All texts live in `src/assets/i18n/es.json` and `src/assets/i18n/en.json`.
5. **Light and dark mode.** Every colour has a light and a dark value, and both pass WCAG 2.1 AA.

## 2. Colour palette

Defined in `desktop-client/src/scss/6-themes/_theme-light.scss` (`:root`) and `_theme-dark.scss` (`.ion-palette-dark`).
Contrast ratios calculated with the WCAG 2.1 formula (minimum 4.5:1 for normal text, 3:1 for UI components).

### Base colours

| Token | Light | Dark | Use | Contrast light / dark | AA |
|---|---|---|---|---|---|
| `--ion-color-primary` | `#2563eb` | `#60a5fa` | Main buttons, links, active tab | 5.17:1 (white text) / 7.36:1 (`#0b1220` text) | ✅ |
| `--ion-color-danger` | `#b91c1c` | `#f87171` | Errors, deactivate | 6.47:1 (white text) | ✅ |
| `--ion-color-success` | `#15803d` | – | Confirmations | 5.02:1 (white text) | ✅ |
| `--ion-text-color` on `--ion-background-color` | `#0f172a` / `#f1f5f9` | `#e2e8f0` / `#0b1220` | Body text | 16.30:1 / 15.19:1 | ✅ |
| `--ion-text-color` on `--vfu-surface` | `#0f172a` / `#ffffff` | `#e2e8f0` / `#111a2e` | Text inside cards | 17.85:1 / 14.07:1 | ✅ |
| `--vfu-muted` | `#5b6b82` | `#94a3b8` | Secondary text, hints, table headers | 5.43:1 on white, 4.95:1 on `#f1f5f9` / 6.76:1 | ✅ |
| `--vfu-surface` | `#ffffff` | `#111a2e` | Cards, header, tables | – | – |
| `--vfu-surface-2` | `#f1f5f9` | `#0b1220` | Search bar, segment background | – | – |
| `--vfu-line` | `#e2e8f0` | `#1f2a44` | Borders and table rows | – | – |

### Side menu (same in both modes)

| Token | Value | Use | Contrast |
|---|---|---|---|
| `--vfu-nav-from` → `--vfu-nav-to` | `#0b1f3a` → `#132f55` | Vertical gradient of the menu (darker in dark mode) | – |
| `--vfu-nav-text` | `#cbd5e1` | Menu items | 11.13:1 ✅ |
| `--vfu-nav-active` + `--vfu-nav-accent` | translucent blue + `#3b82f6` bar | Active item (background + 4 px bar + `aria-current="page"`) | white text 12.77:1 ✅ |
| Counter badge | `#dc2626` with white text | Pending vulnerabilities on "Vulnerabilidades" | – |

### Status pills (severity, status, exposure)

Soft background + dark text of the same hue, always with a dot **and** the text (WCAG 1.4.1). Generated with an
`@each` loop from the `pill-variant` mixin.

| Variant | Light (text / bg) | Dark (text / bg) | Contrast light / dark | Used for |
|---|---|---|---|---|
| `info` | `#1e40af` / `#dbeafe` | `#93c5fd` / `#0c1f4a` | 7.15:1 / 8.89:1 ✅ | Information, totals |
| `ok` | `#166534` / `#dcfce7` | `#86efac` / `#052e1a` | 6.49:1 / 10.59:1 ✅ | Active, Resolved, Low |
| `warn` | `#92400e` / `#fef3c7` | `#fcd34d` / `#3a2a06` | 6.37:1 / 9.62:1 ✅ | Medium, Pending |
| `high` | `#9a3412` / `#ffedd5` | `#fdba74` / `#3a1a06` | 6.38:1 / 9.36:1 ✅ | High, Internet exposure |
| `crit` | `#991b1b` / `#fee2e2` | `#fca5a5` / `#3b0d0d` | 6.80:1 / 8.86:1 ✅ | Critical, Open, form errors |
| `neutral` | `#475569` / `#f1f5f9` | `#cbd5e1` / `#1e293b` | 6.92:1 / 9.85:1 ✅ | Inactive, Closed, None, Internal |

### Severity scale (CVSS Base)

| Severity | Score | Pill | Chart colour (`--vfu-chart-*`) |
|---|---|---|---|
| None / Ninguna | 0.0 | `neutral` | `#64748b` |
| Low / Baja | 0.1 – 3.9 | `ok` | `#16a34a` |
| Medium / Media | 4.0 – 6.9 | `warn` | `#ca8a04` |
| High / Alta | 7.0 – 8.9 | `high` | `#ea580c` |
| Critical / Crítica | 9.0 – 10.0 | `crit` | `#dc2626` |

### Remediation status

| Status | Pill |
|---|---|
| OPEN / Abierta | `crit` |
| PENDING_REMEDIATION / Pendiente | `warn` |
| RESOLVED / Resuelta | `ok` |
| CLOSED / Cerrada | `neutral` |

### Keyboard focus

Two-tone ring: 3 px amber `--vfu-focus` (`#f59e0b`) + 6 px halo `--vfu-focus-halo` (`#0b1f3a` in light mode,
`#e2e8f0` in dark mode). Amber alone on white only reaches 2.15:1 (below the 3:1 of WCAG 1.4.11), so the halo
(16.52:1 / 15.19:1) guarantees visibility in both modes.

## 3. Dark mode

- `ThemeService` (`core/services/theme.service.ts`) adds or removes the class `ion-palette-dark` on `<html>`,
  the same class used by Ionic's dark palette (`@ionic/angular/css/palettes/dark.class.css`).
- The first time it follows the system preference (`prefers-color-scheme`); after that the user's choice is
  saved in `localStorage` (`vfu.dark`).
- The toggle (moon / sun icon) is in the login screen and in the header of every page; it has
  `aria-label` "Modo oscuro" and `aria-pressed` with the current state.
- The dark values repeat the selector with `.md` / `.ios` so they win over Ionic's default dark colours.

## 4. Typography

| Element | Font | Size | Weight |
|---|---|---|---|
| Family | Segoe UI → Roboto → system-ui → Arial (system fonts, no download) | – | – |
| Page title (header h1) | | 20 px (1.25 rem) | 700 |
| Login title | | 26 px | 400 |
| Login claim (desktop) | | 40 px | 400 |
| KPI value | | 26 px | 700 |
| Body / table cell | | 16 px / 14 px | 400 |
| Labels, hints, table headers | | 11 – 13 px | 600 – 700 |

Sizes are written in `px` in Sass and converted to `rem` with the `to-rem()` function, so text grows with the
browser zoom (WCAG 1.4.4, up to 200 %).

## 5. Spacing and layout

| Token (Sass) | Value | Use |
|---|---|---|
| `$space-1` … `$space-7` | 4, 8, 12, 16, 20, 24, 28 px | Paddings and gaps |
| `$radius-sm` / `$radius-md` / `$radius-lg` / `$radius-pill` | 8 / 10 / 16 / 999 px | Buttons / fields / cards / pills |
| `$sidebar-width` | 248 px | Side menu |
| `$header-height` | 68 px | Page header |
| `$breakpoint-md` | 768 px | From tablet: fixed menu, breadcrumb and button labels visible |
| `$breakpoint-lg` | 1200 px | Desktop: login hero visible, 4 KPI cards per row |

Mobile first: KPI cards go 1 → 2 → 4 columns with the `respond-to('tablet' | 'desktop')` mixin.

## 6. Components

| Component | Ionic base / class | Rules |
|---|---|---|
| Side menu | `ion-split-pane` + `ion-menu.app-menu` | Fixed from 768 px, overlay on mobile; items filtered by role; `aria-current="page"`; pending counter on Vulnerabilities; user card with initials, role and logout |
| Page header | `app-page-header` (`ion-header.page-header`) | Breadcrumb + title, language (ES/EN) and dark-mode buttons, slot for the page action (e.g. "Nuevo activo") |
| Primary button | `ion-button` (solid, primary) | One per screen; icon + text (icon only on mobile with `aria-label`) |
| Icon button | `ion-button.icon-btn` / `fill="outline"` | Language, theme, edit, deactivate; always `aria-label` |
| KPI card | `.kpi` + `.kpi--{info,ok,warn,high,crit}` | Icon box, label, value and hint |
| Card | `.vfu-card` / `%elevation-card` | Groups related content |
| Data table | `.data-card` > `.table-scroll` > `table.data-table` | `<caption>` (sr-only), `<th scope="col">`, row header `<th scope="row">`, horizontal scroll on small screens |
| Filter bar | `.filter-bar` | `ion-segment` for status, `ion-select` for type / environment, `ion-searchbar`; `role="search"` |
| Status pill | `.pill` + `.pill--{variant}` | Dot + text, never colour alone |
| Loading / error / empty | `ion-skeleton-text` / `.state` | Loading with `role="status"`, error with `role="alert"` and retry button |
| Text field | `ion-input fill="outline" labelPlacement="floating"` | Always a visible label; error below the field linked with `aria-describedby` |
| Notifications | `ion-toast` (top, 4 s, OK button) | Network, 401, 403, 404, 409 and 5xx errors |

## 7. Sass structure (7-1 pattern)

```
desktop-client/src/scss/
├── 1-abstracts/   _variables, _functions (to-rem), _mixins (respond-to, flex-center, pill-variant, icon-box), _placeholders (%elevation-card)
├── 2-base/        _base, _accessibility (sr-only, skip link, focus ring)
├── 3-components/  _cards, _pills, _table, _toolbar
├── 4-layout/      _shell (menu, header, content)
├── 5-pages/       _login
├── 6-themes/      _theme-light, _theme-dark
└── main.scss      manifest: only @use lines
```

`main.scss` is added in `angular.json` after `global.scss` (Ionic styles). Component `.scss` files only keep what is
specific to that component.

## 8. Accessibility checklist applied (WCAG 2.1 AA)

- [x] Contrast ≥ 4.5:1 for every text colour pair in light and dark mode (1.4.3) and ≥ 3:1 for the focus ring (1.4.11).
- [x] Information never given by colour alone: pills with dot + text (1.4.1).
- [x] "Skip to main content" link, visible with the first Tab (2.4.1).
- [x] Visible keyboard focus on every interactive element (2.4.7).
- [x] `<html lang>` updated when the language changes (3.1.1).
- [x] Labels on every field, `autocomplete` on login fields (1.3.5, 3.3.2).
- [x] Errors described in text, next to the field (3.3.1) and announced (`role="alert"`).
- [x] Icon-only buttons with `aria-label`; decorative icons with `aria-hidden="true"`.
- [x] Navigation landmark (`<nav aria-label>`), `<main>` on the login page, `role="search"` on the filters.
- [x] Data tables with `<caption>`, `<th scope="col">` and `<th scope="row">` (1.3.1).
- [x] Theme toggle with `aria-pressed` (4.1.2).
- [ ] Pending (final phase): text alternatives for the Chart.js charts, Lighthouse / axe audit report.
