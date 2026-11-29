package com.vig.sewa.patient.application;
import com.vig.sewa.clinical.fhir.FhirSyncService;
import com.vig.sewa.identity.domain.Doctor;
import com.vig.sewa.identity.infrastructure.DoctorRepository;
import com.vig.sewa.patient.domain.*;
import com.vig.sewa.patient.infrastructure.*;
import com.vig.sewa.shared.domain.DomainEnums.EncounterStatus;
import com.vig.sewa.shared.error.*;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import java.time.Instant;import java.util.UUID;
@Service public class PatientService {
 private final PatientRepository patients; private final DoctorRepository doctors; private final EncounterRepository encounters; private final FhirSyncService fhir;
 public PatientService(PatientRepository p,DoctorRepository d,EncounterRepository e,FhirSyncService f){patients=p;doctors=d;encounters=e;fhir=f;}
 @Transactional public Patient create(CreatePatient c,String doctorEmail){if(c.medicalRecordNumber()!=null&&!c.medicalRecordNumber().isBlank()&&patients.existsByMedicalRecordNumber(c.medicalRecordNumber()))throw new ConflictException("Medical record number already exists"); Doctor doctor=doctors.findByEmailIgnoreCase(doctorEmail).orElseThrow(()->new ResourceNotFoundException("Doctor",doctorEmail));if(!doctor.isActive())throw new ConflictException("Inactive doctor cannot create patients");Patient p=new Patient();p.setSewaPatientKey(UUID.randomUUID().toString());p.setAssignedDoctor(doctor);p.setMedicalRecordNumber(blankToNull(c.medicalRecordNumber()));p.setFirstName(c.firstName().trim());p.setLastName(c.lastName()==null?null:c.lastName().trim());p.setDateOfBirth(c.dateOfBirth());p.setSex(c.sex());p.setPhoneNumber(c.phoneNumber());p=patients.save(p);Encounter e=new Encounter();e.setPatient(p);e.setAdmissionTime(Instant.now());e.setStatus(EncounterStatus.ADMITTED);encounters.save(e);try{fhir.ensurePatient(p);fhir.ensureEncounter(e);}catch(RuntimeException ex){p.setFhirSyncStatus(Patient.FhirSyncStatus.PENDING);}return p;}
 @Transactional public Patient get(Long id){return patients.findById(id).orElseThrow(()->new ResourceNotFoundException("Patient",id));}
 @Transactional public Patient update(Long patientId,UpdatePatient c){Patient p=get(patientId);String mrn=blankToNull(c.medicalRecordNumber());if(mrn!=null&&patients.existsByMedicalRecordNumberAndIdNot(mrn,patientId))throw new ConflictException("Medical record number already exists");Doctor d=doctors.findById(c.assignedDoctorId()).orElseThrow(()->new ResourceNotFoundException("Doctor",c.assignedDoctorId()));if(!d.isActive())throw new ConflictException("Selected doctor is inactive");p.setMedicalRecordNumber(mrn);p.setFirstName(c.firstName().trim());p.setLastName(blankToNull(c.lastName()));p.setDateOfBirth(c.dateOfBirth());p.setSex(blankToNull(c.sex()));p.setPhoneNumber(blankToNull(c.phoneNumber()));p.setAssignedDoctor(d);try{fhir.updatePatient(p);}catch(RuntimeException ex){p.setFhirSyncStatus(Patient.FhirSyncStatus.PENDING);}return p;}
 @Transactional public Patient assignDoctor(Long patientId,Long doctorId){Patient p=get(patientId);Doctor d=doctors.findById(doctorId).orElseThrow(()->new ResourceNotFoundException("Doctor",doctorId));if(!d.isActive())throw new ConflictException("Selected doctor is inactive");p.setAssignedDoctor(d);return p;}
 @Transactional public Page<Patient> search(String q,Long doctorId,String currentDoctorEmail,Pageable pageable){Long currentDoctorId=doctors.findByEmailIgnoreCase(currentDoctorEmail).map(Doctor::getId).orElse(null);return q==null||q.isBlank()?patients.searchAll(doctorId,currentDoctorId,pageable):patients.search(q.trim(),doctorId,currentDoctorId,pageable);}
 private String blankToNull(String s){return s==null||s.isBlank()?null:s.trim();}
 public record UpdatePatient(String medicalRecordNumber,String firstName,String lastName,java.time.LocalDate dateOfBirth,String sex,String phoneNumber,Long assignedDoctorId){}
 public record CreatePatient(String medicalRecordNumber,String firstName,String lastName,java.time.LocalDate dateOfBirth,String sex,String phoneNumber){}
}
