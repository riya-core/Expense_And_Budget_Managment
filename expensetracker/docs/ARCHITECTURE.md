# Architecture

## Layered design

```text
HTTP Client
    |
Controllers
    |
Services
    |
Repositories
    |
MySQL

Scheduled Task ---> Budget/Alert Services
```

## Layers
- **Controllers:** accept HTTP requests, invoke services, and build responses. Known areas: `/api/budgets`, `/api/alerts`, `/api/summary`, `/api/reports/monthly`.
- **Services:** contain business logic. Known services include `BudgetService`, `BudgetAlertService`, `AlertService`, `AnalyticsService`, `ReportService`, and `NotificationService`.
- **Repositories:** persist and query data using Spring Data JPA/custom queries. Financial queries must be scoped to the authenticated user's ID.
- **Entities/DTOs:** entities represent persisted data; DTOs define request/response contracts. Avoid returning persistence entities directly from controllers.
- **Current user utility:** `CurrentUser` resolves the authenticated user through Spring Security's `SecurityContextHolder`.

## Budget alert flow

```text
Expense saved
   -> Budget alert check
   -> Find matching user's budget (category/month/year)
   -> Calculate utilization
      -> <80%: OK/no alert
      -> 80% to <100%: WARNING
      -> >=100%: EXCEEDED
```

The alert service should prevent duplicate alerts for the same budget and alert type.

## Analytics flow
Authenticated request -> SummaryController -> AnalyticsService -> transaction analytics repository -> user-scoped aggregates -> response DTO.

Trend output is oldest-first and fills months without activity with zero values. Default length is six months; maximum is 24.

## Report flow
GET `/api/reports/monthly` -> ReportController -> ReportService -> analytics/repository data -> PDF/XLSX/CSV generation -> byte response with MIME type and filename.

## Database lifecycle
Flyway applies versioned SQL migrations. Hibernate uses `ddl-auto: validate` to check entity/schema compatibility rather than creating or dropping the schema.

## Pending integration boundary
When the authoritative team transaction service is available, invoke the budget alert check after successful transaction creation and update. Do not attach the same hook to deletion without explicitly designing downward-utilization/alert behavior.
