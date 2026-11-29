ALTER TABLE patients ADD COLUMN sewa_patient_key VARCHAR(36);
ALTER TABLE patients ADD COLUMN assigned_doctor_id BIGINT REFERENCES doctors(id);
ALTER TABLE patients ADD COLUMN fhir_sync_status VARCHAR(20) NOT NULL DEFAULT 'PENDING';
UPDATE patients SET sewa_patient_key = gen_random_uuid()::text WHERE sewa_patient_key IS NULL;
-- Preserve all existing patients; assign only when a valid doctor is available.
UPDATE patients SET assigned_doctor_id = (SELECT id FROM doctors WHERE active = TRUE ORDER BY id LIMIT 1) WHERE assigned_doctor_id IS NULL;
ALTER TABLE patients ALTER COLUMN sewa_patient_key SET NOT NULL;
ALTER TABLE patients ADD CONSTRAINT uq_patients_sewa_patient_key UNIQUE (sewa_patient_key);
CREATE INDEX ix_patients_assigned_doctor_id ON patients(assigned_doctor_id);
UPDATE patients SET fhir_sync_status = CASE WHEN fhir_patient_id IS NULL THEN 'PENDING' ELSE 'SYNCED' END;
