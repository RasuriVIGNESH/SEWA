package com.vig.sewa.patient.domain;

import com.vig.sewa.shared.domain.DomainEnums.EncounterStatus;
import jakarta.persistence.*;
import lombok.*;
import java.time.*;

@Entity
@Table(name = "encounters", indexes = {@Index(name="ix_encounter_patient_status", columnList="patient_id,status")})
@Getter @Setter @NoArgsConstructor @EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Encounter {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "patient_id", nullable = false) private Patient patient;
    @Column(name = "fhir_encounter_id", unique = true, length = 160) private String fhirEncounterId;
    @Column(name = "admission_time", nullable = false) private Instant admissionTime;
    @Column(name = "discharge_time") private Instant dischargeTime;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 40) private EncounterStatus status;
    @Column(length = 120) private String ward;
    @Column(name = "bed_number", length = 40) private String bedNumber;
    @Column(name = "admitting_reason", length = 500) private String admittingReason;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;
    @Version private Long version;
    @PrePersist void onCreate() { createdAt = Instant.now(); updatedAt = createdAt; }
    @PreUpdate void onUpdate() { updatedAt = Instant.now(); }
}
