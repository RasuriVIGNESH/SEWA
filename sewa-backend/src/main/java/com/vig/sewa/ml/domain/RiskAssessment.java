package com.vig.sewa.ml.domain;

import com.vig.sewa.patient.domain.*;
import com.vig.sewa.shared.domain.DomainEnums.RiskLevel;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name="risk_assessments", indexes={@Index(name="ix_assessment_patient_time", columnList="patient_id,created_at"), @Index(name="ix_assessment_encounter_time", columnList="encounter_id,created_at")})
@Getter @Setter @NoArgsConstructor
public class RiskAssessment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="patient_id", nullable=false) private Patient patient;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="encounter_id") private Encounter encounter;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="feature_snapshot_id", nullable=false) private FeatureSnapshot featureSnapshot;
    @Column(name="risk_score", nullable=false) private double riskScore;
    @Column(name="risk_score_percent", nullable=false) private double riskScorePercent;
    @Enumerated(EnumType.STRING) @Column(name="risk_level", nullable=false, length=30) private RiskLevel riskLevel;
    @Column(name="sepsis_flag", nullable=false) private boolean sepsisFlag;
    @Column(name="model_version", nullable=false, length=120) private String modelVersion;
    @Column(name="feature_schema_version", nullable=false, length=120) private String featureSchemaVersion;
    @Column(name="created_at", nullable=false) private Instant createdAt;
}
