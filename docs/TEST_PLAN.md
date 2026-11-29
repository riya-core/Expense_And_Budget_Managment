# Test Plan and Test Results (Person 3)

Legend: **Y** = passed, **N** = failed (see the bug log), **-** = not tested yet.

## 0. Test run record

| Field | Value |
|---|---|
| Date | 29 November 2026 |
| Tester | Gurleen Kaur (P3) |
| Branch and commit | develop (fill in with `git log --oneline -1`) |
| How the app ran | Maven with the `dev,h2` profile (H2), and Docker (app + MySQL 8) |
| Browser | Chrome / Edge |
| Backend parts present | auth, categories, transactions, budgets, alerts, summary, reports |

Automated and scripted checks used:
- `mvn -q test`: all tests passed (auth, categories, transactions).
- `expense-tracker/scripts/smoke-test.ps1`: **ALL 75 CHECKS PASSED**.

## 1. Authentication

| ID | What was done | Expected result | Pass? |
|---|---|---|---|
| A1 | Registered new accounts in the browser | Account created | Y |
| A2 | Registered the same email again (smoke test) | 409, clear message | Y |
| A3 | Invalid email, empty name, short password (smoke test) | 400 with field errors | Y |
| A4 | Logged in with correct details | Lands on the dashboard, name shown | Y |
| A5 | Logged in with a wrong password (smoke test) | 401, stays on login | Y |
| A6 | Many wrong logins quickly | Rate limit message | - |
| A7 | Open `/dashboard` while logged out | Redirected to `/login` | - |
| A8 | Refresh while logged in | Still logged in | - |
| A9 | Log out, then press browser Back | Redirected to `/login` (page is hidden first, no flash) | Y |
| A10 | Delete the token in Local Storage and reload | Redirected to `/login` | - |
| A11 | No token or forged token on the API (smoke test) | 401 with the standard error JSON | Y |

## 2. Categories

| ID | What was done | Expected result | Pass? |
|---|---|---|---|
| C1 | List categories | 13 defaults, Food and Salary are `isDefault` | Y |
| C2 | Filter `type=EXPENSE` | Only expense categories | Y |
| C3 | Create a custom category, then a duplicate name | 201, then 409 | Y |
| C4 | Edit or delete a default category | 400 | Y |
| C5 | Change type or delete a category that has transactions | 409 | Y |

## 3. Transactions

| ID | What was done | Expected result | Pass? |
|---|---|---|---|
| T1 | Open Transactions | Table loads with summary cards | Y |
| T2 | Add expenses and an income in the UI | Row appears, cards update (income 10,000, expenses 1,130 matched) | Y |
| T3 | Validation: amount 0, missing date, date before 2000 (smoke test) | 400 with field errors | Y |
| T4 | Filters: type, category, date range, bad dates (smoke test) | Correct counts, 400 for bad input | Y |
| T5 | Paging and sorting: size, size cap 100, forbidden sort (smoke test) | Correct pages, 400 for forbidden sort | Y |
| T6 | Search `q`: case-insensitive, `%` literal, combined with filters (smoke test) | Correct results | Y |
| T7 | Edit and delete a transaction (smoke test) | 200 and 204, then 404 on read | Y |
| T8 | Calendar: click a day | Shows that day's transactions | Y |

## 4. Budgets (P2)

| ID | What was done | Expected result | Pass? |
|---|---|---|---|
| B1 | Created a Food budget of 100 | Status OK, spent 0 | Y |
| B2 | Added an expense of 85 | WARNING at 85% | Y |
| B3 | Added an expense of 20 (total 105) | EXCEEDED at 105% | Y |
| B4 | Edit and delete a budget in the UI | Updates and removes, page refreshes | Y |
| B5 | Create a duplicate budget (same category and month) | 409 conflict message | - |
| B6 | Status and percent shown by the page | Come from the backend, not recomputed | Y |

## 5. Alerts and notification bell

| ID | What was done | Expected result | Pass? |
|---|---|---|---|
| L1 | Crossed 80% and 100% on one budget (fresh account) | Exactly one WARNING and one EXCEEDED alert | Y |
| L2 | Bell badge after saving an expense | Updates without reloading the page | Y |
| L3 | Open the bell | Full messages are visible (the panel is no longer clipped) | Y |
| L4 | Click "Mark all read" | Badge disappears | - |

## 6. Dashboard and Reports

| ID | What was done | Expected result | Pass? |
|---|---|---|---|
| D1 | Dashboard cards, category donut, trend chart | Show real data | Y |
| R1 | Reports page period tabs (1, 3, 6, 12 months) | Charts and table follow the tab | Y |
| R2 | Download PDF, Excel and CSV (from the page and the API) | Each file downloads with a non-zero size | Y |

## 7. Data separation (smoke test, two users)

| ID | What was done | Expected result | Pass? |
|---|---|---|---|
| S1 | User B lists or searches User A's data | Nothing visible | Y |
| S2 | User B reads, edits or deletes A's transaction or category | 404 | Y |
| S3 | User B uses A's custom category | 404 | Y |

## 8. Docker

| ID | What was done | Expected result | Pass? |
|---|---|---|---|
| K1 | `docker compose up --build` | App and MySQL start, login page opens | Y |
| K2 | Flyway migrations on MySQL | Applied without errors | Y |
| K3 | `docker compose down`, then `up` (no `-v`) | Same account and data still there | Y |

## 9. Bug log

| # | Found in | Problem | Status |
|---|---|---|---|
| 1 | Bell panel | Alert messages cut off: `.hero` had `overflow: hidden` | Fixed (`overflow: visible`) |
| 2 | Logout | Browser Back showed a dashboard flash, then the login page | Fixed (page hidden on logout, `pageshow` re-check) |
| 3 | Bell badge | Updated only after a page reload | Fixed (`Layout.refreshAlerts()` after saves) |
| 4 | Integration | P2's branch was a separate project with Basic auth, so it could not merge | Fixed (ported into `expense-tracker/`, uses JWT) |
| 5 | Alerts | Four alerts seen for one budget during testing | Not reproduced on a clean run (2 alerts), caused by deleting and recreating budgets |

## 10. Known gaps

- Budgets, alerts, summaries and reports have no automated tests (P2 chose to skip them). They were tested manually.
- A6, A7, A8, A10, B5 and L4 were not run.
- Email alerts are off by default and were not tested.