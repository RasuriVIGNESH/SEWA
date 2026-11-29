package com.vig.sewa.clinical.fhir.infrastructure;

import com.vig.sewa.clinical.fhir.domain.FhirSyncState;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface FhirSyncStateRepository extends JpaRepository<FhirSyncState, Long> {
    Optional<FhirSyncState> findBySourceNameAndResourceType(String source, String resourceType);
}
