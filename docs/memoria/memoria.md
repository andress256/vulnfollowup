# VulnFollowUp: memoria del hito de seguimiento (60-70 %)

Proyecto intermodular 2.º DAM, curso 2026-2027, Instituto Nebrija de Formación Profesional.

Autores: Andres Fernandez y Alvaro Esteban.
Repositorio: https://github.com/andress256/vulnfollowup (privado, se da acceso al profesorado si lo pide).
Entrega: 11 de diciembre de 2026.

## 1. Cómo estamos

VulnFollowUp sirve para llevar el control de las vulnerabilidades de una empresa y de los activos a los que afectan, en el contexto de DORA. Para este hito hemos dejado el servidor estable y comprobable. Los clientes todavía están a medias: el cliente web ya hace lo básico y la app Android ni se ha empezado.

| Parte | Estado |
|---|---|
| Login con tres roles, contraseñas con BCrypt y permisos comprobados en el servidor | Hecho |
| API de activos y vulnerabilidades, cambio de estado y validación CVSS | Hecho |
| HTTPS con certificado local | Hecho |
| Importación JSON con transacción e informe de errores (22 registros) | Hecho |
| Filtros combinados por severidad, estado, activo, responsable y rango de puntuación | Hecho |
| Concurrencia: tarea en segundo plano, bloqueos y bloqueo optimista, con pruebas | Hecho |
| Resumen para el dashboard (`GET /api/dashboard/summary`) | Hecho |
| Scripts SQL, diagrama ER y colección de Postman | Hecho |
| Casos de uso y diagramas de flujo | Hecho |
| Cliente Angular: login, listado con filtros, cambio de estado (no para VIEWER), dashboard con barras e importación (solo ADMIN) | Hecho. Faltan la pantalla de detalle y los formularios |
| Wireframes de la app móvil | Borrador en PNG. Falta el prototipo en Figma |
| Proveedores TIC, comentarios, auditoría e informe con ProcessBuilder | Pendiente para la fase final |
| App Android | Pendiente |

## 2. Stack, versiones e infraestructura

| Ámbito | Detalle |
|---|---|
| Lenguaje | Java 25 LTS (Eclipse Temurin 25.0.5) |
| Dependencias | Maven 3.10.1 a través del Maven Wrapper, así que no hay que instalar Maven |
| Framework | Spring Boot 4.1.2 con Web MVC, Security, Data JPA (Hibernate) y Validation |
| Autenticación | Token opaco propio guardado en memoria, con caducidad de 8 horas, enviado como Bearer. No usamos JWT |
| Base de datos | H2 2.4.240 en fichero para desarrollo. El driver de PostgreSQL 42.7.14 está incluido y `database/schema.sql` está escrito para PostgreSQL |
| Scripts SQL | `database/schema.sql` y `database/data.sql`. Los cargamos en H2 en modo PostgreSQL y salen 22 vulnerabilidades y 28 relaciones con activos |
| Despliegue | En local, con Tomcat embebido en el puerto 8080 y HTTPS |
| Certificado | Autofirmado, creado con `keytool` (PKCS12, RSA 2048, 365 días) con `backend/scripts/generate-cert.ps1`. No se sube al repositorio |
| Cliente web | Angular 22 (TypeScript 6) con Node.js 24 y `ng serve` |
| Cliente móvil | Android, pendiente |
| Pruebas | JUnit 5 y Spring Boot Test (12 pruebas), Postman 2.1 y Newman 6.2.3 |

## 3. Arquitectura y datos

### 3.1. Capas

El código del backend está separado así:

- `web/`: controladores REST. Reciben la petición, validan los datos y devuelven el código HTTP.
- `service/` e `imports/`: reglas de negocio, como la coherencia CVSS y la importación.
- `repository/`: repositorios JPA con consultas JPQL.
- `model/`: entidades (`AppUser`, `Asset`, `Vulnerability`) y enumerados.
- `security/`: filtro del token, reglas por rol, BCrypt y CORS.
- `application.properties`: base de datos, SSL, rutas de los ficheros de datos y contraseñas de desarrollo.

Una cosa que nos queda: ahora los controladores devuelven las entidades directamente y habría que pasar a DTOs.

### 3.2. Modelo entidad-relación

![Diagrama ER](../er-diagram.png)

Una vulnerabilidad puede afectar a varios activos y un activo puede tener varias vulnerabilidades, por eso hay una tabla intermedia, `vulnerability_asset`. El identificador de la vulnerabilidad es único. En el script SQL hemos puesto restricciones `CHECK` para el estado, la severidad y para que el vector empiece por la versión declarada. Las tablas `vulnerability_comment`, `audit_log` e `ict_provider` salen en el diagrama marcadas como pendientes.

### 3.3. Importación JSON

El servicio revisa todos los registros antes de guardar ninguno y va anotando los errores. Si encuentra alguno, no guarda nada y devuelve un informe con la posición y el motivo de cada fallo. Si no hay errores, guarda todo en una sola transacción (`@Transactional`), de modo que la base de datos nunca queda a medias.

Para la demostración hay dos ficheros. `data/vulnerabilities.json` tiene 22 registros correctos. `data/vulnerabilities-invalid.json` tiene tres errores puestos a propósito: una severidad que no corresponde a la puntuación, un vector de otra versión y un activo que no existe. `ImportServiceTest` comprueba que el primero se importa y que el segundo deja la base de datos vacía.

### 3.4. Consultas

`GET /api/vulnerabilities` acepta `severity`, `status`, `assetId`, `responsible`, `minScore` y `maxScore`, todos opcionales y combinables. Se resuelve con una sola consulta JPQL, ordenada de mayor a menor puntuación.

## 4. Concurrencia y seguridad

### 4.1. Recursos compartidos

| Recurso | Qué podría fallar | Qué usamos |
|---|---|---|
| Estado de una vulnerabilidad | Dos analistas guardan a la vez y el segundo pisa al primero | Bloqueo optimista con `@Version`. El segundo recibe un 409 |
| Mapa de tareas de importación | Lo escribe el hilo de trabajo y lo leen las peticiones HTTP | `ConcurrentHashMap` |
| Contador de importaciones | Se pierden incrementos | `AtomicInteger` |
| Escritura de las importaciones | Dos importaciones a la vez dan errores de duplicados que despistan | `ReentrantLock`, de modo que solo entra una |

La importación corre en un `ExecutorService` de dos hilos. La petición responde enseguida con un 202 y un `jobId`, y el estado se consulta con `GET /api/import/{jobId}`. Si el hilo falla, el error se escribe en el log y también sale en el informe.

Sin sincronización pasaría esto: los dos analistas leen la versión 0, el primero guarda, y el segundo guardaría encima sin enterarse de que el registro ya había cambiado. Con `@Version`, el guardado del segundo falla porque la versión ya es la 1.

`ConcurrencyTest` lo demuestra. Dos hilos leen el mismo registro, esperan en un `CyclicBarrier` y guardan a la vez. Gana uno solo y la versión final es 1. Otra prueba lanza dos importaciones idénticas a la vez y comprueba que solo una tiene éxito y que el contador marca 2.

### 4.2. Seguridad

- HTTPS: el servidor arranca con un certificado autofirmado. La ruta y la clave se pueden cambiar con variables de entorno (`.env.example`) y el fichero `.p12` está en `.gitignore`.
- Contraseñas: BCrypt con sal. Las de las cuentas de prueba son inventadas y solo están en la configuración de desarrollo.
- Roles: los comprueba el servidor y no se fía de lo que diga el cliente.

| Acción | ADMIN | ANALYST | VIEWER |
|---|---|---|---|
| Consultar activos, vulnerabilidades y dashboard | Sí | Sí | Sí |
| Crear activos y vulnerabilidades, cambiar estado | Sí | Sí | 403 |
| Importar JSON | Sí | 403 | 403 |
| Sin token | 401 | 401 | 401 |

Además se validan las longitudes, los campos obligatorios, el rango de la puntuación y la coherencia CVSS. Aún nos faltan el modelo de amenazas, un cierre de sesión que invalide el token y que los proveedores sean solo para ADMIN (módulo de SGE).

## 5. Casos de uso y diagramas de flujo

<!--INCLUDE use-cases.md-->

## 6. Pruebas

Con `./mvnw test` se ejecutan 12 pruebas: validación CVSS (5), importación (3), concurrencia (2), dashboard (1) y arranque de la aplicación (1). Todas pasan.

La colección de Postman está en `backend/tests/VulnFollowUp.postman_collection.json`, con su entorno `VulnFollowUp.local.postman_environment.json`. Prueba el login con los tres roles, el alta y el filtrado, los rechazos 401, 403 y 400, y la importación con el fichero bueno y con el que tiene errores. La pasamos con Newman sobre HTTPS y salieron 22 peticiones y 24 comprobaciones sin ningún fallo.

## 6.1. UI/UX

Los wireframes de la app móvil están en `docs/ui/`: login, listado con filtros y detalle con cambio de estado. Son un borrador en PNG. El prototipo navegable en Figma todavía está por hacer.

| Pantalla | Endpoint |
|---|---|
| Login | `POST /api/auth/login` |
| Listado con filtros | `GET /api/vulnerabilities?severity=&status=` |
| Detalle y cambio de estado | `GET /api/vulnerabilities/{id}` y `PATCH /api/vulnerabilities/{id}/status` |

![Login](../ui/wireframe-01-login.png) ![Listado](../ui/wireframe-02-list.png) ![Detalle](../ui/wireframe-03-detail.png)

## 7. Módulos transversales

| Módulo | Entregable | Estado |
|---|---|---|
| Inglés Profesional y Ampliación | README, glosario y executive summary | El README en inglés está hecho. Lo demás, pendiente |
| IPE II | Guion y vídeo de demostración | Pendiente |
| Digitalización | Lean Canvas, DAFO, presupuesto e informe | Pendiente |
| Sostenibilidad | Informe y decálogo | Pendiente. Medida prevista: paginar los listados |

## 8. Reparto del trabajo

Pendiente de rellenar con lo que ha hecho cada uno, Andres Fernandez y Alvaro Esteban. El historial de commits del repositorio sirve como registro.

## 9. Declaración de uso de inteligencia artificial

El equipo ha utilizado una herramienta de IA generativa (Claude, de Anthropic) como apoyo en la generación de borradores de código, pruebas y documentación. El equipo ha revisado, ejecutado y probado el resultado y es responsable de él. El proyecto no incluye funciones de IA en su producto base.
