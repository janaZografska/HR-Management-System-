# Employee Portal

Employee Portal is a modern HR platform designed to centralize employee management, workplace collaboration, and company processes within a single application.

The platform serves as a central hub for employees, managers, and HR teams, providing access to employee information, organizational structures, requests, company resources, and future workplace-related functionalities.

---

## Prerequisites

Before running the application, ensure the following software is installed:

* Git
* Java Development Kit (JDK) 25
* Maven 3.13.x or later
* PostgreSQL 17 or later

Recommended tools:

* IntelliJ IDEA
* DBeaver (or another SQL client)
* Postman (for API testing)

---

## Technology Stack

* Java 25
* Spring Boot
* Maven
* PostgreSQL
* Spring Data JPA / Hibernate
* REST APIs

---

## Vision

Employee Portal aims to provide a single digital workspace for all employees within a company.

The platform will support:

* Employee directory and profiles
* Organizational structure management
* Team and department management
* Leave and absence requests
* Employee onboarding processes
* Company announcements and communication
* Document management
* Employee performance and development tracking
* Workplace and resource management
* Reporting and analytics
* Role-based access and permissions

The application is designed to be modular, allowing new HR-related features to be added as the platform evolves.

---

## Development Workflow

### Branching Strategy

For all changes:

1. Create a new branch from the `develop` branch.
2. Submit a Pull Request for review.
3. Do not merge directly into `develop`.
4. After your first Pull Request is approved, continue development by creating additional branches from your personal feature branch.
5. All subsequent Pull Requests should target your personal branch unless instructed otherwise.

### Example

```bash
develop
 └── feature/employee-management
      ├── feature/team-management
      ├── feature/leave-requests
      └── feature/announcements
```

This workflow helps maintain a stable development process and simplifies code reviews.

---

## Future Enhancements

* Employee self-service portal
* Performance reviews
* Goal management
* Learning and training modules
* Asset management
* Payroll integrations
* Attendance tracking
* Company knowledge base
* Mobile application support
* Advanced reporting dashboards


## Implemented portal (December 2026)

The application now provides authenticated employee self-service, combinable `GENERAL` (employee), `MANAGER`, `HR`, and `ADMIN` roles, configurable approval routing, preserved approved requests with pending revisions, education entitlements and administrator overrides, calendar, notifications, audit history, agreements, templates, CSV-report data, and profile photos.

### Local startup

Use **JDK 25** and Maven 3.9.x. Start the existing PostgreSQL container with `docker start postgres12`, or provision it through the supplied Compose file. Database migrations run automatically and preserve existing records.

Run from this directory:

```powershell
$env:JAVA_HOME = 'path/to/jdk-25'
mvn -pl employee-portal '-Dmaven.test.skip=true' spring-boot:run
```

The explicit test skip is for the current development phase requested by the project owner. Existing test sources have not been commented out or deleted and need updating for the new workflows before a full test-suite run.

The first run creates an admin only if no active administrator exists. Supply `PORTAL_ADMIN_USERNAME` (default `admin`) and a `PORTAL_ADMIN_PASSWORD` of at least 12 characters before startup, or a generated initial password is printed once in the local startup log. Link that bootstrap account to an employee through Company settings > Accounts. New normal accounts must be linked to active employees.

Session cookies are HttpOnly and SameSite=Lax. CSRF protection is enabled. For HTTPS deployment set `PORTAL_COOKIE_SECURE=true` and set `PORTAL_CORS_ORIGINS` to the exact trusted frontend origins. The local defaults permit localhost/127.0.0.1 on port 5173. Database credentials in the supplied configuration remain local-development defaults.

### Data and policies

`db/portal.xml` adds the portal schema without editing prior change sets. Existing highest-qualification values are migrated into completed-level flags using the original cumulative interpretation. New records store each completed level independently.

Annual defaults: 20 base days, one experience day per completed five years as of January 1, and previous-year expiry on June 30. The administrator can configure these defaults; policy changes apply to newly created or recalculated plans. Missing annual plans are generated on demand, nightly, or through the admin action. Manual annual overrides always take precedence.

Approved vacation revisions keep the original approval until a new decision. Row locks serialize approval decisions, and each request stores the exact annual allocations required for reversal, including cross-year requests. Audit entries retain submitted dates and decisions. Saved company holidays are used for workday counting; the existing external holiday synchronization runs daily, and administrators can enter holidays manually.

Agreement salary and text are available only to the owner, HR, and administrators. Manager calendar and approval responses contain limited vacation information. Document downloads currently produce plain text. Notifications are in-app, without an external email provider.

### Verification performed

Fresh backend compilation, frontend type checking and production build, plus live sample-data checks for login, role/ownership restrictions, pending submission/editing, self-approval prevention, revision acceptance/rejection, duplicate and concurrent decisions, education levels, protected overrides, holidays, approval policy modes, agreements, calendar, notifications, and history.

Legacy annual totals without a stored calculation breakdown are protected as imported overrides. An administrator can explicitly select **Use calculated allowance** to restore automatic calculation. The holiday import uses national `Public` holidays from the [provider response model](https://nagerholidays.com/api); optional, regional, school, and observance-only dates are not automatically treated as company days off. Manual company holidays remain supported.
