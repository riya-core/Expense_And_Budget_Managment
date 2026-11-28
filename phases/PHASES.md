# Person 2: Build Phases (in order)

Each `phase-N-*` folder contains **only the files added in that phase**, in the same folder layout as the project. Copy the folder's contents on top of your project, run the tests listed, commit, then move on.
`phase-2` replaces `BudgetService.java` from phase 1, and `phase-3` replaces `TransactionAnalyticsRepository.java` from phase 1. Both are marked in the file comments.

Everything follows `TEAM_CONTRACT.md` (table names, field names, JSON shapes, error format).

| Phase | Week | What you build |
|---|---|---|
| 0 | 1 | Project + DB + **stand-ins for Person 1 and 3's code** so you can work alone |
| 1 | 2 | Budget entity, CRUD API, spent/percent/status |
| 2 | 3 | Alert entity, alert engine, alerts API, **the hook for Person 1** |
| 3 | 4 | Analytics queries and `/api/summary/*` endpoints |
| 4 | 4 | Daily scheduler and email |
| 5 | 5 | PDF / Excel / CSV report export |
| 6 | 6 | Remaining tests, smoke test script, merge checklist |

---

## Phase 0: Setup and stand-ins

**Goal:** a running Spring Boot app with the full schema, a demo user and sample data, so you never wait for teammates.

**Do this**
1. Install Java 17, Maven and MySQL 8. Start MySQL. The default login in `application.yml` is `root` / `root`. Override with env vars `DB_USER` and `DB_PASSWORD` if yours differs. The database `expense_db` is created automatically.
2. Copy all of `phase-0-setup/` into a new folder (this is your standalone project) and run:
   ```
   mvn spring-boot:run
   ```
3. On the first start Flyway creates all 5 tables and the default categories, and `DevDataSeeder` creates the user **demo@demo.com / demo123** with sample transactions.

**Files**
| File | Who really owns it | Notes |
|---|---|---|
| `pom.xml`, `application.yml`, `V1`, `V2` SQL | P1 / P3 | Copied from the contract. Includes your extra dependencies (mail, POI, OpenPDF, OpenCSV) |
| `User`, `Category`, `Transaction`, `TransactionType` + 3 repositories | **P1** | Stand-ins with the contract's field names |
| `DevSecurityConfig`, `DevDataSeeder`, `GlobalExceptionHandler` | P1 / P3 | Active only with profile `standalone` |
| `util/CurrentUser.java` | **You (P2)** | Real code. Resolves the logged-in user from the principal's email |

**Check:** the app starts with no errors, then
```
mysql> SELECT id, name FROM categories;     -- Food should be 5
curl -u demo@demo.com:demo123 http://localhost:8080/api/budgets     -> []
curl http://localhost:8080/api/budgets                              -> 401
```
**Commit:** `chore: project skeleton with standalone stand-ins`

> If Hibernate's `validate` complains about a column type (for example `is_read` or a `coalesce` issue later), tell me the exact message. Setting `ddl-auto: none` locally is a temporary workaround.

---

## Phase 1: Budgets CRUD

**Goal:** `/api/budgets` works, with the unique rule (one budget per user, category, month and year) and live spent / percentUsed / status.

**Files:** `Budget`, `BudgetRepository`, `BudgetRequest`, `BudgetResponse`, `util/BudgetMath`, `BudgetService` (phase 1 version, no alerts yet), `BudgetController`, and a minimal `TransactionAnalyticsRepository` (just the "spent per category" query).

**Check** (replace 10 / 2026 with the current month and year)
```
curl -u demo@demo.com:demo123 -H "Content-Type: application/json" -X POST localhost:8080/api/budgets \
  -d '{"categoryId":5,"month":10,"year":2026,"limitAmount":5000}'
```
Expect `201` with `"spent":4050.00,"percentUsed":81.0,"status":"WARNING"` (the seeded Food expenses add up to 4050).
- Same request again → `409`.
- `"categoryId":1` (Salary) → `400`.
- `"limitAmount":0` → `400` with `fieldErrors`.
- `PUT /api/budgets/{id}` with a new limit, `DELETE /api/budgets/{id}` → `204`.

**Commit:** `feat(budget): budget CRUD with spent/percent/status`

---

## Phase 2: Alert engine and alerts API

**Goal:** WARNING at 80% or more, EXCEEDED at 100% or more, never duplicated, plus the hook Person 1 calls.

**Files:** `AlertType`, `Alert`, `AlertRepository`, `AlertResponse`, `BudgetAlertService`, `NotificationService`, `AlertService`, `AlertController`, **replaces** `BudgetService` (now evaluates alerts on create/update and clears alerts on delete), `BudgetAlertServiceTest`, and `docs/hook-for-person1.md`.
`DevTransactionController` is a stand-in for Person 1's transaction API. It shows the hook, `budgetAlertService.check(saved)`, in the place Person 1 will put it.

**Check**
```
mvn test                                  # threshold tests pass
curl -u demo@demo.com:demo123 -X PUT localhost:8080/api/budgets/1 \
  -H "Content-Type: application/json" \
  -d '{"categoryId":5,"month":10,"year":2026,"limitAmount":5000}'      # re-evaluates -> WARNING alert
curl -u demo@demo.com:demo123 localhost:8080/api/alerts
# push it over the limit through the hook:
curl -u demo@demo.com:demo123 -H "Content-Type: application/json" -X POST localhost:8080/api/transactions \
  -d '{"categoryId":5,"type":"EXPENSE","amount":1500,"description":"test","date":"2026-10-13"}'
curl -u demo@demo.com:demo123 localhost:8080/api/alerts                # now also an EXCEEDED alert
curl -u demo@demo.com:demo123 localhost:8080/api/alerts/unread-count   # {"count":2}
curl -u demo@demo.com:demo123 -X PUT localhost:8080/api/alerts/1/read
```
Run the same expense again and confirm no extra alert appears.

**Hand-off:** send `docs/hook-for-person1.md` to Person 1 now. This is the one line you depend on.
**Commit:** `feat(alerts): alert engine, alerts API and transaction hook`

---

## Phase 3: Analytics and summary APIs

**Goal:** chart-ready JSON for Person 3's dashboard.

**Files:** `CategorySpendDto`, `TrendRow`, `TrendPoint`, `MonthlySummary`, **replaces** `TransactionAnalyticsRepository` (full version), `AnalyticsService`, `SummaryController`, `AnalyticsServiceTest`.

**Check**
```
curl -u demo@demo.com:demo123 "localhost:8080/api/summary/monthly?month=10&year=2026"
curl -u demo@demo.com:demo123 "localhost:8080/api/summary/by-category?month=10&year=2026"
curl -u demo@demo.com:demo123 "localhost:8080/api/summary/trend?months=6"
```
- `monthly` returns `totalIncome`, `totalExpense` and `balance`.
- `by-category` returns `[{"category":"Rent","total":12000.00}, ...]` sorted largest first.
- `trend` returns 6 points, oldest first. Months with no data show `0`.

**Hand-off:** send Person 3 the three response shapes (they're in the contract, section 6.5) and the budget `status` rule.
**Commit:** `feat(analytics): monthly, by-category and trend summaries`

---

## Phase 4: Scheduler and email

**Goal:** a daily job that rechecks every budget and sends emails.

**Files:** `SchedulerConfig` (`@EnableScheduling` + `@Scheduled` cron), and `docs/application-yml-mail-snippet.yml`.

**Check**
1. Create a free Mailtrap inbox and set the env vars `MAIL_USER` and `MAIL_PASS`.
2. Merge the mail snippet into `application.yml` (it sets `app.mail.enabled: true` and runs the job every minute).
3. Delete the existing alerts (`DELETE FROM alerts;`) and watch the log for `Running daily budget check` and `Created WARNING alert...`. The email should show up in Mailtrap.
4. **Change the cron back** to `"0 0 8 * * *"` and set `app.mail.enabled` back to `false` in the shared config before committing.

**Commit:** `feat(alerts): daily scheduler and email notifications`

---

## Phase 5: Reports

**Goal:** `/api/reports/monthly?format=pdf|xlsx|csv` returns a downloadable file.

**Files:** `ReportService`, `ReportController`, `ReportServiceTest`.

**Check**
```
curl -u demo@demo.com:demo123 -o r.pdf  -D - "localhost:8080/api/reports/monthly?month=10&year=2026&format=pdf"
curl -u demo@demo.com:demo123 -o r.xlsx    "localhost:8080/api/reports/monthly?month=10&year=2026&format=xlsx"
curl -u demo@demo.com:demo123 -o r.csv     "localhost:8080/api/reports/monthly?month=10&year=2026&format=csv"
```
Open all three files. Look for the `Content-Disposition: attachment; filename="report-2026-10.pdf"` header. `format=docx` should return `400`.

**Hand-off:** tell Person 3 that the download needs the Authorization header, so they must use `fetch()` and a blob (contract, section 6.7).
**Commit:** `feat(reports): PDF, Excel and CSV monthly export`

---

## Phase 6: Tests, smoke test and merge

**Files:** `BudgetServiceTest`, `docs/api-smoke-test.sh`.

**Do this**
1. Run `mvn test`. Everything should pass.
2. Run `bash docs/api-smoke-test.sh` while the app is running. It exercises every endpoint, including the 401, 409 and 400 cases.
3. Check coverage, then add tests for anything missing (aim for 70% or more in your services).

**Merge checklist (when Person 1 and 3's real code arrives)**
- [ ] Delete the stand-ins: `ExpenseTrackerApplication`, `User`, `Category`, `Transaction`, `TransactionType`, the three repositories from phase 0, `DevSecurityConfig`, `DevDataSeeder`, `GlobalExceptionHandler`, `DevTransactionController`, and your copies of `V1` / `V2` and `pom.xml`. Keep only the things you own.
- [ ] Add your four dependencies to the shared `pom.xml` (mail, poi-ooxml, openpdf, opencsv) and the mail/alerts config keys to the shared `application.yml`.
- [ ] Confirm Person 1's `TransactionService` calls `budgetAlertService.check(saved)` in create and update.
- [ ] Confirm Person 1's `@RestControllerAdvice` also handles `ResponseStatusException` in the contract's error format.
- [ ] Confirm the login principal name is the user's email (otherwise fix `CurrentUser`).
- [ ] Remove the `@Profile("standalone")` and `spring.profiles.active` default from the shared config.
- [ ] Open a pull request into `develop` for review.

**Commit:** `test: service tests and smoke test script`
