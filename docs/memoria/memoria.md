# VulnFollowUp: memoria del hito de seguimiento (60-70 %)

**Proyecto intermodular 2.º DAM · Curso 2026-2027 · Instituto Nebrija de Formación Profesional**

**Autores:** Andres Fernandez, Alvaro Esteban
**Repositorio:** https://github.com/andress256/vulnfollowup (privado; acceso para el profesorado a solicitud)
**Fecha de entrega:** 11 de diciembre de 2026

## 1. Estado del proyecto

VulnFollowUp es una herramienta defensiva para gestionar y priorizar vulnerabilidades (contexto DORA). Este hito entrega el servidor estable y verificable. Los clientes están en fase de esqueleto.

| Bloque | Estado |
|---|---|
| Login con tres roles, hash BCrypt, RBAC verificado en servidor | Hecho |
| API de activos y vulnerabilidades, estados, validación CVSS | Hecho |
| HTTPS con certificado local | Hecho |
| Importación JSON transaccional con informe de errores (22 registros) | Hecho |
| Filtros combinados (severidad, estado, activo, responsable, rango de puntuación) | Hecho |
| Concurrencia: tarea en segundo plano, bloqueo, bloqueo optimista, pruebas | Hecho |
| Scripts SQL, diagrama ER, colección Postman | Hecho |
| Casos de uso y diagramas de flujo | Hecho |
| Resumen del dashboard (`GET /api/dashboard/summary`) | Hecho |
| Cliente Angular: login, listado con filtros, cambio de estado (no VIEWER), dashboard con barras y pantalla de importación (solo ADMIN) | Hecho; faltan detalle y formularios |
| Wireframes de la app móvil | Borrador PNG; falta prototipo Figma |
| Proveedores TIC, comentarios y auditoría, informe con ProcessBuilder | Pendiente (fase final) |
| App Android | Pendiente |

## 2. Stack tecnológico, versiones e infraestructura

| Ámbito | Detalle |
|---|---|
| Lenguaje y runtime | Java 25 LTS (Eclipse Temurin 25.0.5) |
| Gestor de dependencias | Maven 3.10.1, mediante Maven Wrapper (no hace falta instalar Maven) |
| Framework | Spring Boot 4.1.2: Web MVC, Security, Data JPA (Hibernate), Validation |
| Autenticación | Token opaco propio (en memoria, 8 h) con filtro Bearer; contraseñas con BCrypt. No se usa JWT |
| Base de datos | H2 2.4.240 en fichero para desarrollo; driver PostgreSQL 42.7.14 incluido; `database/schema.sql` en dialecto PostgreSQL |
| Scripts SQL | `database/schema.sql` y `database/data.sql` (comprobados cargándolos en H2 en modo PostgreSQL: 22 vulnerabilidades, 28 relaciones) |
| Despliegue local | Nativo, Tomcat embebido, puerto 8080 con HTTPS |
| Certificado SSL | Autofirmado, generado con `keytool` (PKCS12, RSA 2048, 365 días) mediante `backend/scripts/generate-cert.ps1`; no se sube al repositorio |
| Cliente web | Angular 22 (TypeScript 6), Node.js 24, servidor de desarrollo `ng serve` |
| Cliente móvil | Android (pendiente) |
| Pruebas | JUnit 5 y Spring Boot Test (12 pruebas); Postman 2.1 y Newman 6.2.3 |

## 3. Arquitectura y datos

### 3.1. Capas

- **Controladores REST** (`web/`): reciben y validan la petición, devuelven códigos HTTP.
- **Servicios** (`service/`, `imports/`): reglas de negocio: coherencia CVSS, importación.
- **Repositorios JPA** (`repository/`): acceso a datos con consultas JPQL.
- **Entidades** (`model/`): `AppUser`, `Asset`, `Vulnerability` y enumerados.
- **Seguridad** (`security/`): filtro de token, reglas por rol, BCrypt y CORS.
- **Configuración** (`application.properties`): base de datos, SSL, rutas de datos y contraseñas de desarrollo.

Pendiente: sustituir las entidades devueltas por DTOs en las respuestas.

### 3.2. Modelo entidad-relación

![Diagrama ER](../er-diagram.png)

- Una vulnerabilidad puede afectar a varios activos y un activo puede tener varias vulnerabilidades: relación N:M mediante `vulnerability_asset`.
- El identificador de vulnerabilidad es único. El script SQL añade restricciones `CHECK` para el estado, la severidad y la coherencia entre versión y vector.
- Las tablas `vulnerability_comment`, `audit_log` y `ict_provider` figuran en el diagrama como pendientes.

### 3.3. Importación JSON transaccional

El servicio valida todos los registros antes de guardar nada y acumula los errores. Si la lista de errores no está vacía, devuelve un informe con la posición y el motivo de cada fallo y no guarda ningún registro. Si está vacía, guarda todo en una única transacción (`@Transactional`). Así la base de datos nunca queda a medias.

Para la demostración hay dos ficheros: `data/vulnerabilities.json` (22 registros correctos) y `data/vulnerabilities-invalid.json` (tres errores intencionados: severidad incoherente, vector que no corresponde a la versión y activo inexistente). Las pruebas `ImportServiceTest` comprueban que el fichero correcto se importa y que el erróneo deja la base de datos vacía.

### 3.4. Consultas

`GET /api/vulnerabilities` admite `severity`, `status`, `assetId`, `responsible`, `minScore` y `maxScore` combinables; cada parámetro es opcional y se resuelve en una única consulta JPQL ordenada por puntuación descendente.

## 4. Concurrencia y seguridad

### 4.1. Recursos compartidos y protección

| Recurso compartido | Riesgo | Mecanismo |
|---|---|---|
| Estado de una vulnerabilidad | Pérdida de actualizaciones: dos analistas guardan a la vez y el segundo sobrescribe al primero | Bloqueo optimista `@Version`; el segundo recibe 409 |
| Mapa de tareas de importación | Escrituras desde el hilo de trabajo y lecturas desde peticiones HTTP | `ConcurrentHashMap` |
| Contador de importaciones | Incrementos perdidos | `AtomicInteger` |
| Escritura de importaciones | Dos importaciones simultáneas generan errores de duplicados confusos | `ReentrantLock`: una a la vez |

La importación se ejecuta en un `ExecutorService` de 2 hilos. La petición responde 202 con un `jobId` y el estado se consulta con `GET /api/import/{jobId}`. Los errores del hilo se registran en el log y se comunican en el informe.

**Qué pasaría sin sincronización:** ambos analistas leen la versión 0; el primero guarda; el segundo guardaría encima sin darse cuenta. Con `@Version`, la actualización del segundo falla porque la versión ya es 1.

**Pruebas** (`ConcurrencyTest`): dos hilos leen el mismo registro, esperan en un `CyclicBarrier` y guardan a la vez; exactamente uno gana y la versión final es 1. Otra prueba lanza dos importaciones idénticas a la vez y comprueba que solo una tiene éxito y que el contador vale 2.

### 4.2. Seguridad

- **HTTPS:** el servidor arranca con certificado autofirmado local. Clave y ruta se externalizan con variables de entorno (`.env.example`); el almacén `.p12` está en `.gitignore`.
- **Contraseñas:** BCrypt con sal. Las contraseñas de las cuentas de prueba son sintéticas y solo existen en la configuración de desarrollo.
- **RBAC:** el servidor decide por rol y no confía en el cliente.

| Acción | ADMIN | ANALYST | VIEWER |
|---|---|---|---|
| Consultar activos y vulnerabilidades | Sí | Sí | Sí |
| Crear activos y vulnerabilidades, cambiar estado | Sí | Sí | 403 |
| Importar JSON | Sí | 403 | 403 |
| Sin token | 401 | 401 | 401 |

- **Validación:** longitudes máximas, campos obligatorios, rango de puntuación y coherencia CVSS.
- **Pendiente:** modelo de amenazas, cierre de sesión que invalide el token, y proveedores solo para ADMIN (módulo SGE).

## 5. Casos de uso y diagramas de flujo

<!--INCLUDE use-cases.md-->

## 6. Pruebas

- **Automáticas:** `./mvnw test` ejecuta 12 pruebas: validación CVSS (5), importación (3), concurrencia (2) y arranque de contexto (1). Resultado: todas pasan.
- **Postman:** `backend/tests/VulnFollowUp.postman_collection.json` y el entorno `VulnFollowUp.local.postman_environment.json`. Cubre el login con los tres roles, alta y filtrado, rechazo 401/403/400 y la importación correcta y errónea. Ejecutada con Newman sobre HTTPS: 22 peticiones y 24 aserciones, 0 fallos.

## 6.1. UI/UX

Los wireframes de la aplicación móvil están en `docs/ui/` (login, listado con filtros, detalle con cambio de estado). Son un borrador en PNG; el prototipo navegable en Figma está pendiente.

| Pantalla | Endpoint |
|---|---|
| Login | `POST /api/auth/login` |
| Listado con filtros | `GET /api/vulnerabilities?severity=&status=` |
| Detalle y cambio de estado | `GET /api/vulnerabilities/{id}`, `PATCH /api/vulnerabilities/{id}/status` |

![Login](../ui/wireframe-01-login.png) ![Listado](../ui/wireframe-02-list.png) ![Detalle](../ui/wireframe-03-detail.png)

## 7. Módulos transversales (borrador)

| Módulo | Entregable | Estado |
|---|---|---|
| Inglés Profesional y Ampliación | README, glosario, executive summary | README en inglés hecho; resto pendiente |
| IPE II | Guion y vídeo de demostración | Pendiente |
| Digitalización | Lean Canvas, DAFO, presupuesto, informe | Pendiente |
| Sostenibilidad | Informe y decálogo | Pendiente; medida prevista: paginación de listados |

## 8. Reparto del trabajo

Pendiente de completar por el equipo con las contribuciones individuales de Andres Fernandez y Alvaro Esteban. El historial de commits del repositorio refleja la trazabilidad.

## 9. Declaración de uso de inteligencia artificial

El equipo ha utilizado una herramienta de IA generativa (Claude, de Anthropic) como apoyo en la generación de borradores de código, pruebas y documentación. El equipo ha revisado, ejecutado y probado el resultado y es responsable de él. El proyecto no incluye funciones de IA en su producto base.
