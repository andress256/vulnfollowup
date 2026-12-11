# VulnFollowUp

Platform to manage and prioritise vulnerabilities, built for the 2nd-year DAM intermodular project (2026-2027).
It is a defensive management tool: it never scans networks or exploits anything. All data is synthetic or comes from documented public records.

> Status: work in progress (60-70 % follow-up milestone). See the roadmap at the end.

## Authors

- Andres Fernandez
- Alvaro Esteban

## Architecture

```
Angular client (desktop-client)  ──HTTPS/JSON──►  VulnFollowUp API (backend)  ──JPA + JDBC──►  Database
Android app (android-app)        ──HTTPS/JSON──►            (Spring Boot)
```

| Folder | Content | Status |
|---|---|---|
| `backend/` | Spring Boot REST API, security, persistence, tests, Postman collection | done for this milestone |
| `desktop-client/` | Angular SPA: login, list, status change, dashboard, ADMIN import | in progress |
| `android-app/` | Android client | not started |
| `database/` | SQL schema, initial data and [ER diagram](docs/er-diagram.png) | done for this milestone |
| `data/` | Initial JSON files (assets, 22 vulnerabilities, and an invalid file to demo the rollback) | done for this milestone |
| `docs/` | API, [use cases](docs/use-cases.md), [project report](docs/memoria/Memoria_VulnFollowUp_hito60-70.pdf), wireframes, business documents | in progress |

## Requirements

- JDK 25 (Temurin recommended)
- Node.js 20+ (for the client)

Maven is not needed: the project ships the Maven wrapper.

## Run the backend (HTTPS)

1. Generate the local self-signed certificate (once; it needs `keytool`, which ships with the JDK):

```powershell
cd backend
.\scripts\generate-cert.ps1
```

2. Create the local secrets file (first time only). Passwords are not stored in `application.properties`:
   they come from environment variables or from `backend/.env`, which is ignored by Git.

```powershell
Copy-Item .env.example .env
```

3. Start the server:

```powershell
.\mvnw.cmd spring-boot:run
```

The API listens on `https://localhost:8080`. The certificate is self-signed, so clients must accept it
(`curl -k`, or disable SSL verification in Postman). If a variable from `.env.example` is missing, the
server stops at start-up with `Could not resolve placeholder 'VULNFOLLOWUP_...'`. Neither the certificate
nor `.env` is ever committed.

## Run the web client

With the backend running, open `https://localhost:8080` once in your browser and accept the self-signed
certificate. Then, in another terminal:

```powershell
cd desktop-client
npm install
npm start
```

Open `http://localhost:4200` and log in with one of the test users below. `ADMIN` also sees an *Import* page
to upload `data/vulnerabilities.json` (22 records) or `data/vulnerabilities-invalid.json` (3 errors, nothing is saved).
The backend URL is set in `desktop-client/src/environments/environment.ts`.

## Database

A local H2 file database is created in `backend/data/` on first start (no installation needed).
Reproducible SQL scripts for PostgreSQL are in `database/`:

- `database/schema.sql`: tables and constraints
- `database/data.sql`: initial assets and 22 synthetic vulnerabilities

The test users are created by the application at first start (BCrypt hashes), not by the SQL script.

Data access uses Spring Data JPA repositories (`backend/.../repository`) and, for the dashboard
aggregations, a DAO written with plain JDBC (`backend/.../dao/JdbcDashboardDao.java`).

The backend is layered: controllers (`web/`) only handle HTTP, business rules live in services (`service/`)
and the API answers with DTOs (`dto/`), never with JPA entities.

## Run the tests

```powershell
cd backend
.\mvnw.cmd test
```

14 automated tests: CVSS validation, the JDBC DAO, JSON import (valid file and file with errors with full rollback) and
concurrency (lost update prevention, concurrent imports).

### Postman

Import `backend/tests/VulnFollowUp.postman_collection.json` and `backend/tests/VulnFollowUp.local.postman_environment.json`
(turn off "SSL certificate verification" in Postman settings), start the backend and run the collection.
It covers login with the three roles, creating and filtering assets and vulnerabilities, the JSON import
(valid and invalid file) and the rejection of unauthorised requests and invalid data. From the command line:

```powershell
npx newman run backend/tests/VulnFollowUp.postman_collection.json -e backend/tests/VulnFollowUp.local.postman_environment.json --insecure
```

## Test users

Created on first start (synthetic development accounts; their passwords are the `VULNFOLLOWUP_*_PASSWORD`
values of `backend/.env`, see `backend/.env.example`):

| User | Role | Can do |
|---|---|---|
| `admin` | ADMIN | everything |
| `analyst` | ANALYST | create and edit assets and vulnerabilities, change status |
| `viewer` | VIEWER | read-only |

## API (initial)

See [docs/api/README.md](docs/api/README.md).

## UI/UX Design & Prototypes

Static wireframes of the main mobile screens (login, list with filters, detail) are in [docs/ui](docs/ui).
Figma prototype (public, view-only): https://www.figma.com/design/lvt04Ym4x4SiJHGqEV8287/VulnFollowUp---Wireframes
It links the three screens in order: Login → List → Detail.

## Roadmap

- [x] Project structure and Spring Boot backend skeleton
- [x] Token login with three roles, enforced in the backend
- [x] Assets and vulnerabilities (create, list, detail, status change)
- [x] CVSS version / vector / score / severity coherence check, with tests
- [x] JSON import with transaction and error report (22 records, background job)
- [x] Combined filters
- [x] Dashboard summary
- [ ] Pagination
- [x] Concurrency: optimistic locking, executor, lock, tests
- [ ] External process (ProcessBuilder) for reports
- [ ] ICT providers module (DORA)
- [x] Angular client: login, list with filters, status change, dashboard, ADMIN import page
- [ ] Angular client: detail page and create/edit forms
- [ ] Android app
- [ ] Optional: AI-assisted triage (behind an interface, not part of the base scope)
