# API Documentation

Base URL: `http://localhost:8080`

The routes below reflect the established API contracts. Confirm exact JSON property names and response bodies against current controllers and DTOs before publishing an external API specification.

## Authentication
The standalone setup uses HTTP Basic authentication. Protected requests require an `Authorization: Basic ...` header. Demo credentials are local-development only.

## Budgets
Base path: `/api/budgets`

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/budgets` | List authenticated user's budgets |
| POST | `/api/budgets` | Create budget |
| GET | `/api/budgets/{id}` | Retrieve budget |
| PUT | `/api/budgets/{id}` | Update budget |
| DELETE | `/api/budgets/{id}` | Delete budget |

Confirm the exact supported methods in `BudgetController.java`. Budgets are associated with a category, month, year, and positive monetary limit. The category must be an expense category. Duplicate user/category/month/year budgets are rejected.

Status thresholds: `OK` below 80%; `WARNING` from 80% to below 100%; `EXCEEDED` at or above 100%.

## Alerts

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/alerts` | List user's alerts |
| GET | `/api/alerts/unread-count` | Return unread count |
| PUT | `/api/alerts/{id}/read` | Mark one alert read |
| PUT | `/api/alerts/read-all` | Mark applicable alerts read |

Alert generation is based on budget utilization. Duplicate alerts for the same budget/type should be prevented.

## Analytics

Monthly summary:
```http
GET /api/summary/monthly?month=10&year=2026
```

Category summary:
```http
GET /api/summary/by-category?month=10&year=2026&type=EXPENSE
```

Trend:
```http
GET /api/summary/trend?months=6
```

Trend defaults to six months, has a maximum of 24, is chronological, and fills months without activity with zero-valued points.

## Monthly reports

```http
GET /api/reports/monthly?month=10&year=2026&format=pdf
```

| Parameter | Required | Meaning |
|---|---|---|
| `month` | No | 1–12; defaults to current month |
| `year` | No | Defaults to current year |
| `format` | No | `pdf`, `xlsx`, or `csv`; defaults to `pdf` |

The endpoint returns file bytes with a content type and attachment filename.

## Common status expectations
- `200`: successful request.
- `201`: creation, if returned by the controller.
- `400`: invalid input or unsupported report format.
- `401`: missing/invalid authentication.
- `404`: requested resource not found.
- `409`: duplicate budget conflict, where implemented.

## Example PowerShell request
```powershell
$pair = "demo@demo.com:demo123"
$bytes = [System.Text.Encoding]::ASCII.GetBytes($pair)
$token = [Convert]::ToBase64String($bytes)
$headers = @{ Authorization = "Basic $token" }
Invoke-RestMethod -Uri "http://localhost:8080/api/summary/monthly?month=10&year=2026" -Headers $headers
```

## Contract finalization
Compare `BudgetController.java` and budget DTOs, `AlertController.java` and alert DTOs, `SummaryController.java` and analytics DTOs, and `ReportController.java`/`ReportService.Report` before submission. Confirm optional parameters, response fields, and status codes.
