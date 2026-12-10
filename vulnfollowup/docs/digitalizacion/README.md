# Digitalización Aplicada a los Sectores Productivos · Informe (borrador)

**Proyecto:** VulnFollowUp · Proyecto Intermodular 2.º DAM (2026-2027) · Hito de Seguimiento
**Autor:** Aarón Hernández Moreno
**Estado:** borrador estructurado para el Hito de Seguimiento. La versión final (4-6 páginas) se completa en la fase final.

Este informe sitúa VulnFollowUp dentro de la transformación digital del **sector financiero**, en el que el Reglamento (UE) 2022/2554 (**DORA**) obliga a gestionar el riesgo tecnológico con datos y evidencias.

**Caso de estudio.** La empresa ficticia del informe es una **pequeña entidad financiera** (por ejemplo, una entidad de pago o una cooperativa de crédito) que contrata a nuestra empresa de servicios informáticos. Tiene unos pocos sistemas propios (banca online, API de pagos, base de datos de clientes) y depende de varios **proveedores TIC** externos (alojamiento cloud, base de datos gestionada, correo, pasarela de pago).

1. El sector y su grado de digitalización
2. Tecnologías habilitadoras digitales
3. Flujo de datos de la solución
4. Diagnóstico de madurez digital (antes y después)
5. Hoja de ruta de digitalización
6. Riesgos y aspectos éticos

---

## 1. El sector y su grado de digitalización

**Un sector muy digitalizado.** El sector financiero es de los más digitalizados de la economía: banca online y móvil, pagos instantáneos, APIs abiertas y servicios en la nube. En la escala vista en clase (UD1) está en el nivel de **transformación digital**: los datos y la tecnología forman parte del propio modelo de negocio, no solo de tareas aisladas.

**Pero muy dependiente de terceros.** Gran parte de esos servicios no los opera la propia entidad, sino **proveedores TIC** (cloud, centros de datos, software, telecomunicaciones). Un fallo o un ataque en un proveedor puede dejar sin servicio a muchas entidades a la vez (riesgo de concentración).

**Por qué la resiliencia operativa digital es ahora una prioridad:**
- **DORA es obligatorio desde el 17 de enero de 2025** para bancos, aseguradoras, empresas de inversión, entidades de pago y otras entidades financieras de la UE, y alcanza también a sus proveedores TIC.
- Las entidades deben **gestionar el riesgo TIC con un marco documentado**, **mantener un registro de sus proveedores TIC** (art. 28.3) y **notificar los incidentes graves** a su supervisor.
- Ya no basta con que los sistemas funcionen: hay que **poder demostrarlo con evidencias** (qué activos hay, qué vulnerabilidades tienen, quién las corrige y cuándo).

**Situación del cliente ficticio (punto de partida):** las vulnerabilidades se apuntan en hojas de cálculo y se reparten por correo; nadie tiene una visión única de qué está pendiente, ni de qué proveedor está detrás de cada sistema. Preparar una auditoría supone días de reunir datos a mano.

**El papel de VulnFollowUp:** no es una herramienta legal ni certifica el cumplimiento de DORA. Es la **plataforma que centraliza los datos** (activos, vulnerabilidades con su CVSS, remediación con evidencias y proveedores TIC) para que la entidad pueda priorizar y aportar esas evidencias.

> **Pendiente para la versión final:** ampliar con datos del sector (nivel de adopción cloud y pagos digitales en España) citando fuentes oficiales (Banco de España, CNMV, INCIBE).

---

## 2. Tecnologías habilitadoras digitales

Las tecnologías habilitadoras digitales (THD, UD2) no son un fin en sí mismas: son las herramientas que hacen posible la transformación. Estas son las que usa o puede usar VulnFollowUp:

| Tecnología | ¿En el proyecto? | Dónde se usa | Papel en la transformación |
|---|:-:|---|---|
| **API REST** | ✅ | Backend Spring Boot (`/api/...`), consumido por la web y la app Android | Un único punto de acceso a los datos para todos los canales; permite integrar otras herramientas en el futuro |
| **Cloud y contenedores** | ✅ (local) / 🔜 (despliegue) | Docker y docker-compose; despliegue previsto en la nube (modelo **PaaS/SaaS**, UD3) | Arranque reproducible en cualquier equipo; escalar sin comprar servidores |
| **Ciberseguridad** | ✅ | HTTPS (TLS), autenticación JWT, roles (ADMIN, ANALYST, VIEWER), contraseñas con BCrypt, sin secretos en el repositorio | Protege datos especialmente sensibles: un listado de vulnerabilidades sin corregir es información muy valiosa para un atacante |
| **Analítica de datos** | ✅ / 🔜 | Panel de control (por severidad y estado, vencidas), informe de pendientes, regla "proveedor en riesgo" | Convierte los datos en información para decidir (pirámide Dato → Información → Conocimiento, UD5) |
| **Automatización** | ✅ | Importación masiva de vulnerabilidades en segundo plano, con validación y *rollback* | Elimina el trabajo manual y los errores de copiar datos a mano |
| **Movilidad** | ✅ | App Android para consultar el estado desde cualquier lugar | El analista o responsable consulta sin estar en su puesto |
| **Inteligencia artificial** | 🔜 (hoja de ruta) | Propuesta: sugerir la prioridad o agrupar vulnerabilidades parecidas | Ayuda a priorizar con muchas vulnerabilidades, siempre con **supervisión humana** (UD4) |

> **Pendiente para la versión final:** justificar el beneficio económico (horas ahorradas) y ambiental (ver el informe de Sostenibilidad) de al menos tres de ellas.

---

## 3. Flujo de datos de la solución

![Flujo de datos de VulnFollowUp](diagramas/flujo-datos.png)

*(Fuente del diagrama: [`diagramas/src/flujo-datos.mmd`](diagramas/src/flujo-datos.mmd), Mermaid.)*

| Fase | Qué datos | Dónde / quién |
|---|---|---|
| **1. Generación** | Activos (sistemas de la entidad), vulnerabilidades (CVE públicos o identificadores internos), valoraciones CVSS, comentarios y evidencias de remediación, proveedores TIC y sus contratos | Los introduce el ANALYST (activos y vulnerabilidades) y el ADMIN (proveedores), o llegan en un fichero JSON desde fuentes públicas |
| **2. Entrada y validación** | Se comprueba que el vector CVSS corresponde a su versión, que la puntuación está en rango, que el usuario tiene permiso y que no hay duplicados | API REST por HTTPS; la importación masiva es "todo o nada": si un registro falla, no se guarda ninguno y se devuelve un informe de errores |
| **3. Almacenamiento** | Todo queda en una única base de datos, con historial de valoraciones y **registro de auditoría** (quién cambió qué y cuándo) | PostgreSQL |
| **4. Información** | Recuentos por severidad y estado, vulnerabilidades vencidas, informe de pendientes, informe por proveedor y aviso de "proveedor en riesgo" | Panel de control de la web y de la app Android, informes de la API |
| **5. Decisión** | Qué remediar primero, qué proveedor revisar o sustituir, qué evidencias presentar | ANALYST, ADMIN / dirección, VIEWER / auditoría |

Siguiendo la pirámide de la UD5: los **datos** son cada vulnerabilidad y su CVSS; la **información** es, por ejemplo, "tenemos 9 críticas pendientes y 2 vencidas"; el **conocimiento** es "el proveedor X concentra las críticas de la API de pagos, hay que revisar su contrato".

---

## 4. Diagnóstico de madurez digital (antes y después)

Escala del 1 al 5: **1** inexistente o en papel · **2** digitalización de la información (hojas de cálculo, correos) · **3** digitalización de procesos (herramienta específica) · **4** procesos integrados y medidos · **5** transformación digital (datos que guían la estrategia).

| Área | Antes de VulnFollowUp | Nivel | Con VulnFollowUp | Nivel |
|---|---|:-:|---|:-:|
| Inventario de activos | Lista en una hoja de cálculo, desactualizada | 2 | Inventario único con tipo, entorno, exposición y responsable | 4 |
| Gestión de vulnerabilidades | Correos y hojas de cálculo sin criterio común | 2 | Registro único con CVSS validado y severidad calculada | 4 |
| Priorización | Según quién avisa más fuerte | 1 | Por CVSS, exposición a Internet y fecha objetivo | 4 |
| Seguimiento de la remediación | No se sabe quién corrige qué | 1 | Estados, responsable, fecha objetivo y evidencias obligatorias | 4 |
| Proveedores TIC (DORA) | Contratos en carpetas, sin relación con los sistemas | 1 | Registro de proveedores vinculado a activos, con regla "en riesgo" | 3 |
| Evidencias para auditoría | Días de trabajo manual | 1 | Informe generado al momento, con historial y auditoría | 4 |
| Toma de decisiones | Intuición | 2 | Panel de control con datos actualizados | 3 |
| **Media** | | **1,4** | | **3,7** |

> **Pendiente para la versión final:** convertir la tabla en un gráfico de radar (antes/después) y justificar cada puntuación.

---

## 5. Hoja de ruta de digitalización

| Plazo | Acción | Qué aporta | Tecnología |
|---|---|---|---|
| **Corto (0-3 meses)** | **Desplegar la plataforma en la nube** y formar a los usuarios (ANALYST y ADMIN) | Acceso desde cualquier lugar sin servidor propio; adopción real de la herramienta (gestión del cambio, UD6) | Cloud (PaaS), contenedores |
| **Corto (0-3 meses)** | **Cuadros de mando y alertas**: gráficos del panel y aviso cuando una vulnerabilidad crítica supera su fecha objetivo | La dirección ve el riesgo de un vistazo; no se olvidan las vencidas | Analítica de datos |
| **Medio (3-9 meses)** | **Automatizar la importación desde fuentes públicas** (NVD / CVE) en lugar de cargar ficheros a mano | Vulnerabilidades nuevas detectadas el mismo día, sin trabajo manual | API, automatización |
| **Medio (3-9 meses)** | **Uso responsable de IA** para sugerir la prioridad o agrupar vulnerabilidades similares | Menos tiempo de clasificación; **la decisión final siempre la toma una persona** | IA predictiva con supervisión humana |
| **Medio (6-12 meses)** | **Integración con el registro de proveedores que pide DORA** (exportar en el formato del supervisor) | Cumplir el art. 28.3 con los datos que ya están en la plataforma | API, gobierno del dato |

---

## 6. Riesgos y aspectos éticos

| Riesgo | Por qué importa | Medida |
|---|---|---|
| **Protección de datos (RGPD)** | La plataforma guarda datos personales (usuarios, responsables, comentarios) y datos muy sensibles para la seguridad | Mínimos datos personales, acceso por roles, HTTPS, contraseñas con BCrypt, sin datos reales en desarrollo (solo sintéticos o CVE públicos) |
| **Seguridad de la propia herramienta** | Un listado de vulnerabilidades sin corregir es un mapa para un atacante | Control de acceso en el servidor, registro de auditoría, copias de seguridad (regla 3-2-1, UD5) |
| **Dependencia de proveedores (*lock-in*)** | Desplegar en un único proveedor cloud repite el problema que DORA quiere evitar | Contenedores estándar (Docker) y base de datos PostgreSQL, que se pueden mover a otro proveedor; plan de salida |
| **Uso de IA** | Sesgos, falta de explicación y exceso de confianza en la máquina | La IA solo **sugiere**; cada sugerencia se explica y la valida una persona; no se envían datos sensibles a servicios externos |
| **Brecha digital y cambio cultural** | Si el equipo no adopta la herramienta, se vuelve a las hojas de cálculo | Formación, interfaz sencilla y accesible (WCAG 2.1 AA), bilingüe |
| **Falsa sensación de cumplimiento** | Tener la herramienta no significa cumplir DORA | Dejar claro que VulnFollowUp aporta **datos y evidencias**, no un certificado legal |

> **Pendiente para la versión final:** relacionar cada riesgo con el artículo de DORA o del RGPD correspondiente.

---

## Fuentes

- Reglamento (UE) 2022/2554 (DORA), resumen oficial en EUR-Lex: <https://eur-lex.europa.eu/ES/legal-content/summary/digital-operational-resilience-for-the-financial-sector.html>
- CNMV, preguntas frecuentes sobre DORA: <https://www.cnmv.es/DocPortal/Ciberseguridad/FAQ_DORA.pdf>
- CNMV, guía de reporte del registro de proveedores TIC: <https://cnmv.es/DocPortal/Ciberseguridad/Comunicacion_registro_proveedores_es.pdf>
- INCIBE, "DORA ya es obligatorio": <https://www.incibe.es/empresas/blog/dora-ya-es-obligatorio-estas-preparado-para-notificar-incidentes-graves>
- Material del módulo de Digitalización Aplicada (UD1-UD6).
