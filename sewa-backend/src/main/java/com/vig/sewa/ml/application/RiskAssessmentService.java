package com.vig.sewa.ml.application;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vig.sewa.alert.domain.Alert;
import com.vig.sewa.alert.infrastructure.AlertRepository;
import com.vig.sewa.clinical.observation.domain.ClinicalObservation;
import com.vig.sewa.ml.XgboostInferenceService;
import com.vig.sewa.ml.domain.FeatureSnapshot;
import com.vig.sewa.ml.domain.RiskAssessment;
import com.vig.sewa.ml.infrastructure.FeatureSnapshotRepository;
import com.vig.sewa.ml.infrastructure.RiskAssessmentRepository;
import com.vig.sewa.patient.application.PatientService;
import com.vig.sewa.shared.domain.DomainEnums.AlertSeverity;
import com.vig.sewa.shared.domain.DomainEnums.AlertStatus;
import com.vig.sewa.shared.domain.DomainEnums.AlertType;
import com.vig.sewa.shared.domain.DomainEnums.RiskLevel;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class RiskAssessmentService {
    private final PatientService patients;
    private final XgboostInferenceService inference;
    private final FeatureSnapshotRepository snapshots;
    private final RiskAssessmentRepository assessments;
    private final ObjectMapper mapper;
    private final AlertRepository alerts;

    public RiskAssessmentService(PatientService patients, XgboostInferenceService inference,
                                 FeatureSnapshotRepository snapshots, RiskAssessmentRepository assessments,
                                 ObjectMapper mapper, AlertRepository alerts) {
        this.patients = patients;
        this.inference = inference;
        this.snapshots = snapshots;
        this.assessments = assessments;
        this.mapper = mapper;
        this.alerts = alerts;
    }

    @Transactional
    public RiskAssessment assess(Long patientId, Map<String, Double> rawFeatures) {
        return assess(patientId, rawFeatures, null);
    }

    @Transactional
    public RiskAssessment assess(Long patientId, Map<String, Double> rawFeatures,
                                 ClinicalObservation sourceObservation) {
        var patient = patients.get(patientId);
        var result = inference.predict(rawFeatures);
        var now = Instant.now();

        FeatureSnapshot snapshot = new FeatureSnapshot();
        snapshot.setPatient(patient);
        snapshot.setEncounter(sourceObservation == null ? null : sourceObservation.getEncounter());
        snapshot.setSourceObservation(sourceObservation);
        snapshot.setFeatureTimestamp(sourceObservation == null ? now : sourceObservation.getObservedAt());
        snapshot.setCreatedAt(now);
        snapshot.setFeaturesJson(json(result.features()));
        snapshot.setMissingFeatureCount(result.imputedFeatures().size());
        snapshot.setImputedFeatureCount(result.imputedFeatures().size());
        snapshot.setCompletenessRatio(result.completenessRatio());
        snapshots.save(snapshot);

        RiskAssessment assessment = new RiskAssessment();
        assessment.setPatient(patient);
        assessment.setEncounter(sourceObservation == null ? null : sourceObservation.getEncounter());
        assessment.setFeatureSnapshot(snapshot);
        assessment.setRiskScore(result.riskScore());
        assessment.setRiskScorePercent(result.riskScorePercent());
        assessment.setRiskLevel(result.highRisk() ? RiskLevel.HIGH : RiskLevel.valueOf(result.riskLevel()));
        assessment.setSepsisFlag(result.highRisk());
        assessment.setModelVersion(result.modelVersion());
        assessment.setFeatureSchemaVersion(result.featureSchemaVersion());
        assessment.setCreatedAt(now);
        assessment = assessments.save(assessment);

        if (result.highRisk()
                && alerts.findFirstByPatientIdAndAlertTypeAndStatusInOrderByOpenedAtDesc(
                        patientId, AlertType.NEW_HIGH_RISK,
                        List.of(AlertStatus.OPEN, AlertStatus.ACKNOWLEDGED)).isEmpty()) {
            Alert alert = new Alert();
            alert.setPatient(patient);
            alert.setEncounter(sourceObservation == null ? null : sourceObservation.getEncounter());
            alert.setTriggeringAssessment(assessment);
            alert.setAlertType(AlertType.NEW_HIGH_RISK);
            alert.setSeverity(result.riskScore() >= 0.70 ? AlertSeverity.EMERGENCY : AlertSeverity.URGENT);
            alert.setStatus(AlertStatus.OPEN);
            alert.setMessage("New high estimated sepsis risk score: "
                    + String.format(Locale.ROOT, "%.1f%%", result.riskScorePercent())
                    + ". Review the patient and current clinical context.");
            alert.setOpenedAt(now);
            alerts.save(alert);
        }
        return assessment;
    }

    private String json(Object value) {
        try {
            return mapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Unable to serialize model feature snapshot", ex);
        }
    }
}
