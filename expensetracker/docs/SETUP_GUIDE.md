# Setup Guide

## Prerequisites
- JDK compatible with project settings (the project has run on Java 21 while compiling for Java release 17).
- Maven.
- MySQL Server.
- PowerShell or another terminal.

Check:
```powershell
java -version
mvn -version
```

## Project directory
```powershell
cd "D:\College\THAPAR\SEM 5\Enterprise Web Application\person2-phases\expensetracker"
```

## Create database
```sql
CREATE DATABASE expense_db;
```
Flyway should apply the versioned migrations at startup. Do not manually recreate migration-managed tables.

## Configure environment variables
In the same PowerShell session used to run Maven:
```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/expense_db"
$env:DB_USER = "root"
$secure = Read-Host "Enter your actual MySQL root password" -AsSecureString
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", $secure).Password
```
Do not put the password in source files or documentation. These variables are session-scoped unless configured separately.

## Run tests
```powershell
mvn clean test
```
Latest reported result: 44 tests passed. Re-run after code changes.

## Start application
```powershell
mvn spring-boot:run
```
The standalone server has been run on port 8080. Confirm the startup log and active configuration.

Base URL: `http://localhost:8080`

## Demo authentication
The development setup has used `demo@demo.com / demo123`. Confirm the current seeder/security configuration. These credentials are for local testing only.

Example:
```powershell
$pair = "demo@demo.com:demo123"
$bytes = [System.Text.Encoding]::ASCII.GetBytes($pair)
$token = [Convert]::ToBase64String($bytes)
$headers = @{ Authorization = "Basic $token" }
Invoke-RestMethod -Uri "http://localhost:8080/api/budgets" -Headers $headers
```

## Stop
Press `Ctrl+C` in the application terminal.

## Troubleshooting
- **MySQL access denied:** check DB_USER/DB_PASSWORD in the same terminal.
- **Database missing:** create `expense_db`.
- **Port in use:** stop the other process or change server port and request URL.
- **Flyway failure:** inspect the first migration error and history; do not casually edit applied migrations.
- **Hibernate validation failure:** compare entity mappings with migration SQL; keep `ddl-auto: validate`.
