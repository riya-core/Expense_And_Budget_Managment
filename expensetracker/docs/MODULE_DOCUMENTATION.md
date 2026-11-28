# Module Documentation

## 1. Budget Management
**Responsibility:** manage monthly spending limits for expense categories and calculate utilization.

Main behavior:
- Create, retrieve, update, and delete budgets.
- Associate budget with user, expense category, month/year, and limit.
- Calculate spending, percentage used, and status.
- Reject invalid amounts and duplicate budgets according to service rules.

Status:
| Utilization | Status |
|---|---|
| Below 80% | `OK` |
| 80% to below 100% | `WARNING` |
| 100% or above | `EXCEEDED` |

Known implementation elements include `BudgetService`, `BudgetMath`, budget entity/repository, request/response DTOs, and `BudgetController`.

## 2. Alert Management
**Responsibility:** notify the user when budget utilization reaches thresholds and expose alert read state.

Main behavior:
- Generate WARNING and EXCEEDED alerts.
- Avoid duplicate alerts for the same budget/type.
- List alerts and unread count for the current user.
- Mark one/all applicable alerts as read.
- Recheck budget conditions on a schedule.

Related services: `BudgetAlertService`, `AlertService`, `NotificationService`. Email is optional and disabled by default in standalone configuration.

## 3. Analytics
**Responsibility:** summarize a user's financial activity.

Main behavior:
- Monthly income, expense, and balance.
- Category totals for selected month/year and transaction type.
- Configurable multi-month trend.
- Chronological points with zero-filled missing months.
- Default six months; maximum 24.

Known implementation elements: `AnalyticsService`, `TransactionAnalyticsRepository`, `MonthlySummary`, `CategorySpendDto`, `TrendRow`, `TrendPoint`, and `SummaryController`.

## 4. Reports
**Responsibility:** generate downloadable monthly reports.

Formats: PDF, XLSX, CSV.

Main behavior:
- Use authenticated user's records.
- Optional month/year default to current period.
- PDF is default format.
- Reject unsupported formats and invalid periods.
- Return file bytes, MIME type, and attachment filename.

Known implementation elements: `ReportService`, `ReportController`.

## 5. Scheduled rechecking
Spring scheduling is enabled. The configured cron has been `0 0 8 * * *` (daily at 8 AM, subject to application timezone). Confirm the active configuration and scheduled method before deployment.

## 6. Team transaction integration (pending)
The standalone app uses development stand-ins for shared transaction functionality. When the authoritative transaction service is available:
- Invoke budget alert check after successful transaction creation.
- Invoke it after successful transaction update.
- Do not attach the same hook to deletion unless downward utilization and alert-state behavior are explicitly designed.
- Test with the real team transaction implementation and authenticated owner.
