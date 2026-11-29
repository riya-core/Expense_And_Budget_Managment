# Expense & Budget Management System

**Website name: Expense Tracker.** A web app for recording income and expenses, setting monthly budgets per category, getting alerts when spending nears or passes a limit, and downloading monthly reports.

## Features

- Register and log in (JWT-based login)
- Income and expense transactions with search, filters, pagination and a calendar view
- 13 default categories, plus your own
- Monthly budgets per expense category with live progress: **OK** (under 80%), **WARNING** (80% to under 100%), **EXCEEDED** (100% or more)
- Alerts bell in the header: unread badge, alert list, "mark all read"
- Dashboard with income, expense and balance cards, a category donut and a trend chart
- Reports page with period tabs (1, 3, 6, 12 months) and monthly report downloads in **PDF, Excel and CSV**
- A daily scheduled budget check at 08:00 (configurable)
- Optional email alerts (off by default)

## Tech stack

| Area | Technology |
|---|---|
| Backend | Java 17, Spring Boot 3.3.5, Spring Security (JWT), Spring Data JPA |
| Database | MySQL 8 (Docker), H2 in-memory (local development), Flyway migrations |
| Frontend | Thymeleaf page templates, HTML, CSS, vanilla JavaScript |
| Reports | OpenPDF, Apache POI (Excel), OpenCSV |
| API docs | springdoc OpenAPI (Swagger UI) |
| DevOps | Docker, Docker Compose |

## Run it with Docker (recommended: no Java or MySQL needed)

Requirement: Docker Desktop, running.

```powershell
copy .env.example .env
```

Open `.env` and set your own values (letters and digits only for the passwords):

```
DB_ROOT_PASSWORD=your_root_password
DB_PASSWORD=your_db_password
JWT_SECRET=a_random_string_of_at_least_32_characters
APP_PROFILE=prod
```

Then start everything:

```powershell
docker compose up --build
```

The first build takes a few minutes. When the app log shows `Started ExpenseTrackerApplication`, open **http://localhost:8080/login**.

- Stop: press Ctrl+C, then `docker compose down`. Your data stays in the `db_data` volume.
- Start again later: `docker compose up`.
- Wipe the database: `docker compose down -v`.
- `.env` is ignored by git. Never commit it.

## Run it without Docker (developers)

Requirements: Java 17 and Maven.

```powershell
cd expense-tracker
mvn spring-boot:run "-Dspring-boot.run.profiles=dev,h2"
```

Open **http://localhost:8080/login**. This uses an in-memory H2 database, so all data is reset every time the app stops. The `dev` profile supplies the JWT secret.

## Environment variables

| Variable | Purpose |
|---|---|
| `DB_ROOT_PASSWORD` | MySQL root password (Docker) |
| `DB_PASSWORD` | Password of the app's MySQL user (Docker) |
| `JWT_SECRET` | Secret used to sign login tokens. Never commit it |
| `APP_PROFILE` | `prod` (default in Docker) or `dev` (enables Swagger) |
| `MAIL_ENABLED` | `false` by default. Set to `true` (with mail settings) to email alerts |
| `app.alerts.cron` | Schedule of the daily budget check. Default `0 0 8 * * *` |

## API documentation (Swagger)

Swagger UI is an automatic web page that lists every API endpoint and lets you try it in the browser. It is on in the `dev` profile only:

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON (for Postman): http://localhost:8080/v3/api-docs

In Docker, set `APP_PROFILE=dev` in `.env` to turn it on.

## API overview

All endpoints except register and login need the header `Authorization: Bearer <token>`.

| Area | Endpoints |
|---|---|
| Auth | `POST /api/auth/register`, `POST /api/auth/login` |
| Categories | `GET/POST /api/categories`, `PUT/DELETE /api/categories/{id}` |
| Transactions | `GET/POST /api/transactions`, `PUT/DELETE /api/transactions/{id}` (paged, with search and filters) |
| Budgets | `GET/POST /api/budgets`, `GET/PUT/DELETE /api/budgets/{id}` |
| Alerts | `GET /api/alerts`, `GET /api/alerts/unread-count`, `PUT /api/alerts/{id}/read`, `PUT /api/alerts/read-all` |
| Summary | `GET /api/summary/monthly`, `/by-category`, `/trend` |
| Reports | `GET /api/reports/monthly?month=&year=&format=pdf\|xlsx\|csv` |

Budget `status` and `percentUsed` are always calculated by the backend. The frontend only displays them. Errors use one JSON shape with `message` and, for validation errors, `fieldErrors`. The full contract is in [docs/TEAM_CONTRACT.md](docs/TEAM_CONTRACT.md).

## Project structure

```
expense-tracker/         Spring Boot project (pom.xml, Dockerfile)
  src/main/java/         controllers, services, repositories, entities, security
  src/main/resources/
    templates/           Thymeleaf pages (login, register, dashboard, transactions, budgets, reports)
    static/              CSS and JavaScript for each page
    db/migration/        Flyway SQL scripts
  scripts/smoke-test.ps1 API smoke test
docker-compose.yml       App + MySQL 8
docs/                    Team contract and test plan
```

## Tests

```powershell
cd expense-tracker
mvn -q test
```

With the app running, the API smoke test is `expense-tracker\scripts\smoke-test.ps1`. The manual test plan is in `docs/TEST_PLAN.md`.

## Team

| Member | Role |
|---|---|
| **Riya** | Backend core: authentication (JWT), categories, transactions, search, rate limiting, Swagger, tests |
| **Adhya Razdan** | Budgets, alerts, analytics (summaries) and reports |
| **Gurleen Kaur** | Database (Flyway), frontend pages, Docker and DevOps, integration, documentation |

## Known limitations

- Automated tests cover authentication, categories and transactions. Budgets, alerts, summaries and reports were tested manually and through the API smoke test, but have no automated tests yet.
- Email alerts are off by default and need mail settings to work.
- Swagger is disabled in the `prod` profile.
