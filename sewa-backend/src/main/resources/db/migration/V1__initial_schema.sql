CREATE TABLE doctors (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(160) NOT NULL,
    email VARCHAR(320) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    specialization VARCHAR(160),
    phone_number VARCHAR(40),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    version BIGINT NOT NULL DEFAULT 0
);
CREATE TABLE patients (
    id BIGSERIAL PRIMARY KEY,
    medical_record_number VARCHAR(100) UNIQUE,
    fhir_patient_id VARCHAR(160) UNIQUE,
    first_name VARCHAR(120) NOT NULL,
    last_name VARCHAR(120),
    date_of_birth DATE,
    sex VARCHAR(40),
    phone_number VARCHAR(40),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    version BIGINT NOT NULL DEFAULT 0
);
CREATE TABLE encounters (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL REFERENCES patients(id),
    fhir_encounter_id VARCHAR(160) UNIQUE,
    admission_time TIMESTAMPTZ NOT NULL,
    discharge_time TIMESTAMPTZ,
    status VARCHAR(40) NOT NULL,
    ward VARCHAR(120),
    bed_number VARCHAR(40),
    admitting_reason VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    version BIGINT NOT NULL DEFAULT 0
);
CREATE TABLE encounter_doctor_assignments (
    id BIGSERIAL PRIMARY KEY,
    encounter_id BIGINT NOT NULL REFERENCES encounters(id),
    doctor_id BIGINT NOT NULL REFERENCES doctors(id),
    assigned_at TIMESTAMPTZ NOT NULL,
    unassigned_at TIMESTAMPTZ,
    primary_assignment BOOLEAN NOT NULL DEFAULT FALSE
);
CREATE UNIQUE INDEX uq_active_primary_assignment ON encounter_doctor_assignments(encounter_id) WHERE primary_assignment = TRUE AND unassigned_at IS NULL;
CREATE TABLE clinical_observations (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL REFERENCES patients(id),
    encounter_id BIGINT REFERENCES encounters(id),
    fhir_observation_id VARCHAR(160) NOT NULL,
    fhir_version VARCHAR(80),
    observed_at TIMESTAMPTZ NOT NULL,
    received_at TIMESTAMPTZ NOT NULL,
    status VARCHAR(40) NOT NULL,
    raw_resource_json JSONB,
    processing_status VARCHAR(40) NOT NULL,
    processing_error VARCHAR(1000),
    UNIQUE(fhir_observation_id, fhir_version)
);
CREATE INDEX ix_observations_patient_time ON clinical_observations(patient_id, observed_at DESC);
CREATE TABLE feature_snapshots (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL REFERENCES patients(id),
    encounter_id BIGINT REFERENCES encounters(id),
    source_observation_id BIGINT REFERENCES clinical_observations(id),
    feature_timestamp TIMESTAMPTZ NOT NULL,
    features_json JSONB NOT NULL,
    missing_feature_count INTEGER NOT NULL,
    imputed_feature_count INTEGER NOT NULL,
    completeness_ratio NUMERIC(5,4) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX ix_snapshots_patient_time ON feature_snapshots(patient_id, feature_timestamp DESC);
CREATE TABLE risk_assessments (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL REFERENCES patients(id),
    encounter_id BIGINT REFERENCES encounters(id),
    feature_snapshot_id BIGINT NOT NULL REFERENCES feature_snapshots(id),
    risk_score DOUBLE PRECISION NOT NULL,
    risk_score_percent NUMERIC(6,3) NOT NULL,
    risk_level VARCHAR(30) NOT NULL,
    sepsis_flag BOOLEAN NOT NULL,
    model_version VARCHAR(120) NOT NULL,
    feature_schema_version VARCHAR(120) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX ix_assessments_patient_time ON risk_assessments(patient_id, created_at DESC);
CREATE TABLE alerts (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL REFERENCES patients(id),
    encounter_id BIGINT REFERENCES encounters(id),
    triggering_assessment_id BIGINT NOT NULL REFERENCES risk_assessments(id),
    alert_type VARCHAR(50) NOT NULL,
    severity VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL,
    message VARCHAR(1000) NOT NULL,
    opened_at TIMESTAMPTZ NOT NULL,
    acknowledged_at TIMESTAMPTZ,
    acknowledged_by BIGINT REFERENCES doctors(id),
    resolved_at TIMESTAMPTZ,
    resolved_by BIGINT REFERENCES doctors(id),
    resolution_note VARCHAR(1000),
    version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX ix_alerts_status_time ON alerts(status, opened_at DESC);
CREATE INDEX ix_alerts_patient_status ON alerts(patient_id, status);
CREATE TABLE fhir_sync_state (
    id BIGSERIAL PRIMARY KEY,
    source_name VARCHAR(120) NOT NULL,
    resource_type VARCHAR(120) NOT NULL,
    last_successful_cursor TIMESTAMPTZ,
    last_attempt_at TIMESTAMPTZ,
    last_success_at TIMESTAMPTZ,
    last_error VARCHAR(1000),
    UNIQUE(source_name, resource_type)
);
