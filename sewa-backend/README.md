# SEWA Sepsis Monitoring

A Spring Boot modular monolith for FHIR-based observation monitoring, XGBoost4J sepsis-risk scoring, and doctor-facing alert workflows.

## Current implementation

- Java 21 and Spring Boot 3.5.x baseline.
- PostgreSQL with Flyway migrations.
- HAPI FHIR R4 client and durable Observation polling cursor.
- XGBoost4J model loading from `src/main/resources/model/sepsis_model.json`.
- Training medians from `src/main/resources/model/medians.json`.
- Feature schema parity with the supplied training script.
- Patient and doctor REST APIs.
- Risk assessment REST APIs with immutable feature snapshots.
- Alert workflow API.
- Centralized validation, conflict, not-found, data-integrity, and unexpected-error responses.

## Local dependencies

Start PostgreSQL and HAPI FHIR with:

```bash
docker compose up -d
```

Set environment variables using `.env.example`. Do not use the development database password or JWT secret in production.

## REST endpoints

- `POST /api/v1/patients`
- `GET /api/v1/patients`
- `GET /api/v1/patients/{id}`
- `POST /api/v1/doctors`
- `GET /api/v1/doctors/{id}`
- `POST /api/v1/patients/{patientId}/assessments`
- `GET /api/v1/patients/{patientId}/assessments/latest`
- `GET /api/v1/patients/{patientId}/assessments`
- `GET /api/v1/alerts`
- `POST /api/v1/alerts/{id}/acknowledge`
- `POST /api/v1/alerts/{id}/resolve`
- `GET /api/v1/fhir/sync-state`
- `GET /swagger-ui.html`

The model result is an estimated risk score for clinical decision support. It is not a diagnosis or a clinically calibrated probability.
