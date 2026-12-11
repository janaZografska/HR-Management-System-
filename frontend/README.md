# HR Portal frontend

Vue 3, TypeScript, Vite, Pinia, and Vuetify. The Spring Boot backend is in `../backend`.

## Run locally

1. Copy `.env.example` to `.env`. Install dependencies with the project's chosen package manager. Do not mix npm and Yarn lockfile updates.
2. Start the backend at `http://localhost:8648`.
3. Run `npm run dev` and open `http://localhost:5173` (use localhost consistently for session cookies).
4. Sign in using an account provisioned by the administrator. Initial admin creation is described in the backend README.

`VITE_API_BASE_URL` configures the backend URL. Requests use an HttpOnly server session and a fresh CSRF token for mutations; no credentials or session tokens are stored in localStorage.

## Screens and access

- Everyone: overview, own profile and agreements, own vacation requests, scoped calendar, notifications, password change.
- Manager: approval inbox for assigned employees; no access to other employees' private HR details or agreements.
- HR: employee management, absences, entitlements, agreements, vacation reports, and audit history.
- Administrator: all HR capabilities plus accounts, combinable roles, approval assignments, leave policy, manual annual overrides, holidays, and document templates.

Backend authorization is authoritative. Navigation guards are an additional user-interface convenience.

## Verification

- `npm run type-check`
- `npm run lint` (existing reusable-input style warnings may remain)
- `npm run build`

Backend unit-test modernization is deferred at the owner's request; the existing test sources are retained. Live checks used labelled demo employees in the local sample database.

## Business rules

- One day per independently recorded completed bachelor's, master's, and PhD level, maximum three education days. Multiple qualifications at one level do not add days.
- A degree change recalculates the current annual total unless that total was manually overridden.
- Admin overrides replace the annual total and remain protected from recalculation. Reducing below already approved usage keeps that usage and shows zero remaining days.
- Submitted vacation stays pending. Pending requests can be edited. Denied or cancelled requests cannot.
- Editing approved vacation creates a pending proposal while retaining original dates and allocations. Approval atomically reverses the old allocations and applies new ones. Denial keeps the original vacation.
- Either the assigned manager or HR can approve by default. Company policy can restrict this to HR only or manager only. No self-approval.
- Saved public holidays and weekends are excluded. Cross-year requests allocate against the correct annual plans, using valid carryover first.
- Agreement downloads currently use plain-text documents with template substitution, not electronic signatures or payroll processing.
