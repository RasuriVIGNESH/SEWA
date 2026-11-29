package com.vig.sewa.clinical.fhir.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name="fhir_sync_state", uniqueConstraints=@UniqueConstraint(name="uq_fhir_sync_source_type", columnNames={"source_name","resource_type"}))
@Getter @Setter @NoArgsConstructor
public class FhirSyncState {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="source_name", nullable=false, length=120) private String sourceName;
    @Column(name="resource_type", nullable=false, length=120) private String resourceType;
    @Column(name="last_successful_cursor") private Instant lastSuccessfulCursor;
    @Column(name="last_attempt_at") private Instant lastAttemptAt;
    @Column(name="last_success_at") private Instant lastSuccessAt;
    @Column(name="last_error", length=1000) private String lastError;
}
