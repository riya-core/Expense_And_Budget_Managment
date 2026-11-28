# Expense & Budget Management System

A Java Spring Boot application for personal expense and budget management, budget alerts, financial analytics, and monthly report exports.

> This describes the current standalone development implementation. Team integration, production authentication/deployment, and GitHub workflow are separate future tasks.

## Features
- Monthly category budgets with utilization and status.
- Budget WARNING and EXCEEDED alerts.
- Alert listing, unread count, and read-state updates.
- Monthly and category analytics.
- Chronological multi-month trends with zero-filled months.
- PDF, XLSX, and CSV monthly report exports.
- Scheduled budget rechecking.
- Authenticated-user data scoping.

## Technology
Java; Spring Boot 3.5.16; Maven; Spring Data JPA/Hibernate; MySQL; Flyway; Spring Security; Jakarta Validation; JUnit 5; Mockito; JaCoCo.

Use `pom.xml` as the definitive dependency/version record.

## Project location
`D:\College\THAPAR\SEM 5\Enterprise Web Application\person2-phases\expensetracker`

## Quick start
1. Install a compatible JDK, Maven, and MySQL.
2. Create database `expense_db`.
3. Set `DB_URL`, `DB_USER`, and `DB_PASSWORD`.
4. Run `mvn clean test`.
5. Run `mvn spring-boot:run`.
6. Use the local development demo credentials configured by the seeder/security setup. Never use demo credentials in production.

See [Setup Guide](docs/SETUP_GUIDE.md).

## API overview

| Feature | Endpoint |
|---|---|
| Budgets | `/api/budgets` |
| Alerts | `/api/alerts` |
| Unread alert count | `/api/alerts/unread-count` |
| Monthly summary | `/api/summary/monthly` |
| Category summary | `/api/summary/by-category` |
| Trend | `/api/summary/trend` |
| Monthly report | `/api/reports/monthly` |

See [API Documentation](docs/API_DOCUMENTATION.md).

## Documentation
- [Project Overview](docs/PROJECT_OVERVIEW.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Setup Guide](docs/SETUP_GUIDE.md)
- [API Documentation](docs/API_DOCUMENTATION.md)
- [Database Schema](docs/DATABASE_SCHEMA.md)
- [Module Documentation](docs/MODULE_DOCUMENTATION.md)
- [Testing](docs/TESTING.md)
- [Security](docs/SECURITY.md)
- [Configuration](docs/CONFIGURATION.md)

## Latest reported verification snapshot
44 automated tests passed; JaCoCo reported approximately 72% instruction coverage and 52% branch coverage; manual API checks were reported complete for budgets, alerts, analytics, and reports. Regenerate these results before formal submission.

## Current limitations
- Standalone development configuration uses demo authentication/data and stand-ins for shared User, Category, and Transaction functionality.
- The actual team transaction service still needs the budget-alert hook after transaction creation/update.
- Production authentication, HTTPS, production secrets, deployment hardening, and multi-user authorization testing remain to be completed.
- Exact DB columns and constraints must be documented from the actual Flyway SQL and entity mappings.
- GitHub setup is deferred.
