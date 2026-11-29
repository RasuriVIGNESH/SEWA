package com.vig.sewa.alert.domain;

import com.vig.sewa.identity.domain.Doctor;
import com.vig.sewa.patient.domain.*;
import com.vig.sewa.ml.domain.RiskAssessment;
import com.vig.sewa.shared.domain.DomainEnums.*;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name="alerts", indexes={@Index(name="ix_alert_status_time", columnList="status,opened_at"), @Index(name="ix_alert_patient_status", columnList="patient_id,status")})
@Getter @Setter @NoArgsConstructor
public class Alert {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="patient_id", nullable=false) private Patient patient;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="encounter_id") private Encounter encounter;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="triggering_assessment_id", nullable=false) private RiskAssessment triggeringAssessment;
    @Enumerated(EnumType.STRING) @Column(name="alert_type", nullable=false, length=50) private AlertType alertType;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=30) private AlertSeverity severity;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=30) private AlertStatus status;
    @Column(nullable=false, length=1000) private String message;
    @Column(name="opened_at", nullable=false) private Instant openedAt;
    @Column(name="acknowledged_at") private Instant acknowledgedAt;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="acknowledged_by") private Doctor acknowledgedBy;
    @Column(name="resolved_at") private Instant resolvedAt;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="resolved_by") private Doctor resolvedBy;
    @Column(name="resolution_note", length=1000) private String resolutionNote;
    @Version private Long version;
}
