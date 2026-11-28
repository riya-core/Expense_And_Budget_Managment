# Security Notes and Audit

## Authentication
Standalone development uses Spring Security HTTP Basic authentication and demo credentials configured by the local setup/seeder. Demo credentials are not for production. HTTP Basic must be used over TLS when credentials traverse a network.

## Current user resolution
`com.expensetracker.util.CurrentUser` reads authentication from `SecurityContextHolder`, obtains the principal name, and resolves the user through `UserRepository`. In this implementation, `CurrentUser.get()` and `CurrentUser.id()` are static. Tests should use Mockito `MockedStatic<CurrentUser>` when mocking these calls and close the static mock after each test.

## Authorization and data ownership
All reads/updates/deletes of financial records must be scoped to the authenticated user's ID. Verify:
- Budget listing, reading, updating, and deleting.
- Alert listing and read-state updates.
- Analytics aggregates.
- Report query and exported contents.

A test with one demo account does not prove cross-user isolation. Create at least two test users and verify that one cannot read or modify the other's records.

## Secrets and database
- Supply DB credentials through environment variables such as `DB_PASSWORD`.
- Never commit passwords, tokens, SMTP credentials, or production connection strings.
- Use Flyway for schema changes.
- Keep `ddl-auto: validate`.
- Use a least-privilege DB account outside local development.
- Avoid logging SQL credentials or returning internal errors to clients.

## Input/output safety
Validate amounts, month/year, categories, and report formats. Use `BigDecimal` for money. Restrict reports to the authenticated user. Do not return stack traces or sensitive implementation details.

## Scheduler and email
Scheduled alert rechecking should be idempotent. Email is optional and disabled by default; SMTP credentials must be externalized if enabled.

## Production readiness gaps
Before production:
- Replace demo/dev authentication with the intended production authentication model.
- Enforce HTTPS/TLS.
- Configure password/account lifecycle policy.
- Use secret management.
- Use least-privilege DB access.
- Verify multi-user authorization and IDOR resistance.
- Configure CORS/CSRF based on the actual client/auth model.
- Review logging, monitoring, backup, retention, and dependency vulnerabilities.
- Confirm scheduler timezone and deployment behavior.
- Security-test the integrated application.

This is a security checklist, not a security certification.
