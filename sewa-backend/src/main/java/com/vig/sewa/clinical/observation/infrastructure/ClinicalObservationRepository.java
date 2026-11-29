package com.vig.sewa.clinical.observation.infrastructure;

import com.vig.sewa.clinical.observation.domain.ClinicalObservation;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.*;

public interface ClinicalObservationRepository extends JpaRepository<ClinicalObservation, Long> {
    boolean existsByFhirObservationIdAndFhirVersion(String id, String version);
    Optional<ClinicalObservation> findTopByPatientIdOrderByObservedAtDesc(Long patientId);
    List<ClinicalObservation> findTop20ByPatientIdOrderByObservedAtDesc(Long patientId);
    @Query("select o from ClinicalObservation o where o.observedAt >= :from and o.observedAt < :to order by o.observedAt asc")
    List<ClinicalObservation> findWindow(@Param("from") Instant from, @Param("to") Instant to);
}
