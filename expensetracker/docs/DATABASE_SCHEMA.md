# Database Schema and Migrations

## Database
Standalone database: `expense_db` (MySQL).

## Schema management
Flyway manages schema creation/versioning. Migration files are conventionally located at:
`src/main/resources/db/migration/`

The project has used migrations V1 and V2; confirm exact filenames and contents in the source tree.

Hibernate uses:
```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: validate
```
This validates entity/schema compatibility rather than automatically creating or dropping schema objects.

## Known domain concepts
| Concept | Purpose |
|---|---|
| User | Account that owns financial records |
| Category | Classifies transactions and budgets |
| Transaction | Income or expense activity |
| Budget | Category spending limit for a month/year |
| Alert | Budget warning/exceeded notification |

The exact table names, columns, keys, indexes, nullability, and delete behavior must be taken from migration SQL and entity annotations; they are intentionally not guessed here.

## Monetary representation
Project convention: Java `BigDecimal`; SQL monetary columns use `DECIMAL(12,2)`. Avoid binary floating-point types for money.

## Inspect live schema
```sql
USE expense_db;
SHOW TABLES;
DESCRIBE budgets;
SELECT * FROM flyway_schema_history ORDER BY installed_rank;
```
If the table name differs, use the actual name from migrations.

## Complete this section before final submission
1. Inspect each migration SQL file.
2. Record every table and column.
3. Record primary/foreign keys, unique constraints, and indexes.
4. Compare migrations with JPA entities.
5. Add an ER diagram based on verified relationships.
6. Record each migration version and purpose.
