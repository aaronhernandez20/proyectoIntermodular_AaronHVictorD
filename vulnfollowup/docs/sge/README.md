# Sistemas de Gestión Empresarial · Proceso de gestión de proveedores TIC (BPMN)

**Proyecto:** VulnFollowUp · Proyecto Intermodular 2.º DAM (2026-2027) · Hito de Seguimiento
**Autor del análisis y del diagrama:** Aarón Hernández Moreno
**Implementación en el backend** (entidad, endpoints, regla e informe): Víctor de Lucas Fernández — ver [`docs/api/README.md`](../api/README.md) (sección 6) y el caso de uso CU7 en [`docs/casos-de-uso`](../casos-de-uso/README.md).

DORA pide a las entidades financieras que **conozcan y controlen a sus proveedores TIC**. Este documento analiza ese proceso de negocio (alta, evaluación de criticidad, contrato y revisión periódica), lo representa en **BPMN 2.0** y explica qué parte de él automatiza VulnFollowUp.

---

## 1. Diagrama del proceso (BPMN 2.0)

![Proceso de gestión de proveedores TIC](proceso-proveedores.png)

**Ficheros:**
- [`proceso-proveedores.bpmn`](proceso-proveedores.bpmn): fichero BPMN 2.0 estándar, editable. Se abre arrastrándolo a <https://demo.bpmn.io> o con Camunda Modeler.
- [`proceso-proveedores.png`](proceso-proveedores.png) y [`proceso-proveedores.svg`](proceso-proveedores.svg): exportación del diagrama.

**Notación utilizada:**

| Elemento | Significado en el diagrama |
|---|---|
| Piscina (*pool*) con 3 carriles | La entidad financiera: el responsable de proveedores (ADMIN), el analista de seguridad (ANALYST) y el propio sistema VulnFollowUp |
| Piscina contraída | El proveedor TIC externo: solo se ve lo que intercambia con la entidad (flujos de mensaje, línea discontinua) |
| Tarea de usuario (icono de persona) | Una persona hace la tarea usando VulnFollowUp |
| Tarea de regla de negocio (icono de tabla) | El sistema aplica una regla automáticamente |
| Tarea de servicio (icono de engranaje) | El sistema genera algo sin intervención humana |
| Tarea de envío (sobre negro) | Se envía un mensaje al proveedor |
| Compuerta exclusiva (X) | Decisión: solo se sigue un camino |
| Compuerta paralela (+) | A partir de ahí, dos caminos se ejecutan a la vez |
| Evento temporizador (reloj) | El proceso espera a una fecha (la de revisión del contrato) |
| Evento de fin de terminación (círculo grueso relleno) | Termina todo el proceso, incluidos los caminos que siguen abiertos |

---

## 2. Descripción del proceso

### Fase 1 · Alta del proveedor
1. **Inicio:** la entidad necesita un servicio TIC externo (por ejemplo, alojamiento cloud para la API de pagos).
2. El responsable de proveedores **recoge los datos y la documentación** del proveedor, que este envía (mensaje *Documentación*).
3. **Registra el proveedor en VulnFollowUp** con su nombre y el servicio que presta (`POST /api/providers`, solo ADMIN).

### Fase 2 · Evaluación de criticidad
4. **Decisión: ¿el proveedor soporta una función crítica o importante?** Por ejemplo, los pagos o el acceso de los clientes.
   - **Sí:** criticidad **HIGH** o **CRITICAL**.
   - **No:** criticidad **LOW** o **MEDIUM**.
5. **Vincula los activos que presta** (API de pagos, portal web, VPN…). Así cada vulnerabilidad de esos activos queda asociada al proveedor.

### Fase 3 · Contrato
6. **Negocia el contrato** con las cláusulas que exige DORA a los proveedores TIC: derecho de **auditoría**, obligación de **notificar incidentes**, niveles de servicio y **plan de salida**. El proveedor devuelve el *contrato firmado*.
7. **Registra en VulnFollowUp** la referencia del contrato, su fecha de fin, el contacto y la **fecha de próxima revisión** (`PUT /api/providers/{id}`).

### Fase 4 · Seguimiento continuo (a la vez que la fase 5)
La **compuerta paralela** abre dos caminos que funcionan al mismo tiempo mientras dure la relación:

8. El **analista** registra y sigue las vulnerabilidades de los activos del proveedor (CU3 y CU4).
9. **VulnFollowUp evalúa la regla "proveedor en riesgo"** (sección 4).
10. **Decisión: ¿proveedor en riesgo?**
    - **Sí:** el analista **avisa al proveedor y le exige la remediación** (mensaje *Aviso de remediación*).
    - **No:** no hace falta actuar.
11. Se vuelve al paso 8: el seguimiento es continuo.

### Fase 5 · Revisión periódica
12. **Temporizador:** el proceso espera hasta la **fecha de revisión** del contrato.
13. **VulnFollowUp genera el informe del proveedor**: sus vulnerabilidades pendientes, su severidad, su fecha objetivo y si está en riesgo (`GET /api/providers/{id}/report`).
14. El responsable **analiza el informe y el contrato**.
15. **Decisión:**
    - **Renovar:** fija una nueva fecha de revisión y espera a la siguiente.
    - **Mejorar:** exige al proveedor un plan de mejora y lo vuelve a revisar en la siguiente fecha.
    - **Terminar:** **ejecuta el plan de salida** (migrar el servicio a otro proveedor) y **desvincula los activos**. El evento de fin de **terminación** cierra todo el proceso, también el seguimiento continuo de la fase 4.

---

## 3. Tareas, responsables y soporte en VulnFollowUp

| # | Tarea | Quién | En VulnFollowUp | Automatizada |
|---|---|---|---|:-:|
| 2 | Recoger datos y documentación | ADMIN | — (fuera del sistema) | No |
| 3 | Registrar el proveedor | ADMIN | `POST /api/providers` (403 para ANALYST y VIEWER) | No |
| 4 | Asignar criticidad | ADMIN | Campo `criticality` (LOW, MEDIUM, HIGH, CRITICAL) | No |
| 5 | Vincular activos | ADMIN | Relación proveedor ↔ activos (`assetIds`) | No |
| 6 | Negociar el contrato | ADMIN y proveedor | — (fuera del sistema) | No |
| 7 | Registrar contrato y revisión | ADMIN | `contractRef`, `contractEnd`, `nextReviewDate`, contacto (`PUT /api/providers/{id}`) | No |
| 8 | Seguir vulnerabilidades | ANALYST | `/api/vulnerabilities` (CU3, CU4) | No |
| 9 | Evaluar la regla "en riesgo" | Sistema | `ProviderRiskEvaluator` en cada consulta de proveedores | **Sí** |
| 10 | Avisar al proveedor | ANALYST | El aviso se apoya en el informe | No (hoja de ruta: aviso automático) |
| 12 | Esperar la fecha de revisión | Sistema | `nextReviewDate`; si pasa, la regla R2 marca el proveedor en riesgo | **Sí** |
| 13 | Generar el informe | Sistema | `GET /api/providers/{id}/report` (consulta JDBC de pendientes) | **Sí** |
| 14-15 | Analizar y decidir | ADMIN | Consulta del informe; edición del proveedor | No |

Todos los roles pueden **consultar** proveedores e informes; solo **ADMIN** puede darlos de alta o editarlos. El backend lo comprueba en cada petición.

---

## 4. Modelo de proveedor y regla de negocio

**Datos del proveedor** (entidad `IctProvider`, tabla `ict_provider`):

| Campo | Para qué sirve en el proceso |
|---|---|
| `name`, `serviceProvided` | Identificar al proveedor y el servicio que presta (fase 1) |
| `criticality` | Resultado de la evaluación de criticidad (fase 2); activa la regla R1 |
| activos vinculados | Relacionar el proveedor con los sistemas que soporta y con sus vulnerabilidades (fase 2) |
| `contractRef`, `contractEnd` | Datos del contrato (fase 3) |
| `nextReviewDate` | Fecha de la revisión periódica (fase 5); activa la regla R2 |
| `contactName`, `contactEmail` | A quién avisar en las fases 4 y 5 |
| `active` | Proveedor dado de baja tras el plan de salida, sin borrar su historial |

**Regla de negocio "proveedor en riesgo"**, la que pide el enunciado: *"marcar un proveedor crítico que tenga vulnerabilidades críticas abiertas o cuya fecha de revisión haya vencido"*.

- **R1:** el proveedor tiene criticidad **HIGH o CRITICAL** y alguno de sus activos tiene una vulnerabilidad **CRITICAL** sin resolver.
- **R2:** la **fecha de revisión** del contrato ya ha pasado, sea cual sea su criticidad.

Si se cumple alguna, el proveedor aparece "en riesgo" con el motivo concreto (por ejemplo, *"Vulnerabilidad crítica CVE-2021-44228 (CVSS 10.0) sigue PENDING_REMEDIATION en API de pagos"*).

**Por qué este diseño:**
- **Sin duplicar datos:** el proveedor no copia las vulnerabilidades, sino que las obtiene a través de sus activos, como pide el enunciado.
- La criticidad la decide una persona (fase 2), pero la regla se aplica **automáticamente y siempre igual**.
- La fecha de revisión convierte la revisión periódica, que en papel se suele olvidar, en una **alarma del sistema** (R2).

**Datos de prueba:** [`data/providers.json`](../../data/providers.json) carga 6 proveedores, ya vinculados a sus activos, al preparar el entorno (CU1).

---

## 5. Pendiente para la fase final

- Pantalla de proveedores en la web (wireframe D6, ver [`docs/ui`](../ui)) con el cuadro de mando por proveedor.
- Aviso automático al responsable cuando un proveedor pasa a estar "en riesgo" (hoy se ve al consultar).
- Demostración en la defensa: alta de un proveedor, vinculación con un activo e informe de pendientes.
