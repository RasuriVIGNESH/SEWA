package com.vig.sewa.ml.domain;

import com.vig.sewa.clinical.observation.domain.ClinicalObservation;
import com.vig.sewa.patient.domain.Encounter;
import com.vig.sewa.patient.domain.Patient;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;

@Entity
@Table(name="feature_snapshots", indexes=@Index(name="ix_snapshot_patient_time", columnList="patient_id,feature_timestamp"))
@Getter @Setter @NoArgsConstructor
public class FeatureSnapshot {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="patient_id", nullable=false) private Patient patient;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="encounter_id") private Encounter encounter;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="source_observation_id") private ClinicalObservation sourceObservation;
    @Column(name="feature_timestamp", nullable=false) private Instant featureTimestamp;
    @JdbcTypeCode(SqlTypes.JSON) @Column(name="features_json", nullable=false, columnDefinition="jsonb") private String featuresJson;
    @Column(name="missing_feature_count", nullable=false) private int missingFeatureCount;
    @Column(name="imputed_feature_count", nullable=false) private int imputedFeatureCount;
    @Column(name="completeness_ratio", nullable=false) private double completenessRatio;
    @Column(name="created_at", nullable=false) private Instant createdAt;
}