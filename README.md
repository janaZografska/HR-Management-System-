# HR Management System

Bachelor's thesis application developed from an HR portal internship project. This repository contains the current frontend and backend checkpoint before further business-rule revisions.

## Repository structure

- `frontend/` - Vue 3, TypeScript, Vite, Pinia, and Vuetify application.
- `backend/` - Java 25 / Spring Boot application, PostgreSQL persistence, Liquibase migrations, and existing unit-test sources. The runnable Maven module is `backend/employee-portal`.

## Features

- Employee, manager/team lead, HR, and administrator access with combinable roles.
- Employee records and self-service profiles with confidential agreement and salary access.
- Vacation requests, configurable approval routing, pending edits, and approval history.
- Annual entitlements, completed-degree bonuses, experience bonuses, carryover, and protected administrator overrides.
- Scoped vacation calendar, public holidays, notifications, audit history, and CSV reports.
- Agreements, document templates, text downloads, and profile photos.

## Local setup

Requirements: Java 25, Maven 3.9.x, Node.js with npm, and Docker / PostgreSQL.

### Database

```powershell
cd backend
Copy-Item .env.example .env
docker compose up -d
```

The supplied Compose and datasource settings use development-only database defaults. Set appropriate database credentials for your environment before any deployment. No local database contents or account passwords are included in this repository.

### Backend

From `backend/`:

```powershell
mvn -pl employee-portal '-Dmaven.test.skip=true' spring-boot:run
```

The API runs at `http://localhost:8648`. Set `JAVA_HOME` to your Java 25 installation when necessary. Migrations run automatically.

On first launch, an administrator is created only if no active administrator exists. Set `PORTAL_ADMIN_USERNAME` and a `PORTAL_ADMIN_PASSWORD` of at least 12 characters, or read the generated initial password printed once in the local startup log. Link the bootstrap account to an employee in Company settings > Accounts.

### Frontend

In a separate terminal:

```powershell
cd frontend
Copy-Item .env.example .env
npm install
npm run dev
```

Open `http://localhost:5173`. Use localhost consistently for both services so session cookies work correctly. The frontend API URL is configured in `frontend/.env`.

## Verification and current scope

Frontend type checking, lint checks, production build, backend packaging, and live sample-data workflow/privacy checks were performed for this checkpoint. Existing unit-test sources are retained; unit-test updates and execution are temporarily deferred, so the Maven commands explicitly skip test compilation/execution. This checkpoint does not claim the previous unit suite passes against the new implementation.

Notifications are in-app. Agreement downloads are plain text. Further business-rule and usability revisions are planned.

See [frontend notes](frontend/README.md) and [backend notes](backend/README.md) for implementation details. The backend's inherited PR workflow remains under `backend/.github/`; it is not a root-level workflow for this combined repository.

## Project origin

The application began as an internship project. Existing source attribution and internship project references are retained. The application has been extended for a bachelor's thesis with permission to reuse and modify the project.
