# SEWA React frontend

Source-only React/Vite frontend aligned to the attached **SEWA Frontend–Backend Synchronization Guide**. The browser calls Spring Boot at `http://localhost:4354/api`; it never calls HAPI FHIR. Patient, assessment, alert, doctor, monitoring-score and FHIR-sync requests are implemented in `src/services/`.

## Project structure

```text
src/
  auth/                 Login session context and logout cleanup
  components/
    AppLayout.jsx       Authenticated navigation shell
    pages/              Route-level screens
    ui/index.jsx        Small reusable buttons, fields, states, badges and panels
  services/             All backend HTTP calls (no endpoint paths in page components)
  App.jsx               Route configuration and protected-route UX
  main.jsx              React Query/auth providers
  styles.css            Responsive UI, focus, and reduced-motion styles
```

## Backend routes used

All paths are relative to `/api`: `POST /auth/login`; `POST /doctors`; `GET /doctors/{id}`; `GET|POST /patients`, `GET /patients/{id}`; `POST /patients/{id}/assessments`, `GET /patients/{id}/assessments/latest`, `GET /patients/{id}/assessments`; `POST /monitoring/score`; `GET /alerts`, `GET /alerts/{id}`, `POST /alerts/{id}/acknowledge`, `POST /alerts/{id}/resolve`; and `GET /fhir/sync-state`.

Future dashboard/current-monitoring/assignment/dismiss/reprocess endpoints are intentionally not called. The dashboard counts are scoped to returned API pages. The assessment history uses the backend’s current newest-20 response and sends no unsupported pagination parameters. A `null` FHIR sync response is displayed as “No synchronization state available yet.”

## Setup instructions (not performed)

1. Start the Spring Boot backend separately and make it available at `http://localhost:4354`.
2. Copy `.env.example` to `.env` and set `VITE_API_BASE_URL=http://localhost:4354/api` if the backend is hosted elsewhere. This value is public browser configuration, not a secret. Do not add the HAPI FHIR URL, credentials, or JWT signing keys.
3. From this directory, install dependencies with your preferred package manager using the versions in `package.json`.
4. Start Vite and open the local URL it prints. This project has **not** been installed, built, or run as requested.

The Spring Boot backend must allow the frontend origin in CORS. The configured backend must accept JSON and bearer JWTs as specified in the synchronization guide.

## Authentication and clinical safety

The demo stores the access token in `sessionStorage` to match the supplied backend guide. Logout and HTTP 401 clear the token and all TanStack Query data. There is no refresh or server logout endpoint in the current contract. Before production, replace this demo session design with a reviewed secure session/BFF or cookie-based design and protect/disable the currently public doctor bootstrap route.

Risk level and score are displayed from backend response fields; the frontend does not calculate thresholds, perform imputation, or create alerts. The score is labeled as an estimate, not a diagnosis or calibrated probability. Alert acknowledge/resolve completion is shown only after backend success. No fake patient or alert data is included.

## Current UI limitations

The current backend contract does not provide a global dashboard summary, ward/bed/assignment data, current-monitoring projection, alert action history/actors, or alert dismissal route. The UI does not invent these fields or routes. Administration visibility in this demonstration is navigation only; the backend does not currently enforce an admin role for FHIR status, so production access control must be implemented server-side.


## Public pages

- `/` — Public landing page with paths to sign in and register. Authenticated users can open the workspace directly.
- `/login` — Authenticates through `POST /api/auth/login`.
- `/register` — Public doctor registration using the current `POST /api/doctors` bootstrap endpoint. It does not auto-login because that endpoint returns a doctor record, not a JWT. After success, sign in through `/login`.

The backend guide says public doctor creation is for bootstrap/demo only. This registration page intentionally shows that warning; remove or protect the public endpoint before production.
