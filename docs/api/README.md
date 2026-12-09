# VulnFollowUp API

Base URL: `http://localhost:8080`. All endpoints except login require the header `Authorization: Bearer <token>`.

## POST /api/auth/login

Request:

```json
{ "username": "analyst", "password": "<dev password>" }
```

Response `200`:

```json
{ "token": "…", "username": "analyst", "role": "ANALYST" }
```

`401` if the credentials are wrong.

## GET /api/assets

Any role. Returns the list of assets.

## POST /api/assets

ANALYST or ADMIN. Body: `name`, `type`, `owner`, `environment`. Returns `201`.

## GET /api/vulnerabilities?severity=CRITICAL&status=OPEN

Any role. Both filters are optional. Ordered by score, highest first.

## GET /api/vulnerabilities/{id}

Any role. Full detail including CVSS data and affected assets.

## POST /api/vulnerabilities

ANALYST or ADMIN. The new vulnerability starts as `OPEN`.

```json
{
  "identifier": "VFU-0001",
  "title": "Remote code execution",
  "description": "synthetic",
  "cvssVersion": "3.1",
  "cvssVector": "CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:H",
  "cvssScore": 9.8,
  "severity": "CRITICAL",
  "assetIds": [1]
}
```

`400` if version, vector, score and severity are not coherent (for example version `4.0` with a `CVSS:3.1` vector, or severity `LOW` with score `9.8`). `409` if the identifier already exists.

## PATCH /api/vulnerabilities/{id}/status

ANALYST or ADMIN. Body: `{ "status": "PENDING_REMEDIATION" }`. Allowed values: `OPEN`, `PENDING_REMEDIATION`, `RESOLVED`, `CLOSED`.

## Pending

`POST /api/vulnerabilities/{id}/assessment`, `GET /api/dashboard/summary`, `/api/providers`, importer endpoint and report endpoint.

## Combined filters

`GET /api/vulnerabilities` accepts, all optional and combinable: `severity`, `status`, `assetId`, `responsible`, `minScore`, `maxScore`.

## JSON import (ADMIN only)

| Method and path | Description |
|---|---|
| `POST /api/import/vulnerabilities` | Body: JSON array (see `data/vulnerabilities.json`). Returns `202` and `{ "jobId": "..." }`. Runs in the background. |
| `GET /api/import/{jobId}` | Job state (`RUNNING`, `DONE`, `FAILED`) and report: `total`, `imported`, `rolledBack`, `errors[]`. |

If any record is invalid nothing is saved (`rolledBack: true`) and `errors` lists the position, identifier and reason of every problem.

## Status codes

`400` invalid data · `401` missing or invalid token · `403` role not allowed · `404` not found · `409` duplicate identifier or concurrent modification.
