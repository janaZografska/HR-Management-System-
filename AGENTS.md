# Project guidance

This is one Git repository containing `frontend/` (Vue/TypeScript) and `backend/` (Java/Spring Boot). The backend runnable Maven module is `backend/employee-portal`.

Use Java 25 and Maven 3.9.x. The owner has deferred unit-test work for this development phase. Keep the existing tests; use `-Dmaven.test.skip=true` explicitly when starting or packaging the current backend. Verify frontend type checks/builds and complete live user flows. Do not claim the old unit suite passes against these changes.

Never commit local .env files, account passwords, database backups, runtime logs, dependencies, or generated build output. Keep example configuration free of real secrets. Preserve existing attribution and user changes.

Keep salary, agreements, internal HR notes, personal identifiers, and bank details out of manager/team APIs. Enforce all permissions in the backend. Nobody may approve their own request. Approved vacation dates and allocations remain effective while an edit is pending; accepting a revision atomically replaces deductions, while denial retains the original vacation. Administrator entitlement overrides take precedence over automatic recalculation.

Database changes must use new Liquibase change sets. Do not modify previously applied migrations. Update repository documentation when business rules or startup instructions change.
