# Itinerario Personal para la Empleabilidad II · VulnFollowUp como servicio (borrador)

**Proyecto:** VulnFollowUp · Proyecto Intermodular 2.º DAM (2026-2027) · Hito de Seguimiento
**Autor de estos apartados:** Aarón Hernández Moreno (Lean Canvas, entorno y competencia, DAFO y forma jurídica)
**Pendiente de Víctor de Lucas Fernández:** presupuesto (hoja de cálculo), plan de trabajo y actas de seguimiento.
**Estado:** borrador estructurado para el Hito de Seguimiento. Se completa en la fase final.

**Situación de partida (enunciado, 11.8):** la dirección de la empresa se plantea si VulnFollowUp podría ofrecerse **como servicio a otras pequeñas empresas proveedoras del sector financiero**. Este documento analiza esa oportunidad.

1. Lean Canvas
2. Análisis del entorno
3. Análisis de la competencia
4. DAFO
5. Forma jurídica
6. Pendiente para la fase final

---

## 1. Lean Canvas

![Lean Canvas de VulnFollowUp](lean-canvas.png)

| Bloque | Contenido |
|---|---|
| **1. Problema** | 1) Las pymes que dan servicios TIC a bancos y aseguradoras tienen que **demostrar a su cliente** que controlan sus vulnerabilidades y sus proveedores (DORA). 2) Hoy lo hacen con **hojas de cálculo y correos**: no saben qué está pendiente ni quién lo corrige. 3) Preparar una auditoría lleva **días de trabajo manual**. |
| **Alternativas actuales** | Hojas de cálculo, gestores de tareas genéricos (Jira, Trello) o herramientas profesionales caras y pensadas para grandes empresas. |
| **2. Segmento de clientes** | Pequeñas empresas de servicios TIC (unos 5-50 empleados) que trabajan para entidades financieras de la UE: desarrollo de software, alojamiento, soporte, consultoría. **Early adopters:** las que ya han recibido un cuestionario de seguridad o una auditoría de un cliente bancario. |
| **3. Propuesta de valor única** | **"Demuestra a tu cliente financiero que controlas tus vulnerabilidades y tus proveedores, sin hojas de cálculo y desde el primer día."** |
| **4. Solución** | Inventario de activos; vulnerabilidades con valoración **CVSS** validada; seguimiento de la remediación con **evidencias**; **registro de proveedores TIC** con la regla "en riesgo"; informes para auditoría; web y app móvil. |
| **5. Canales** | Web del producto con prueba gratuita; LinkedIn y comunidades de ciberseguridad; eventos del sector; **alianzas con consultoras** que preparan a pymes para DORA; recomendación entre clientes. |
| **6. Fuentes de ingresos** | **Suscripción mensual (SaaS)** según el número de activos y usuarios (propuesta orientativa: plan Básico y plan Profesional); servicio de puesta en marcha (importar sus datos y formar al equipo). *Los precios se fijarán con el presupuesto de Víctor.* |
| **7. Estructura de costes** | Horas de desarrollo y soporte (los socios); alojamiento cloud y base de datos; dominio y certificados; marketing; gestoría y seguros. |
| **8. Métricas clave** | Número de clientes de pago; activos gestionados; vulnerabilidades críticas resueltas en plazo; tiempo hasta la primera auditoría preparada; clientes que renuevan (tasa de abandono). |
| **9. Ventaja diferencial** | Pensada **para pymes** y **para DORA**: une vulnerabilidades y **proveedores TIC** en la misma herramienta, es sencilla de usar, está en español e inglés y tiene un precio asequible. Los socios conocen el producto porque lo han construido. |

---

## 2. Análisis del entorno

Resumen por factores (análisis PESTEL):

| Factor | Situación | Efecto para VulnFollowUp |
|---|---|---|
| **Político-legal** | **DORA** (Reglamento (UE) 2022/2554) es obligatorio desde el **17 de enero de 2025** para las entidades financieras y alcanza también a sus proveedores TIC. Además existe la Directiva NIS2 de ciberseguridad. | ✅ Oportunidad: los bancos exigen a sus proveedores pruebas de control del riesgo |
| **Económico** | Las pymes tienen presupuestos pequeños para ciberseguridad; las herramientas profesionales cuestan miles de euros al año. | ✅ Hueco para una solución asequible |
| **Social** | Faltan profesionales de ciberseguridad; las pymes no pueden contratar un equipo dedicado. | ✅ Hace falta una herramienta sencilla que no exija un experto |
| **Tecnológico** | Software como servicio (SaaS) en la nube, APIs, automatización; fuentes públicas de vulnerabilidades (CVE / NVD). | ✅ Permite ofrecer el producto sin instalaciones en el cliente |
| **Ecológico** | Interés en software eficiente (ver el informe de Sostenibilidad). | ➖ Neutro; se puede usar como argumento de venta |

> **Pendiente para la versión final:** añadir datos de mercado (número de pymes TIC que trabajan para el sector financiero en España) con fuentes oficiales.

---

## 3. Análisis de la competencia

Precios consultados en diciembre de 2026 en las webs de los fabricantes y en comparadores; son **orientativos** y pueden cambiar.

| | **DefectDojo** | **Tenable Vulnerability Management** | **Qualys VMDR** | **Faraday** | **VulnFollowUp** |
|---|---|---|---|---|---|
| **Tipo** | Plataforma de gestión de vulnerabilidades, *open source* (proyecto OWASP) + versión Pro | Plataforma comercial de gestión de vulnerabilidades con escáner propio | Plataforma comercial en la nube (escaneo, priorización y parches) | Plataforma de gestión de vulnerabilidades y pruebas de intrusión, *open source* + versiones comerciales | SaaS de gestión de vulnerabilidades y proveedores TIC |
| **Pensada para** | Equipos de seguridad y DevSecOps | Medianas y grandes empresas | Desde pymes hasta grandes empresas | Pentesters y equipos de seguridad | **Pymes proveedoras del sector financiero** |
| **Precio** | Community gratis; Pro desde 100 $/mes + 0,15 $ por hallazgo | Por activo; unos 3.700 $/año para 100 activos | Bajo presupuesto, con paquetes para pymes | Community gratis (1 usuario); versiones comerciales bajo presupuesto | Suscripción mensual asequible (por definir) |
| **Puntos fuertes** | Gratis, muy completa, integra más de 160 herramientas | Escáner muy potente, priorización con inteligencia de amenazas | Plataforma completa (escaneo, parches, protección de equipos) | Gratis, integra más de 80 herramientas de pentesting | Sencilla, DORA y proveedores TIC, español/inglés |
| **Puntos débiles para nuestro cliente** | Hay que instalarla y mantenerla; interfaz compleja para quien empieza; no es un escáner | Cara para una pyme; centrada en escanear, no en proveedores | Precio alto para pymes según opiniones de usuarios | Orientada al pentesting; la versión gratuita es de un solo usuario | Producto nuevo, sin escáner propio, sin clientes todavía |
| **Proveedores TIC / DORA** | No es su foco | No es su foco | No es su foco | No es su foco | **Sí: es su foco** |

**Conclusión:** las herramientas existentes son o **gratuitas pero técnicas** (DefectDojo, Faraday), o **potentes pero caras** (Tenable, Qualys). Ninguna está centrada en lo que una pyme proveedora necesita para responder a su cliente bancario: **vulnerabilidades + proveedores TIC + evidencias**, con un precio y una dificultad de uso adecuados. Ese es el hueco de VulnFollowUp.

**Fuentes:** webs de precios de DefectDojo (<https://defectdojo.com/get-started-with-pro>), Tenable (<https://tenable.com/buy>), Qualys (<https://www.qualys.com/smb>) y Faraday (<https://faradaysec.com/pricing>); guía de precios de Tenable 2026 de UnderDefense; opiniones de usuarios de Qualys VMDR en AWS Marketplace.

---

## 4. DAFO

| | **Positivo** | **Negativo** |
|---|---|---|
| **Interno** | **Fortalezas** · Producto ya construido y funcionando (web, Android y API) · Especializado en DORA y proveedores TIC · Sencillo y accesible (WCAG 2.1 AA), en español e inglés · Seguridad cuidada (HTTPS, roles, BCrypt) · Equipo que conoce todo el código | **Debilidades** · Equipo pequeño (2 personas) y sin experiencia comercial · Sin escáner propio: depende de que el cliente registre o importe las vulnerabilidades · Producto nuevo, sin clientes ni casos de éxito · Pocos recursos para marketing |
| **Externo** | **Oportunidades** · DORA obliga a los bancos a controlar a sus proveedores · Muchas pymes TIC necesitan demostrar su seguridad · Las herramientas existentes son caras o complejas · Alianzas con consultoras de cumplimiento · Ampliable a otros sectores (NIS2) | **Amenazas** · Los grandes fabricantes (Tenable, Qualys) pueden lanzar planes para pymes · Las herramientas gratuitas (DefectDojo, Faraday) · Cambios en la normativa · Ser un objetivo de ataques: guardamos información sensible de los clientes |

**Estrategias que salen del DAFO (borrador):**
- **Fortalezas + oportunidades (ofensiva):** vender la especialización en DORA a pymes proveedoras con un precio asequible.
- **Debilidades + oportunidades (reorientación):** importar vulnerabilidades de los escáneres que el cliente ya usa en lugar de crear un escáner propio.
- **Fortalezas + amenazas (defensiva):** diferenciarse por sencillez y por la parte de proveedores, que los grandes no tienen como foco.
- **Debilidades + amenazas (supervivencia):** empezar con pocos clientes piloto y crecer con sus opiniones.

---

## 5. Forma jurídica

Comparamos las formas vistas en clase para **dos socios** que quieren comercializar un servicio de software:

| Forma jurídica | Responsabilidad | Capital mínimo | Impuesto | Valoración para VulnFollowUp |
|---|---|---|---|---|
| Autónomo (cada socio) o Comunidad de Bienes | **Ilimitada**: responden con su patrimonio personal | Sin mínimo | IRPF (progresivo) | ❌ Mucho riesgo personal; da poca confianza a clientes financieros |
| **Sociedad Limitada (S.L.)** | **Limitada** al capital aportado | **Desde 1 €** (Ley Crea y Crece) | Impuesto de Sociedades (tipo fijo) | ✅ **Elegida** |
| Sociedad Anónima (S.A.) | Limitada | 60.000 € | Impuesto de Sociedades | ❌ Capital demasiado alto para empezar |
| Cooperativa | Limitada | Según la ley autonómica | Impuesto de Sociedades | ➖ Posible, pero más compleja de gestionar para dos socios |

**Propuesta: Sociedad Limitada (S.L.)**, porque:
1. **Responsabilidad limitada:** si algo va mal, los socios solo arriesgan lo que han aportado, no su patrimonio personal. Es importante en ciberseguridad, donde un incidente puede generar reclamaciones.
2. **Poco capital para empezar:** desde la Ley Crea y Crece se puede constituir desde 1 €.
3. **Confianza:** los clientes del sector financiero prefieren contratar con una sociedad que con personas físicas.
4. **Dos socios:** el capital y las decisiones se reparten según las participaciones (por ejemplo, 50 % cada uno).
5. **Fiscalidad:** el Impuesto de Sociedades es un tipo fijo; cuando haya beneficios, suele ser más favorable que el IRPF de un autónomo.

> **Pendiente para la versión final:** trámites de constitución (certificación del nombre, estatutos, notario, registro mercantil, alta en Hacienda y Seguridad Social) y coste aproximado.

---

## 6. Pendiente para la fase final

- **Presupuesto** (Víctor): horas por perfil sacadas del historial de commits y del tablero, coste/hora, infraestructura y licencias, y **precio orientativo** de los planes de suscripción.
- **Plan de trabajo, actas** (al menos 2) y **registro de contribuciones** (Víctor).
- **Portfolios** de los dos: LinkedIn, GitHub y CV con el proyecto.
- Completar el Lean Canvas con los precios definitivos y las métricas.
