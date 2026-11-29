package com.vig.sewa.ml.infrastructure;

import com.vig.sewa.ml.domain.RiskAssessment;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface RiskAssessmentRepository extends JpaRepository<RiskAssessment, Long> {
    @EntityGraph(attributePaths = "featureSnapshot")
    Optional<RiskAssessment> findTopByPatientIdOrderByCreatedAtDesc(Long patientId);
    @EntityGraph(attributePaths = "featureSnapshot")
    List<RiskAssessment> findTop20ByPatientIdOrderByCreatedAtDesc(Long patientId);
    @Query("select a from RiskAssessment a join fetch a.patient where a.id = :id")
    Optional<RiskAssessment> findWithPatient(@Param("id") Long id);
}
