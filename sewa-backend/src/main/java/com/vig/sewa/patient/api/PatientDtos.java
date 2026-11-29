package com.vig.sewa.patient.api;
import com.vig.sewa.identity.domain.Doctor;import com.vig.sewa.patient.domain.Patient;import jakarta.validation.constraints.*;import java.time.*;
public final class PatientDtos {private PatientDtos(){}
 public record CreateRequest(@Size(max=100) String medicalRecordNumber,@NotBlank @Size(max=120) String firstName,@Size(max=120) String lastName,@Past LocalDate dateOfBirth,@Size(max=40) String sex,@Size(max=40) String phoneNumber){}
 public record DoctorSummary(Long id,String name,String email) {static DoctorSummary of(Doctor d){return d==null?null:new DoctorSummary(d.getId(),d.getName(),d.getEmail());}}
 public record Response(Long id,String sewaPatientKey,String fhirPatientId,String fhirSyncStatus,String medicalRecordNumber,String firstName,String lastName,LocalDate dateOfBirth,String sex,String phoneNumber,DoctorSummary assignedDoctor,boolean assignedToCurrentDoctor,Instant updatedAt){}
 public record UpdateRequest(@Size(max=100) String medicalRecordNumber,@NotBlank @Size(max=120) String firstName,@Size(max=120) String lastName,@Past LocalDate dateOfBirth,@Size(max=40) String sex,@Size(max=40) String phoneNumber,@NotNull Long assignedDoctorId){}
 public record AssignmentRequest(@NotNull Long doctorId){}
}
