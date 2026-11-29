package com.vig.sewa.patient.domain;
import com.vig.sewa.identity.domain.Doctor;
import jakarta.persistence.*;
import lombok.*;
import java.time.*;
import java.util.*;
@Entity @Table(name="patients")
@Getter @Setter @NoArgsConstructor @EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Patient {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @EqualsAndHashCode.Include private Long id;
 @Column(name="medical_record_number",unique=true,length=100) private String medicalRecordNumber;
 @Column(name="sewa_patient_key",nullable=false,unique=true,length=36) private String sewaPatientKey;
 @Column(name="fhir_patient_id",unique=true,length=160) private String fhirPatientId;
 @Enumerated(EnumType.STRING) @Column(name="fhir_sync_status",nullable=false,length=20) private FhirSyncStatus fhirSyncStatus=FhirSyncStatus.PENDING;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="assigned_doctor_id") private Doctor assignedDoctor;
 @Column(name="first_name",nullable=false,length=120) private String firstName;
 @Column(name="last_name",length=120) private String lastName;
 private LocalDate dateOfBirth;
 @Column(length=40) private String sex;
 @Column(name="phone_number",length=40) private String phoneNumber;
 @Column(name="created_at",nullable=false) private Instant createdAt;
 @Column(name="updated_at",nullable=false) private Instant updatedAt;
 @Version private Long version;
 @OneToMany(mappedBy="patient",fetch=FetchType.LAZY) private List<Encounter> encounters=new ArrayList<>();
 @PrePersist void onCreate(){createdAt=Instant.now();updatedAt=createdAt;}
 @PreUpdate void onUpdate(){updatedAt=Instant.now();}
 public String displayName(){return ((firstName==null?"":firstName)+" "+(lastName==null?"":lastName)).trim();}
 public enum FhirSyncStatus { PENDING, SYNCED, FAILED }
}
