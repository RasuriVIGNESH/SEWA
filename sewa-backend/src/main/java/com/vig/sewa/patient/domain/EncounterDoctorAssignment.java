package com.vig.sewa.patient.domain;

import com.vig.sewa.identity.domain.Doctor;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name="encounter_doctor_assignments")
@Getter @Setter @NoArgsConstructor
public class EncounterDoctorAssignment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name="encounter_id", nullable=false) private Encounter encounter;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name="doctor_id", nullable=false) private Doctor doctor;
    @Column(name="assigned_at", nullable=false) private Instant assignedAt;
    @Column(name="unassigned_at") private Instant unassignedAt;
    @Column(name="primary_assignment", nullable=false) private boolean primaryAssignment;
}
