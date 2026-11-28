# Project Overview

## Purpose
The Expense & Budget Management System helps users organize financial activity, define monthly category spending limits, monitor utilization, receive alerts, analyze spending, and export monthly reports.

## Objectives
1. Create, retrieve, update, and delete budgets.
2. Associate budgets with expense categories and month/year.
3. Calculate actual spending against budget limits.
4. Classify utilization as OK, WARNING, or EXCEEDED.
5. Generate budget alerts at configured thresholds.
6. Provide monthly and category-based analytics.
7. Return chronological multi-month trends with missing months zero-filled.
8. Export PDF, XLSX, and CSV reports.
9. Scope financial data to the authenticated user.
10. Manage database schema changes with Flyway.

## Functional modules
- **Budget Management:** monthly category limits and utilization status.
- **Alert Management:** warning/exceeded alerts, unread counts, read-state updates, and scheduled rechecking.
- **Analytics:** monthly totals, category totals, and multi-month trends.
- **Reports:** downloadable monthly PDF, XLSX, and CSV.

## Actors
- Authenticated user: manages budgets and views their alerts, analytics, and reports.
- Scheduled process: rechecks budget conditions.
- Developer/administrator: configures the standalone environment.

## Non-functional goals
User-level data isolation; validated inputs; decimal-safe monetary calculations using `BigDecimal`; Flyway schema versioning; layered architecture; automated testing.

## Current boundary
The standalone implementation uses development stand-ins for shared User, Category, and Transaction components. Final integration with the team's authoritative components is pending. The standalone demo configuration is not production-ready.
