# VulnFollowUp

Platform to manage and prioritise vulnerabilities, built for the 2nd-year DAM intermodular project (2026-2027).
It is a **defensive management tool**: it never scans networks or exploits anything. All data is synthetic or comes from documented public records.

> **Status: work in progress (initial milestone).** See the roadmap at the end.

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
| `database/` | SQL schema | in progress |
| `data/` | Initial JSON files (assets, vulnerabilities) | in progress |
| `docs/` | API, glossary, business and sustainability documents | in progress |

## Requirements

- JDK 25 (Temurin recommended)
- Node.js 20+ (for the client)

Maven is not needed: the project ships the Maven wrapper. Step-by-step setup (Spanish): [docs/setup-guide.docx](docs/setup-guide.docx).

## Run the backend

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

The API listens on `http://localhost:8080`. A local H2 file database is created in `backend/data/` on first start.
Run the tests with `.\mvnw.cmd test`.

## Test users

Created on first start (synthetic development accounts; their passwords are defined in `backend/src/main/resources/application.properties`):

| User | Role | Can do |
|---|---|---|
| `admin` | ADMIN | everything |
| `analyst` | ANALYST | create and edit assets and vulnerabilities, change status |
| `viewer` | VIEWER | read-only |

## API (initial)

See [docs/api/README.md](docs/api/README.md).

## Roadmap

- [x] Project structure and Spring Boot backend skeleton
- [x] Token login with three roles, enforced in the backend
- [x] Assets and vulnerabilities (create, list, detail, status change)
- [x] CVSS version / vector / score / severity coherence check, with tests
- [ ] JSON import with transaction and error report
- [ ] Combined filters, dashboard summary, pagination
- [ ] Concurrency test (lost update) and external process for reports
- [ ] ICT providers module (DORA)
- [ ] Angular client: login, list, detail, dashboard
- [ ] Android app
- [ ] Optional: AI-assisted triage (behind an interface, not part of the base scope)
