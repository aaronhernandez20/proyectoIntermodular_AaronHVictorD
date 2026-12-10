# VulnFollowUp · Bilingual technical glossary (English – Spanish)

**Project:** VulnFollowUp · Proyecto Intermodular 2.º DAM (2026-2027) · Hito de Seguimiento
**Module:** Ampliación de Inglés · **Author:** Aarón Hernández Moreno
**Status:** first version for the Hito de Seguimiento (42 terms). More terms will be added in the final phase.

Each term has its Spanish equivalent, a short definition in English and an example of how it is used in VulnFollowUp. The terms are grouped by topic.

## 1. Vulnerabilities and risk

| English | Español | Definition | Example in VulnFollowUp |
|---|---|---|---|
| **vulnerability** | vulnerabilidad | A weakness in a system that an attacker could use to cause harm. | Log4Shell (CVE-2021-44228) is a vulnerability in the Tomcat application server. |
| **threat** | amenaza | Something or someone that could exploit a vulnerability. | A criminal group scanning the Internet for unpatched VPNs is a threat. |
| **exposure** | exposición | How reachable a system is for an attacker. | An asset can be exposed to the *Internet* or only *internal*. |
| **severity** | severidad / gravedad | How serious a vulnerability is, from *None* to *Critical*. | The API calculates the severity from the CVSS score. |
| **CVSS score** | puntuación CVSS | A number from 0.0 to 10.0 that measures the severity of a vulnerability (Common Vulnerability Scoring System). | Spring4Shell has a CVSS score of 9.8, so it is *Critical*. |
| **CVSS vector** | vector CVSS | A text string that describes how a vulnerability can be exploited and its impact. | `CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:C/C:H/I:H/A:H` |
| **CVE** | CVE (identificador público de vulnerabilidad) | A public identifier for a known vulnerability (Common Vulnerabilities and Exposures). | CVE-2022-22965 is the CVE of Spring4Shell. |
| **patch** | parche | An update that fixes a vulnerability. | Installing the patch moves the vulnerability towards *Resolved*. |
| **mitigation** | mitigación | A measure that reduces the risk when a full fix is not possible yet. | Blocking a port at the firewall is a mitigation. |
| **remediation** | remediación / corrección | The process of fixing a vulnerability. | The analyst follows the remediation until the status is *Resolved*. |
| **risk assessment** | evaluación de riesgos | The analysis of which risks exist and how important they are. | The CVSS assessment is part of the risk assessment. |

## 2. Management and regulation (DORA)

| English | Español | Definition | Example in VulnFollowUp |
|---|---|---|---|
| **asset** | activo | A system, application or service that the organisation needs to protect. | The payments API and the customer database are assets. |
| **ICT third-party provider** | proveedor TIC externo | A company that supplies information and communication technology services. | HostingSur S.L. hosts the payments API. |
| **criticality** | criticidad | How important a provider or service is for the business. | A provider that supports payments has *Critical* criticality. |
| **operational resilience** | resiliencia operativa | The ability to keep services running, or recover quickly, after an incident. | DORA asks financial entities to prove their digital operational resilience. |
| **compliance** | cumplimiento normativo | Following the laws and rules that apply to the organisation. | VulnFollowUp provides evidence; it does not certify compliance. |
| **audit trail** | registro de auditoría | A record of who did what and when. | Every status change is saved in the audit trail. |
| **evidence** | evidencia | Proof that an action was done. | Evidence is required to mark a vulnerability as *Resolved*. |
| **target date / due date** | fecha objetivo / fecha límite | The date by which a vulnerability must be fixed. | A vulnerability is *overdue* when its target date has passed. |
| **exit plan** | plan de salida | A plan to replace a provider without stopping the service. | The exit plan is executed when a contract is terminated. |
| **stakeholder** | parte interesada | A person or group affected by the project or interested in it. | The Chief Risk Officer is a key stakeholder. |

## 3. Security and access control

| English | Español | Definition | Example in VulnFollowUp |
|---|---|---|---|
| **authentication** | autenticación | Checking who a user is. | The user logs in with a username and a password. |
| **authorisation** | autorización | Checking what a user is allowed to do. | A *Viewer* is not authorised to create assets (403). |
| **role-based access control (RBAC)** | control de acceso basado en roles | Giving permissions according to the user's role. | ADMIN, ANALYST and VIEWER have different permissions. |
| **token** | token / testigo | A piece of data that proves the user is logged in. | The web sends the JWT token in every request. |
| **hash** | hash / resumen criptográfico | A one-way transformation of data; it cannot be reversed. | Passwords are stored as BCrypt hashes, never in plain text. |
| **encryption** | cifrado | Transforming data so that only authorised people can read it. | HTTPS encrypts the communication between the clients and the API. |
| **certificate** | certificado | A file that proves the identity of a server and enables HTTPS. | The backend uses a self-signed certificate on port 8443. |

## 4. Software development and API

| English | Español | Definition | Example in VulnFollowUp |
|---|---|---|---|
| **endpoint** | endpoint / punto de acceso | A URL of the API that performs one operation. | `GET /api/assets` returns the list of assets. |
| **request / response** | petición / respuesta | The message a client sends to the API and the answer it receives. | A request without a token receives a 401 response. |
| **payload** | carga útil / cuerpo | The data sent inside a request or a response. | The JSON payload of a new vulnerability contains its CVSS vector. |
| **background task** | tarea en segundo plano | A job that runs without making the user wait. | The JSON import runs as a background task. |
| **thread pool** | grupo de hilos | A fixed set of threads that are reused to run many tasks. | The import uses an `ExecutorService` thread pool. |
| **race condition** | condición de carrera | An error that happens when two threads change the same data at the same time. | A lock protects the import counter against race conditions. |
| **optimistic locking** | bloqueo optimista | Detecting that someone else changed a record before saving it. | If two users edit the same asset, the second one gets a 409 error. |
| **rollback** | reversión (de una transacción) | Undoing all the changes of a transaction when something fails. | If one record of the import file is invalid, a rollback undoes the whole import. |

## 5. Interface and product

| English | Español | Definition | Example in VulnFollowUp |
|---|---|---|---|
| **dashboard** | panel de control / cuadro de mando | A screen that summarises the key figures. | The dashboard shows the pending vulnerabilities by severity. |
| **wireframe** | wireframe / boceto de pantalla | A simple drawing of a screen used to plan its structure. | The wireframes were designed in Figma before the code. |
| **accessibility** | accesibilidad | Making an application usable by everyone, including people with disabilities. | Severity is shown with colour **and** text (WCAG 2.1 AA). |
| **dark mode** | modo oscuro | A colour theme with a dark background. | The user can switch to dark mode in the header. |
| **deployment** | despliegue | Putting an application into a server so that people can use it. | Docker Compose deploys the database and the backend locally. |
| **container** | contenedor | A package with an application and everything it needs to run. | The backend runs in a Docker container. |
