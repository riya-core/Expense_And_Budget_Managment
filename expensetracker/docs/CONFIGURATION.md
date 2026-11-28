# Configuration Reference

## Files
```text
src/main/resources/application.yml
src/main/resources/application-standalone.yml
```
Inspect both to establish which properties are base and which are profile-specific.

## Database environment variables
| Variable | Purpose | Known local behavior |
|---|---|---|
| `DB_URL` | JDBC URL | `jdbc:mysql://localhost:3306/expense_db` |
| `DB_USER` | MySQL username | Local development has used `root` |
| `DB_PASSWORD` | MySQL password | Supplied via environment |

Never store a real password in source or documentation.

## JPA and Flyway
Established configuration: Hibernate `ddl-auto: validate`; Flyway enabled; MySQL datasource.

## Server
Standalone application has been run on port 8080. Confirm `server.port` and active profile before assuming the value.

## Alerts and scheduler
Known standalone values:
```yaml
app:
  mail:
    enabled: false
  alerts:
    cron: "0 0 8 * * *"
```
The cron is a six-field Spring expression for 8:00 AM daily, subject to the JVM/application timezone.

## Profiles
The standalone profile is for local development/testing. Check startup logs for the active profile. Do not carry demo seeders or development security into production without review.

## Release configuration checklist
- Confirm active profile.
- Confirm DB URL/user and externalized password.
- Confirm Flyway enabled and JPA validation enabled.
- Confirm mail disabled unless intentionally configured.
- Confirm scheduler cron and timezone.
- Confirm port and security settings.
- Confirm logs do not expose secrets.
