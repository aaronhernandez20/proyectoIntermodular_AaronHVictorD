# Memoria técnica · Apartado UI/UX

**Proyecto:** VulnFollowUp · Proyecto Intermodular 2.º DAM (2026-2027) · Hito de Seguimiento
**Autor de este apartado:** Aarón Hernández Moreno

Este apartado se integra en la memoria única del equipo (PDF):

1. Proceso de diseño
2. Pantallas (wireframes de Figma)
3. Flujo de navegación
4. Correspondencia entre pantallas y API REST
5. Guía de estilos y accesibilidad
6. Estado actual y siguiente fase

---

## 1. Proceso de diseño

1. **Contrato de la API primero.** Las pantallas se diseñaron a partir del contrato de la API ([`docs/api/README.md`](../../api/README.md)): cada dato que aparece en un wireframe existe en una respuesta del backend, y cada botón corresponde a un endpoint.
2. **Wireframes de baja fidelidad en Figma.** Escala de grises, sin colores ni imágenes, para decidir la estructura (qué información hay y dónde) antes que el aspecto. Se hicieron dos tamaños:
   - **Escritorio (1440 × 900):** el cliente web para ADMIN y ANALYST, que hace la gestión completa.
   - **Móvil (390 × 844):** la app Android, para consulta y actualización limitada, y también la web en pantallas pequeñas.
3. **Guía de estilos y diseño visual.** Con la estructura decidida se definió la paleta (con modo claro y oscuro), la tipografía y los componentes, comprobando el contraste WCAG 2.1 AA de cada color ([`docs/di/style-guide.md`](../../di/style-guide.md)).
4. **Implementación.** La web (Ionic + Angular) y la app Android (Kotlin + Jetpack Compose) siguen los mismos wireframes, los mismos textos y la misma escala de severidad y estados.

**Enlaces:**
- **Figma (público, solo lectura):** [VulnFollowUp – Wireframes](https://www.figma.com/design/58M06ufFitoNzHNUolLmsS/VulnFollowUp-%E2%80%93-Wireframes)
- **Exportación estática** (por si no hay conexión): [`docs/ui`](../../ui) — 12 PNG, 12 SVG y una vista de conjunto (`resumen-wireframes.png`).

![Vista de conjunto de los 12 wireframes](../../ui/resumen-wireframes.png)

Los círculos numerados de cada wireframe señalan las zonas que se explican en la sección 2.

---

## 2. Pantallas (wireframes de Figma)

### 2.1 Escritorio (cliente web)

| Wireframe | Pantalla | Qué contiene | Rol |
|---|---|---|---|
| **D1** | Iniciar sesión | Panel de presentación (solo en escritorio) y formulario de usuario y contraseña. Botones de idioma (ES/EN) y de modo oscuro. | Todos |
| **D2** | Panel de control | 4 tarjetas KPI (total, pendientes, críticas y vencidas), gráfico de barras por severidad, gráfico circular por estado y tabla de las más críticas pendientes. Botón para exportar a CSV. | Todos |
| **D3** | Vulnerabilidades | Filtros combinados (severidad, estado, activo, rango CVSS y buscador), tabla ordenable por CVSS con severidad y estado como etiquetas, y paginación. | Todos (escritura: ADMIN, ANALYST) |
| **D4** | Nueva vulnerabilidad | Formulario en ventana modal: código, título, descripción, fecha, activos afectados, **valoración CVSS** (versión 3.1 o 4.0, vector y puntuación) con la severidad calculada, y referencias. | ADMIN, ANALYST |
| **D5** | Activos | 4 tarjetas KPI (total, expuestos a Internet, en producción y con proveedor TIC), filtro de estado, tipo, entorno y responsable, y tabla con exposición, proveedor y acciones de editar y desactivar. | Todos (escritura: ADMIN, ANALYST) |
| **D6** | Proveedores TIC (DORA) | Lista de proveedores con su criticidad y el aviso "en riesgo", y a la derecha el detalle (contrato, revisión, contacto y activos) con sus vulnerabilidades pendientes. | Todos (escritura: solo ADMIN) |
| **D7** | Importar JSON | Zona para arrastrar el fichero, barra de progreso de la importación en segundo plano e informe de errores por línea (si hay errores, no se importa nada). | ADMIN, ANALYST |

![D1 · Iniciar sesión](../../ui/png/D1-login.png)
![D2 · Panel de control](../../ui/png/D2-panel-de-control.png)
![D3 · Vulnerabilidades](../../ui/png/D3-vulnerabilidades.png)
![D4 · Nueva vulnerabilidad](../../ui/png/D4-nueva-vulnerabilidad.png)
![D5 · Activos](../../ui/png/D5-activos.png)
![D6 · Proveedores TIC](../../ui/png/D6-proveedores.png)
![D7 · Importar JSON](../../ui/png/D7-importar.png)

### 2.2 Móvil (app Android y web en pantalla pequeña)

| Wireframe | Pantalla | Qué contiene |
|---|---|---|
| **M1** | Iniciar sesión | Formulario en una sola columna, con los botones de idioma y modo oscuro arriba. |
| **M2** | Menú lateral | Se abre con el botón ☰. Secciones, contador de vulnerabilidades pendientes y tarjeta del usuario con su rol. |
| **M3** | Activos | Tarjetas resumen, filtros y **tarjetas** en lugar de tabla (una por activo, con tipo, responsable, exposición y estado). |
| **M4** | Vulnerabilidades | Buscador, filtros en forma de "chips" y una tarjeta por vulnerabilidad con la puntuación CVSS destacada. |
| **M5** | Panel de control | KPIs en cuadrícula de 2 × 2, barras horizontales por severidad y gráfico circular por estado. |

En móvil, las tablas se convierten en tarjetas porque una tabla de 6-7 columnas no cabe en 390 px sin desplazamiento horizontal. La app Android no incluye Proveedores TIC ni la importación, que se gestionan desde la web.

![M1 · Iniciar sesión](../../ui/png/M1-login.png) ![M2 · Menú lateral](../../ui/png/M2-menu.png) ![M3 · Activos](../../ui/png/M3-activos.png) ![M4 · Vulnerabilidades](../../ui/png/M4-vulnerabilidades.png) ![M5 · Panel de control](../../ui/png/M5-panel-de-control.png)

---

## 3. Flujo de navegación

![Flujo de navegación entre pantallas](diagramas/flujo-navegacion.png)

*(Fuente del diagrama: [`diagramas/src/flujo-navegacion.mmd`](diagramas/src/flujo-navegacion.mmd), Mermaid.)*

1. **Entrada.** Si no hay sesión, o el token JWT ha caducado, se muestra el login (D1/M1). Con credenciales incorrectas la API devuelve **401** y se muestra el error debajo del formulario sin salir de la pantalla.
2. **Menú lateral y cabecera común.** Tras el login, todas las secciones comparten el mismo menú (con el contador de vulnerabilidades pendientes) y la misma cabecera (ruta, título, idioma y modo oscuro). En móvil el menú se abre con el botón ☰ (M2).
3. **Secciones.** Panel de control, Vulnerabilidades, Activos, Proveedores TIC e Importar JSON. La sección por defecto es el Panel de control.
4. **Según el rol:**
   - **VIEWER** solo consulta: no ve los botones de crear, editar o desactivar, y la sección Importar JSON está protegida con un *guard* (si entra por la URL, ve "Acceso denegado").
   - **ANALYST** puede crear y editar activos y vulnerabilidades, cambiar estados e importar.
   - **ADMIN** puede además dar de alta y editar proveedores TIC.
   - Ocultar botones es solo para usabilidad: **el backend vuelve a comprobar el rol en cada petición** y devuelve **403** si no tiene permiso.
5. **Formularios.** Las altas y ediciones se abren en una ventana modal (D4, formulario de activo) para no perder la lista y los filtros. Al guardar se recarga la lista y se muestra un aviso.
6. **Salida.** "Cerrar sesión" borra el token y vuelve al login. Si la API responde 401 en cualquier pantalla (token caducado), también se vuelve al login.

---

## 4. Correspondencia entre pantallas y API REST

Todas las peticiones van por **HTTPS** a `https://localhost:8443/api` con la cabecera `Authorization: Bearer <JWT>`, que añade automáticamente un interceptor (web) o un `AuthInterceptor` de OkHttp (Android).

| Pantalla | Acción del usuario | Endpoint | Roles | Web | Android |
|---|---|---|---|:-:|:-:|
| D1 / M1 Login | Entrar | `POST /api/auth/login` | Todos | ✅ | ✅ |
| Menú (D* / M2) | Contador de pendientes | `GET /api/dashboard/summary` (`pending`) | Todos | ✅ | 🔜 |
| D2 / M5 Panel | KPIs y gráficos | `GET /api/dashboard/summary` | Todos | 🔜 | ✅ |
| D2 Panel | Exportar pendientes | `GET /api/reports/pending` | Todos | 🔜 | — |
| D3 / M4 Vulnerabilidades | Listar, filtrar, ordenar y paginar | `GET /api/vulnerabilities?severity=&status=&assetId=&minScore=&maxScore=&q=&page=&sort=` | Todos | 🔜 | ✅ |
| D3 Detalle | Ver detalle, comentarios y valoraciones | `GET /api/vulnerabilities/{id}` · `GET /api/vulnerabilities/{id}/assessments` | Todos | 🔜 | — |
| D4 Nueva vulnerabilidad | Crear con valoración CVSS | `POST /api/vulnerabilities` | ADMIN, ANALYST | 🔜 | — |
| D3 Remediación | Cambiar estado, responsable y evidencia | `PATCH /api/vulnerabilities/{id}/status` · `GET /api/users/assignable` | ADMIN, ANALYST | 🔜 | — |
| D3 Revalorar | Nueva valoración CVSS | `POST /api/vulnerabilities/{id}/assessment` | ADMIN, ANALYST | 🔜 | — |
| D5 / M3 Activos | Listar y filtrar | `GET /api/assets?type=&environment=&status=&owner=` | Todos | ✅ | ✅ |
| D5 Activos | Crear / editar | `POST /api/assets` · `PUT /api/assets/{id}` | ADMIN, ANALYST | ✅ | — |
| D5 Activos | Desactivar (con confirmación) | `PATCH /api/assets/{id}/deactivate` | ADMIN, ANALYST | ✅ | — |
| D6 Proveedores TIC | Listar y ver el informe | `GET /api/providers` · `GET /api/providers/{id}/report` | Todos | 🔜 | — |
| D6 Proveedores TIC | Alta / edición | `POST /api/providers` · `PUT /api/providers/{id}` | Solo ADMIN | 🔜 | — |
| D7 Importar JSON | Subir fichero y seguir el progreso | `POST /api/imports/vulnerabilities` → `202` · `GET /api/imports/{jobId}` | ADMIN, ANALYST | 🔜 | — |

✅ hecho y probado contra el backend real · 🔜 diseñado en el wireframe, se implementa en la fase final · — no previsto en ese cliente

**Errores de la API en la interfaz.** Todos los errores llegan con el mismo formato JSON (`timestamp`, `status`, `error`, `message`, `fields`). La web los traduce a mensajes comprensibles (en español o inglés): un interceptor muestra los generales como aviso emergente (*toast*) y los formularios muestran en contexto los de validación (400) y conflicto (409):

| Código | Qué ve el usuario |
|---|---|
| 400 | El mensaje junto al campo del formulario que falla (`fields`) |
| 401 | "Tu sesión ha caducado. Vuelve a iniciar sesión." y vuelve al login (en el propio login: "usuario o contraseña incorrectos" bajo el formulario) |
| 403 | "No tienes permiso para realizar esta acción." |
| 404 | "El recurso solicitado no existe." |
| 409 | Mensaje en el propio formulario: nombre duplicado, o "Otro usuario ha modificado este registro. Recarga los datos antes de guardar." (bloqueo optimista) |
| 5xx | "Error del servidor. Inténtalo de nuevo más tarde." |
| Sin conexión | "No se puede conectar con el servidor. Comprueba que el backend está arrancado." |

---

## 5. Guía de estilos y accesibilidad

El detalle completo (paleta con contrastes calculados, tipografía, espaciado y componentes) está en la guía de estilos: [`docs/di/style-guide.md`](../../di/style-guide.md). Resumen:

- **Paleta con modo claro y oscuro.** Azul primario (`#2563eb` en claro y `#60a5fa` en oscuro), menú lateral azul marino y superficies blancas o azul muy oscuro. El modo oscuro lo activa el usuario con el botón de la luna (se guarda su elección) y la primera vez sigue la preferencia del sistema operativo.
- **Severidad y estado como etiquetas.** Siempre con color **y** texto (crítica, alta, media, baja; abierta, pendiente, resuelta, cerrada), nunca solo con color.
- **Estructura de estilos Sass 7-1** en la web, vista en clase: variables, mixins, temas y componentes separados.
- **Accesibilidad WCAG 2.1 AA:**
  - contraste mínimo de 4,5:1 en todos los textos, comprobado en los dos modos;
  - anillo de foco de dos colores visible con el teclado y enlace "Saltar al contenido";
  - etiquetas visibles en todos los campos y errores anunciados con `role="alert"`;
  - tablas con `<caption>` y cabeceras `<th scope>`;
  - botones de solo icono con `aria-label`;
  - idioma de la página (`<html lang>`) actualizado al cambiar entre ES y EN.

---

## 6. Estado actual y siguiente fase

**Hecho en el Hito de Seguimiento:**

| Cliente | Pantallas funcionando contra el backend real | Evidencias |
|---|---|---|
| Web (Ionic + Angular) | Login, menú lateral por rol con contador de pendientes, cabecera común (idioma ES/EN y modo oscuro) y **Activos completo** (KPIs, filtros, alta, edición y desactivación). El resto de secciones muestran una página "en construcción". | [`docs/evidencias/aaron`](../../evidencias/aaron/README.md) (03: web conectada al backend) |
| App Android (Kotlin + Compose) | Login, menú lateral con usuario y rol, panel de control, vulnerabilidades y activos (consulta con filtros), siguiendo M1-M5. | [`docs/evidencias/victor`](../../evidencias/victor/README.md) (29-33) |

**Siguiente fase (después de Navidad), en la web:**
1. Panel de control con gráficos (Chart.js) y exportación a CSV (D2).
2. Vulnerabilidades: listado con filtros, alta con validación CVSS en el cliente, detalle y remediación (D3, D4).
3. Proveedores TIC con su informe (D6) e importación JSON con progreso (D7).
4. Alternativas de texto para los gráficos y auditoría de accesibilidad con Lighthouse / axe.
5. Informe de usabilidad con pruebas con usuarios.
