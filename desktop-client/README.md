# VulnFollowUp - desktop client

Angular client for the VulnFollowUp backend. Work in progress.

## Current features

- Login page
- Vulnerabilities list with severity and status filters

Not done yet: detail page, dashboard, create/edit forms, i18n, packaging (Docker/Electron).

## Run

The backend (Spring Boot) must be running on http://localhost:8080.
The URL is set in `src/environments/environment.ts`.

```
npm install
npm start
```

Then open http://localhost:4200.

## Build

```
npm run build
```