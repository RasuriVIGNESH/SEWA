package com.vig.sewa.clinical.observation.domain;

import com.vig.sewa.patient.domain.*;
import com.vig.sewa.shared.domain.DomainEnums.*;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;

@Entity
@Table(name="clinical_observations", uniqueConstraints=@UniqueConstraint(name="uq_fhir_observation_version", columnNames={"fhir_observation_id","fhir_version"}), indexes=@Index(name="ix_observation_patient_time", columnList="patient_id,observed_at"))
@Getter @Setter @NoArgsConstructor
public class ClinicalObservation {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="patient_id", nullable=false) private Patient patient;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="encounter_id") private Encounter encounter;
    @Column(name="fhir_observation_id", nullable=false, length=160) private String fhirObservationId;
    @Column(name="fhir_version", length=80) private String fhirVersion;
    @Column(name="observed_at", nullable=false) private Instant observedAt;
    @Column(name="received_at", nullable=false) private Instant receivedAt;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=40) private ObservationStatus status;
    @JdbcTypeCode(SqlTypes.JSON) @Column(name="raw_resource_json", columnDefinition="jsonb") private String rawResourceJson;
    @Enumerated(EnumType.STRING) @Column(name="processing_status", nullable=false, length=40) private ProcessingStatus processingStatus;
    @Column(name="processing_error", length=1000) private String processingError;
}