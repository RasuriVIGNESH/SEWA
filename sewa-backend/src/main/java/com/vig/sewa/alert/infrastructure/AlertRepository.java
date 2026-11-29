package com.vig.sewa.alert.infrastructure;

import com.vig.sewa.alert.domain.Alert;
import com.vig.sewa.shared.domain.DomainEnums.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface AlertRepository extends JpaRepository<Alert, Long> {
    @Query(value="select a from Alert a join fetch a.patient p where (:status is null or a.status=:status) and (:patientId is null or p.id=:patientId) order by a.openedAt desc",countQuery="select count(a) from Alert a where (:status is null or a.status=:status) and (:patientId is null or a.patient.id=:patientId)")
    Page<Alert> search(@Param("status") AlertStatus status,@Param("patientId") Long patientId,Pageable pageable);
    Optional<Alert> findFirstByPatientIdAndAlertTypeAndStatusInOrderByOpenedAtDesc(Long patientId, AlertType type, Collection<AlertStatus> statuses);
    @Query("select a from Alert a join fetch a.patient where a.id = :id")
    Optional<Alert> findWithPatient(@Param("id") Long id);
}
