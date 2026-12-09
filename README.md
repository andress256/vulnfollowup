# VulnFollowUp

Platform to manage and prioritise vulnerabilities, built for the 2nd-year DAM intermodular project (2026-2027).
It is a defensive management tool: it never scans networks or exploits anything. All data is synthetic or comes from documented public records.

> Status: work in progress (initial milestone). See the roadmap at the end.

## Authors

- Andres Fernandez
- Alvaro Esteban

## Architecture

```
Angular client (desktop-client)  ──HTTP/JSON──►  VulnFollowUp API (backend)  ──JPA──►  Database
Android app (android-app)        ──HTTP/JSON──►            (Spring Boot)
```

| Folder | Content | Status |
|---|---|---|
| `backend/` | Spring Boot REST API, security, persistence | in progress |
| `desktop-client/` | Angular SPA for ADMIN and ANALYST | skeleton |
| `android-app/` | Android client | not started |
| `database/` | SQL schema, initial data and [ER diagram](docs/er-diagram.png) | done for this milestone |
| `data/` | Initial JSON files (assets, vulnerabilities) | in progress |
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

2. Start the server:

```powershell
.\mvnw.cmd spring-boot:run
```

The API listens on `https://localhost:8080`. The certificate is self-signed, so clients must accept it
(`curl -k`, or disable SSL verification in Postman). The keystore password and path can be overridden
with environment variables: see `backend/.env.example`. The certificate is never committed.

## Database

A local H2 file database is created in `backend/data/` on first start (no installation needed).
Reproducible SQL scripts for PostgreSQL are in `database/`:

- `database/schema.sql`: tables and constraints
- `database/data.sql`: initial assets and 22 synthetic vulnerabilities

The test users are created by the application at first start (BCrypt hashes), not by the SQL script.

## Run the tests

```powershell
cd backend
.\mvnw.cmd test
```

12 automated tests: CVSS validation, JSON import (valid file and file with errors with full rollback) and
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

Created on first start (synthetic development accounts; their passwords are defined in `backend/src/main/resources/application.properties`):

| User | Role | Can do |
|---|---|---|
| `admin` | ADMIN | everything |
| `analyst` | ANALYST | create and edit assets and vulnerabilities, change status |
| `viewer` | VIEWER | read-only |

## API (initial)

See [docs/api/README.md](docs/api/README.md).

## UI/UX Design & Prototypes

Static wireframes of the main mobile screens (login, list with filters, detail) are in [docs/ui](docs/ui).
Figma prototype: *link pending (to be added before the final delivery)*.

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
