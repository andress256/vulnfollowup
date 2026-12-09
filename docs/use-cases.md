# Casos de uso y diagramas de flujo

Catálogo de los casos de uso implementados en el hito 60-70 %. Todas las validaciones se hacen en el servidor.

## CU1. Autenticación

- **Actor:** ADMIN, ANALYST, VIEWER.
- **Precondición:** el usuario existe (creado en el primer arranque por `DataInitializer`).
- **Flujo principal:** envía usuario y contraseña a `POST /api/auth/login`; el servidor compara con el hash BCrypt y devuelve un token opaco y el rol; el cliente lo envía como `Authorization: Bearer`.
- **Flujos alternativos:** credenciales incorrectas → 401; petición sin token a cualquier ruta protegida → 401; token caducado (8 h) → 401.
- **Postcondición:** el servidor conoce el rol del token y lo comprueba en cada petición.

```mermaid
flowchart TD
  A[POST /api/auth/login] --> B{Body valido?}
  B -- no --> E1[400 Bad Request]
  B -- si --> C{Usuario existe y BCrypt coincide?}
  C -- no --> E2[401 Unauthorized]
  C -- si --> D[Crear token 8 h en TokenService]
  D --> F[200 token + rol]
```

## CU2. Gestión de activos

- **Actor:** ANALYST (alta) y todos los roles (consulta).
- **Precondición:** sesión iniciada.
- **Flujo principal:** el ANALYST envía nombre, tipo, responsable y entorno a `POST /api/assets`; se valida y se guarda; `GET /api/assets` lista los activos.
- **Alternativos:** VIEWER intenta crear → 403; datos vacíos o demasiado largos → 400.
- **Postcondición:** el activo queda disponible para asociarlo a vulnerabilidades.

```mermaid
flowchart TD
  A[POST /api/assets] --> B{Token valido?}
  B -- no --> E1[401]
  B -- si --> C{Rol ADMIN o ANALYST?}
  C -- no --> E2[403 Forbidden]
  C -- si --> D{Campos validos?}
  D -- no --> E3[400 con el campo erroneo]
  D -- si --> F[Guardar activo]
  F --> G[201 Created]
```

## CU3. Ciclo de vida de una vulnerabilidad

- **Actor:** ANALYST (escritura), VIEWER (lectura).
- **Precondición:** existe al menos un activo.
- **Flujo principal:** `POST /api/vulnerabilities` con identificador, título, activos, versión CVSS, vector, puntuación y severidad; el servidor valida la coherencia CVSS y la guarda como OPEN. `PATCH /api/vulnerabilities/{id}/status` cambia el estado (OPEN, PENDING_REMEDIATION, RESOLVED, CLOSED). `GET /api/vulnerabilities` filtra por severidad, estado, activo, responsable y rango de puntuación.
- **Alternativos:** versión 4.0 con vector `CVSS:3.1/...` → 400; severidad que no corresponde a la puntuación → 400; identificador repetido → 409; activo inexistente → 400; dos usuarios modifican a la vez el mismo registro → el segundo recibe 409.
- **Postcondición:** el registro conserva versión, vector, puntuación y severidad coherentes.

```mermaid
flowchart TD
  A[POST /api/vulnerabilities] --> B{Rol ADMIN o ANALYST?}
  B -- no --> E1[403]
  B -- si --> C{Campos validos?}
  C -- no --> E2[400]
  C -- si --> D{Version = prefijo del vector?}
  D -- no --> E3[400 vector incoherente]
  D -- si --> F{Severidad = escala de la puntuacion?}
  F -- no --> E4[400 severidad incoherente]
  F -- si --> G{Identificador libre?}
  G -- no --> E5[409 Conflict]
  G -- si --> H{Todos los activos existen?}
  H -- no --> E6[400]
  H -- si --> I[Guardar con estado OPEN]
  I --> J[201 Created]
```

```mermaid
flowchart TD
  A[PATCH /status] --> B{Rol ADMIN o ANALYST?}
  B -- no --> E1[403]
  B -- si --> C{Existe la vulnerabilidad?}
  C -- no --> E2[404]
  C -- si --> D[Leer registro con su version]
  D --> F[Guardar nuevo estado]
  F --> G{La version sigue igual?}
  G -- no --> E3[409 otro usuario lo modifico]
  G -- si --> H[Version + 1, 200 OK]
```

## CU4. Importación masiva JSON

- **Actor:** ADMIN.
- **Precondición:** los activos citados en el fichero existen.
- **Flujo principal:** `POST /api/import/vulnerabilities` con el array JSON (≥ 20 registros); el servidor responde 202 con un `jobId` y trabaja en segundo plano (`ExecutorService`). Se validan **todos** los registros y se acumulan los errores; si no hay ninguno se guardan en una única transacción. `GET /api/import/{jobId}` devuelve el estado y el informe.
- **Alternativos:** algún registro erróneo (severidad incoherente, vector que no corresponde a la versión, activo desconocido, identificador repetido en el fichero o ya existente) → rollback completo, 0 registros guardados e informe con la posición y el motivo de cada error; ANALYST o VIEWER → 403; fichero vacío → 400; error inesperado → job FAILED y registro en el log.
- **Postcondición:** o se importan todos los registros o ninguno.

```mermaid
flowchart TD
  A[POST /api/import/vulnerabilities] --> B{Rol ADMIN?}
  B -- no --> E1[403]
  B -- si --> C{Fichero con registros?}
  C -- no --> E2[400]
  C -- si --> D[Crear job y responder 202 con jobId]
  D --> W[Hilo del ExecutorService adquiere ReentrantLock]
  W --> V[Validar cada registro: campos, CVSS, activos, duplicados]
  V --> X{Lista de errores vacia?}
  X -- no --> R[Rollback: 0 guardados, informe con errores]
  X -- si --> S[saveAll en una transaccion]
  S --> OK[Informe: N importados]
  R --> P[GET /api/import/jobId devuelve el informe]
  OK --> P
```

## Reglas CVSS validadas

| Regla | Resultado si se incumple |
|---|---|
| Versión distinta de 3.1 o 4.0 | 400 |
| El vector no empieza por `CVSS:<versión>/` | 400 |
| Puntuación fuera de 0,0–10,0 | 400 |
| Severidad distinta de la que marca la escala (0 Ninguna, 0,1–3,9 Baja, 4,0–6,9 Media, 7,0–8,9 Alta, 9,0–10,0 Crítica) | 400 |
