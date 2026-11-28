# Testing and Quality Assurance

## Framework
JUnit 5, Mockito, Spring Boot Test, Spring Security test support where applicable, and JaCoCo.

## Run tests
```powershell
mvn clean test
```
Latest reported result: 44 tests, zero failures and zero errors. Re-run after code changes.

## Generate coverage
```powershell
mvn clean org.jacoco:jacoco-maven-plugin:0.8.14:prepare-agent test org.jacoco:jacoco-maven-plugin:0.8.14:report
Start-Process .\target\site\jacoco\index.html
```

Latest reported snapshot:
- Overall instruction coverage: 72%.
- Overall branch coverage: 52%.
- Service instruction coverage: 79%.
- Controller instruction coverage: 60%.

These are point-in-time values, not guaranteed future results.

## Manual API checks
Budgets, alerts, analytics, and PDF/XLSX/CSV downloads were reported manually verified. Repeat after changes to controllers, services, authentication, or migrations.

## Recommended further tests
1. Cross-user authorization and IDOR prevention.
2. Controller validation and error status cases.
3. Budget boundaries at exactly 80% and 100%.
4. Alert duplicate prevention and threshold transitions.
5. Analytics empty-period and date-boundary cases.
6. Report user isolation and invalid month/year.
7. Scheduler idempotency.
8. Transaction update behavior after actual team integration.

## Final verification
Set required database environment variables, then run:
```powershell
mvn clean verify
```
A passing test suite does not replace security or integration testing.
