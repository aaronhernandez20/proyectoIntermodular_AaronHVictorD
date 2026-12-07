-- =====================================================================
-- VulnFollowUp - database/data.sql
-- Datos iniciales (sintéticos o públicos) para una base de datos recién creada con schema.sql:
--   * 3 roles y 3 usuarios de prueba (contraseñas con hash BCrypt)
--   * 10 activos            (mismo contenido que data/assets.json)
--   * 6 proveedores TIC     (mismo contenido que data/providers.json) y sus activos
--   * 23 vulnerabilidades   (mismo contenido que data/vulnerabilities_ok.json:
--                            11 CVE reales verificadas en NVD + 12 sintéticas)
--   * relación N:M vulnerabilidad-activo, histórico CVSS inicial y evidencias
--
-- Todo va en UNA transacción: si cualquier INSERT falla (p. ej. un CHECK de CVSS),
-- no se guarda nada (ROLLBACK automático de psql con ON_ERROR_STOP).
-- Usuarios de prueba: admin/admin123 · analyst/analyst123 · viewer/viewer123
--
-- Se genera a partir de los ficheros de data/ para que los datos sean idénticos a los
-- que carga el backend en CU1. El test SqlScriptsSyncTest lo comprueba.
-- =====================================================================
\set ON_ERROR_STOP on
-- El fichero está en UTF-8 (acentos y ñ): así psql no depende de la codificación de la consola de Windows
SET client_encoding = 'UTF8';
BEGIN;

-- ---------- Roles y usuarios ----------
INSERT INTO app_role (name) VALUES ('ADMIN'), ('ANALYST'), ('VIEWER');

INSERT INTO app_user (username, full_name, password) VALUES
  ('admin',   'Admin VulnFollowUp', '{bcrypt}$2a$10$IeMoCo1Nvrgw9Va.hYcs/.E4vmxkwmYIkMFH2eN5UjH.HkWTqgBAG'),
  ('analyst', 'Ana Analista',       '{bcrypt}$2a$10$v7qwm47QU7R9//dsgFHYp./5w69Fmvm67wJGxt4T4t9h/L1RRBPpm'),
  ('viewer',  'Victor Viewer',      '{bcrypt}$2a$10$.GaCy4MwlXsma8YqYbUhPeJk3CijdHghlaBaUs9SBAuanNXoMMeCy');

INSERT INTO app_user_role (user_id, role_id)
SELECT u.id, r.id FROM app_user u JOIN app_role r ON r.name = upper(u.username);

-- ---------- Activos (data/assets.json) ----------
INSERT INTO asset (name, type, owner, environment, exposure) VALUES
  ('API de pagos', 'API', 'Equipo Pagos', 'PRODUCTION', 'INTERNET'),
  ('Portal web de clientes', 'WEB_APP', 'Equipo Frontend', 'PRODUCTION', 'INTERNET'),
  ('App móvil banca', 'MOBILE_APP', 'Equipo Móvil', 'PRODUCTION', 'INTERNET'),
  ('Servidor de aplicaciones Tomcat', 'SERVER', 'Equipo Sistemas', 'PRODUCTION', 'INTERNAL'),
  ('Base de datos de clientes', 'DATABASE', 'Equipo Datos', 'PRODUCTION', 'INTERNAL'),
  ('Servidor de correo', 'SERVER', 'Equipo Sistemas', 'PRODUCTION', 'INTERNET'),
  ('VPN corporativa', 'NETWORK', 'Equipo Redes', 'PRODUCTION', 'INTERNET'),
  ('Servicio de logs centralizados', 'SERVER', 'Equipo Seguridad', 'PRODUCTION', 'INTERNAL'),
  ('API de pagos (preproducción)', 'API', 'Equipo Pagos', 'STAGING', 'INTERNAL'),
  ('Entorno de pruebas QA', 'WEB_APP', 'Equipo QA', 'TEST', 'INTERNAL');

-- ---------- Proveedores TIC (data/providers.json) ----------
INSERT INTO ict_provider (name, service_provided, criticality, contract_ref, contract_end, next_review_date, contact_name, contact_email) VALUES
  ('HostingSur S.L.', 'Alojamiento cloud de la API de pagos y del portal web', 'CRITICAL', 'HS-2025-014', DATE '2027-06-30', DATE '2027-03-15', 'Laura Méndez', 'soporte@hostingsur.example'),
  ('RedSegura Comunicaciones S.A.', 'VPN corporativa y conectividad entre sedes', 'HIGH', 'RS-2024-007', DATE '2027-12-31', DATE '2026-10-31', 'Andrés Gil', 'noc@redsegura.example'),
  ('MailCloud Ibérica S.L.', 'Correo corporativo gestionado', 'HIGH', 'MC-2025-031', DATE '2028-01-31', DATE '2027-05-01', 'Sonia Prieto', 'cuentas@mailcloud.example'),
  ('DataCustodia S.A.', 'Administración y copias de la base de datos de clientes', 'CRITICAL', 'DC-2023-102', DATE '2027-09-30', DATE '2027-02-28', 'Marcos Rey', 'dba@datacustodia.example'),
  ('LogStream Analytics S.L.', 'Plataforma SaaS de logs centralizados', 'MEDIUM', 'LS-2025-003', DATE '2027-03-31', DATE '2026-11-15', 'Elena Torres', 'help@logstream.example'),
  ('QA Testing Partners S.L.', 'Mantenimiento del entorno de pruebas', 'LOW', 'QA-2026-001', DATE '2027-12-31', DATE '2027-09-01', 'Pablo Sanz', 'qa@qatesting.example');

-- Activos que presta cada proveedor (N:1)
UPDATE asset SET provider_id = (SELECT id FROM ict_provider WHERE name = 'HostingSur S.L.')
 WHERE name IN ('API de pagos', 'Portal web de clientes', 'API de pagos (preproducción)');
UPDATE asset SET provider_id = (SELECT id FROM ict_provider WHERE name = 'RedSegura Comunicaciones S.A.')
 WHERE name IN ('VPN corporativa');
UPDATE asset SET provider_id = (SELECT id FROM ict_provider WHERE name = 'MailCloud Ibérica S.L.')
 WHERE name IN ('Servidor de correo');
UPDATE asset SET provider_id = (SELECT id FROM ict_provider WHERE name = 'DataCustodia S.A.')
 WHERE name IN ('Base de datos de clientes');
UPDATE asset SET provider_id = (SELECT id FROM ict_provider WHERE name = 'LogStream Analytics S.L.')
 WHERE name IN ('Servicio de logs centralizados');
UPDATE asset SET provider_id = (SELECT id FROM ict_provider WHERE name = 'QA Testing Partners S.L.')
 WHERE name IN ('Entorno de pruebas QA');

-- ---------- Vulnerabilidades (data/vulnerabilities_ok.json) ----------
INSERT INTO vulnerability (code, title, description, published_date, status, cvss_version, cvss_vector,
                           cvss_score, severity, assignee_id, target_date, reference_urls) VALUES
  ('CVE-2021-44228', 'Log4Shell: ejecución remota de código en Apache Log4j',
   'Las funciones JNDI de Apache Log4j2 no protegen frente a servidores LDAP controlados por un atacante, lo que permite ejecutar código remoto a través de los mensajes que se registran en los logs.',
   '2021-12-10', 'PENDING_REMEDIATION', '3.1', 'CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:C/C:H/I:H/A:H', 10.0, 'CRITICAL',
   (SELECT id FROM app_user WHERE username = 'analyst'), '2026-12-05', 'https://nvd.nist.gov/vuln/detail/CVE-2021-44228'),
  ('CVE-2014-0160', 'Heartbleed: lectura de memoria en OpenSSL',
   'Un fallo en el manejo de los mensajes heartbeat de OpenSSL 1.0.1 permite a un atacante remoto leer memoria del servidor, incluidas claves privadas.',
   '2014-04-07', 'CLOSED', '3.1', 'CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:N/A:N', 7.5, 'HIGH',
   (SELECT id FROM app_user WHERE username = 'analyst'), '2026-10-15', 'https://nvd.nist.gov/vuln/detail/CVE-2014-0160'),
  ('CVE-2017-5638', 'Apache Struts: ejecución remota de código por la cabecera Content-Type',
   'El parser Jakarta Multipart de Apache Struts 2 gestiona mal las excepciones y permite ejecutar comandos mediante una cabecera Content-Type manipulada.',
   '2017-03-11', 'RESOLVED', '3.1', 'CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:H', 9.8, 'CRITICAL',
   (SELECT id FROM app_user WHERE username = 'analyst'), '2026-11-20', 'https://nvd.nist.gov/vuln/detail/CVE-2017-5638'),
  ('CVE-2019-0708', 'BlueKeep: ejecución remota de código en Escritorio Remoto',
   'Un atacante sin autenticar puede ejecutar código en sistemas Windows enviando peticiones manipuladas por RDP.',
   '2019-05-16', 'OPEN', '3.1', 'CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:H', 9.8, 'CRITICAL',
   NULL, NULL, 'https://nvd.nist.gov/vuln/detail/CVE-2019-0708'),
  ('CVE-2021-26855', 'ProxyLogon: ejecución remota de código en Microsoft Exchange',
   'Fallo de Microsoft Exchange Server que permite ejecución remota de código y que CISA incluye en su catálogo de vulnerabilidades explotadas.',
   '2021-03-03', 'PENDING_REMEDIATION', '3.1', 'CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:H', 9.8, 'CRITICAL',
   (SELECT id FROM app_user WHERE username = 'analyst'), '2026-11-25', 'https://nvd.nist.gov/vuln/detail/CVE-2021-26855'),
  ('CVE-2022-22965', 'Spring4Shell: ejecución remota de código en Spring Framework',
   'Las aplicaciones Spring MVC y WebFlux sobre JDK 9+ pueden ser explotadas mediante el enlace de datos (data binding) para ejecutar código.',
   '2022-04-01', 'PENDING_REMEDIATION', '3.1', 'CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:H', 9.8, 'CRITICAL',
   (SELECT id FROM app_user WHERE username = 'analyst'), '2026-12-10', 'https://nvd.nist.gov/vuln/detail/CVE-2022-22965'),
  ('CVE-2023-34362', 'MOVEit Transfer: inyección SQL sin autenticación',
   'Una inyección SQL en la aplicación web de Progress MOVEit Transfer permite acceder a su base de datos; fue explotada de forma masiva en 2023.',
   '2023-06-02', 'OPEN', '3.1', 'CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:H', 9.8, 'CRITICAL',
   NULL, NULL, 'https://nvd.nist.gov/vuln/detail/CVE-2023-34362'),
  ('CVE-2020-1472', 'Zerologon: elevación de privilegios en Netlogon',
   'Un fallo en el canal seguro de Netlogon permite a un atacante sin autenticar obtener privilegios de administrador del dominio.',
   '2020-08-17', 'RESOLVED', '3.1', 'CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:C/C:H/I:H/A:H', 10.0, 'CRITICAL',
   (SELECT id FROM app_user WHERE username = 'analyst'), '2026-11-10', 'https://nvd.nist.gov/vuln/detail/CVE-2020-1472'),
  ('CVE-2021-34527', 'PrintNightmare: ejecución remota en la cola de impresión de Windows',
   'El servicio Print Spooler de Windows realiza operaciones de ficheros privilegiadas de forma incorrecta y permite ejecutar código como SYSTEM.',
   '2021-07-02', 'OPEN', '3.1', 'CVSS:3.1/AV:N/AC:L/PR:L/UI:N/S:U/C:H/I:H/A:H', 8.8, 'HIGH',
   NULL, NULL, 'https://nvd.nist.gov/vuln/detail/CVE-2021-34527'),
  ('CVE-2024-3094', 'Puerta trasera en la librería xz/liblzma',
   'Se insertó código malicioso en los paquetes de xz a partir de la versión 5.6.0, capaz de modificar liblzma e interceptar datos de cualquier software que la use.',
   '2024-03-29', 'CLOSED', '3.1', 'CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:C/C:H/I:H/A:H', 10.0, 'CRITICAL',
   (SELECT id FROM app_user WHERE username = 'analyst'), '2026-09-30', 'https://nvd.nist.gov/vuln/detail/CVE-2024-3094'),
  ('CVE-2023-44487', 'HTTP/2 Rapid Reset: denegación de servicio',
   'Cancelar peticiones HTTP/2 de forma muy rápida permite agotar los recursos del servidor; se explotó entre agosto y octubre de 2023.',
   '2023-10-10', 'PENDING_REMEDIATION', '3.1', 'CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:N/I:N/A:H', 7.5, 'HIGH',
   (SELECT id FROM app_user WHERE username = 'analyst'), '2026-12-20', 'https://nvd.nist.gov/vuln/detail/CVE-2023-44487'),
  ('VFU-0001', 'Credenciales por defecto en el panel de administración de QA',
   'El entorno de pruebas mantiene el usuario admin con la contraseña de fábrica.',
   '2026-10-02', 'OPEN', '3.1', 'CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:H', 9.8, 'CRITICAL',
   NULL, NULL, NULL),
  ('VFU-0002', 'TLS 1.0 habilitado en la API de pagos',
   'El balanceador sigue aceptando TLS 1.0 y suites de cifrado débiles.',
   '2026-10-05', 'PENDING_REMEDIATION', '3.1', 'CVSS:3.1/AV:N/AC:H/PR:N/UI:N/S:U/C:H/I:N/A:N', 5.9, 'MEDIUM',
   (SELECT id FROM app_user WHERE username = 'analyst'), '2026-12-15', NULL),
  ('VFU-0003', 'XSS reflejado en el buscador del portal de clientes',
   'El parámetro q del buscador se devuelve sin escapar en la página de resultados.',
   '2026-10-08', 'RESOLVED', '3.1', 'CVSS:3.1/AV:N/AC:L/PR:N/UI:R/S:C/C:L/I:L/A:N', 6.1, 'MEDIUM',
   (SELECT id FROM app_user WHERE username = 'analyst'), '2026-11-15', NULL),
  ('VFU-0004', 'Token de sesión guardado en texto plano en la app móvil',
   'La app guarda el token en SharedPreferences sin cifrar.',
   '2026-10-12', 'OPEN', '3.1', 'CVSS:3.1/AV:L/AC:L/PR:L/UI:N/S:U/C:H/I:N/A:N', 5.5, 'MEDIUM',
   NULL, NULL, NULL),
  ('VFU-0005', 'Backups de la base de datos de clientes sin cifrar',
   'Las copias nocturnas se guardan sin cifrado en un recurso compartido interno.',
   '2026-10-15', 'PENDING_REMEDIATION', '3.1', 'CVSS:3.1/AV:N/AC:H/PR:H/UI:N/S:U/C:H/I:N/A:N', 4.4, 'MEDIUM',
   (SELECT id FROM app_user WHERE username = 'analyst'), '2026-12-31', NULL),
  ('VFU-0006', 'Cabeceras de seguridad HTTP ausentes en el portal',
   'Faltan X-Frame-Options y Strict-Transport-Security en las respuestas.',
   '2026-10-20', 'OPEN', '3.1', 'CVSS:3.1/AV:N/AC:H/PR:N/UI:R/S:U/C:L/I:N/A:N', 3.1, 'LOW',
   NULL, NULL, NULL),
  ('VFU-0007', 'Listado de directorios activo en el servidor de logs',
   'El servidor web del sistema de logs muestra el contenido de las carpetas.',
   '2026-10-22', 'CLOSED', '3.1', 'CVSS:3.1/AV:A/AC:L/PR:N/UI:N/S:U/C:L/I:N/A:N', 4.3, 'MEDIUM',
   (SELECT id FROM app_user WHERE username = 'analyst'), '2026-11-05', NULL),
  ('VFU-0008', 'Versión del servidor expuesta en las respuestas de error',
   'Las páginas de error muestran la versión exacta de Tomcat.',
   '2026-10-25', 'OPEN', '3.1', 'CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:L/I:N/A:N', 5.3, 'MEDIUM',
   NULL, NULL, NULL),
  ('VFU-0009', 'Sin límite de intentos en el login de la VPN',
   'El portal de la VPN no bloquea tras varios intentos fallidos.',
   '2026-11-02', 'OPEN', '3.1', 'CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:L/I:L/A:N', 6.5, 'MEDIUM',
   NULL, NULL, NULL),
  ('VFU-0010', 'Registro de logs insuficiente en la API de preproducción',
   'La API no registra los intentos de acceso denegado.',
   '2026-11-05', 'OPEN', '3.1', 'CVSS:3.1/AV:N/AC:H/PR:H/UI:N/S:U/C:N/I:L/A:N', 2.2, 'LOW',
   NULL, NULL, NULL),
  ('VFU-0011', 'Enlace de recuperación de contraseña sin caducidad',
   'El enlace enviado por email sigue siendo válido indefinidamente.',
   '2026-11-10', 'PENDING_REMEDIATION', '3.1', 'CVSS:3.1/AV:N/AC:H/PR:N/UI:R/S:U/C:H/I:H/A:N', 6.8, 'MEDIUM',
   (SELECT id FROM app_user WHERE username = 'analyst'), '2026-12-12', NULL),
  ('VFU-0012', 'Inyección SQL en el endpoint de conciliación de la API de pagos',
   'El parámetro fecha del endpoint /reconcile se concatena en la consulta SQL.',
   '2026-11-18', 'PENDING_REMEDIATION', '3.1', 'CVSS:3.1/AV:N/AC:L/PR:L/UI:N/S:U/C:H/I:H/A:N', 8.1, 'HIGH',
   (SELECT id FROM app_user WHERE username = 'analyst'), '2026-12-02', NULL);

-- ---------- Relación N:M vulnerabilidad <-> activo ----------
INSERT INTO vulnerability_asset (vulnerability_id, asset_id)
SELECT v.id, a.id
FROM (VALUES
  ('CVE-2021-44228', 'Servidor de aplicaciones Tomcat'),
  ('CVE-2021-44228', 'Servicio de logs centralizados'),
  ('CVE-2014-0160', 'Servidor de correo'),
  ('CVE-2017-5638', 'Portal web de clientes'),
  ('CVE-2019-0708', 'VPN corporativa'),
  ('CVE-2021-26855', 'Servidor de correo'),
  ('CVE-2022-22965', 'API de pagos'),
  ('CVE-2022-22965', 'API de pagos (preproducción)'),
  ('CVE-2023-34362', 'Base de datos de clientes'),
  ('CVE-2020-1472', 'Servidor de aplicaciones Tomcat'),
  ('CVE-2021-34527', 'Entorno de pruebas QA'),
  ('CVE-2024-3094', 'Servidor de aplicaciones Tomcat'),
  ('CVE-2023-44487', 'API de pagos'),
  ('CVE-2023-44487', 'Portal web de clientes'),
  ('VFU-0001', 'Entorno de pruebas QA'),
  ('VFU-0002', 'API de pagos'),
  ('VFU-0003', 'Portal web de clientes'),
  ('VFU-0004', 'App móvil banca'),
  ('VFU-0005', 'Base de datos de clientes'),
  ('VFU-0006', 'Portal web de clientes'),
  ('VFU-0007', 'Servicio de logs centralizados'),
  ('VFU-0008', 'Servidor de aplicaciones Tomcat'),
  ('VFU-0009', 'VPN corporativa'),
  ('VFU-0010', 'API de pagos (preproducción)'),
  ('VFU-0011', 'App móvil banca'),
  ('VFU-0011', 'Portal web de clientes'),
  ('VFU-0012', 'API de pagos')
) AS x(code, asset_name)
JOIN vulnerability v ON v.code = x.code
JOIN asset a ON a.name = x.asset_name;

-- ---------- Histórico CVSS: primera valoración de cada vulnerabilidad ----------
INSERT INTO cvss_assessment (vulnerability_id, cvss_version, cvss_vector, cvss_score, severity, assessed_by)
SELECT id, cvss_version, cvss_vector, cvss_score, severity, 'system' FROM vulnerability;

-- ---------- Evidencias de las vulnerabilidades resueltas o cerradas ----------
INSERT INTO vuln_comment (vulnerability_id, author, text, evidence)
SELECT v.id, 'system', 'Evidencia importada', x.evidence
FROM (VALUES
  ('CVE-2014-0160', 'OpenSSL actualizado a 1.0.1g y certificados reemitidos - CR-0871'),
  ('CVE-2017-5638', 'Struts actualizado a 2.5.33 - despliegue #431'),
  ('CVE-2020-1472', 'Parche de agosto 2020 aplicado y modo de aplicación forzada activado - CR-0902'),
  ('CVE-2024-3094', 'xz degradado a 5.4.6 y verificado con el script de detección - CR-0855'),
  ('VFU-0003', 'Escapado de salida y cabecera CSP añadidos - PR #214'),
  ('VFU-0007', 'Directiva autoindex desactivada - CR-0915')
) AS x(code, evidence)
JOIN vulnerability v ON v.code = x.code;

-- ---------- Auditoría de la carga ----------
INSERT INTO audit_log (entity_type, entity_id, action, username, details)
SELECT 'VULNERABILITY', id, 'IMPORT', 'system', code || ' ' || severity || ' ' || status FROM vulnerability;

COMMIT;
