package com.vig.sewa.patient.infrastructure;

import com.vig.sewa.patient.domain.Patient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    Optional<Patient> findByFhirPatientId(String id);
    Optional<Patient> findBySewaPatientKey(String key);
    boolean existsByMedicalRecordNumber(String mrn);
    boolean existsByMedicalRecordNumberAndIdNot(String mrn, Long id);

    @Query(value = "select p from Patient p left join fetch p.assignedDoctor d " +
            "where (:doctorId is null or d.id = :doctorId) " +
            "order by case when d.id = :currentDoctorId then 0 else 1 end, d.name, p.lastName, p.firstName",
            countQuery = "select count(p) from Patient p left join p.assignedDoctor d " +
                    "where (:doctorId is null or d.id = :doctorId)")
    Page<Patient> searchAll(@Param("doctorId") Long doctorId,
                            @Param("currentDoctorId") Long currentDoctorId,
                            Pageable pageable);

    @Query(value = "select p from Patient p left join fetch p.assignedDoctor d " +
            "where (:doctorId is null or d.id = :doctorId) and " +
            "(lower(p.firstName) like concat('%', lower(:q), '%') or " +
            "(p.lastName is not null and lower(p.lastName) like concat('%', lower(:q), '%')) or " +
            "(p.medicalRecordNumber is not null and lower(p.medicalRecordNumber) like concat('%', lower(:q), '%'))) " +
            "order by case when d.id = :currentDoctorId then 0 else 1 end, d.name, p.lastName, p.firstName",
            countQuery = "select count(p) from Patient p left join p.assignedDoctor d " +
                    "where (:doctorId is null or d.id = :doctorId) and " +
                    "(lower(p.firstName) like concat('%', lower(:q), '%') or " +
                    "(p.lastName is not null and lower(p.lastName) like concat('%', lower(:q), '%')) or " +
                    "(p.medicalRecordNumber is not null and lower(p.medicalRecordNumber) like concat('%', lower(:q), '%')))")
    Page<Patient> search(@Param("q") String q,
                         @Param("doctorId") Long doctorId,
                         @Param("currentDoctorId") Long currentDoctorId,
                         Pageable pageable);

    @Query("select distinct p from Patient p left join fetch p.assignedDoctor")
    List<Patient> findAllWithDoctor();
}
