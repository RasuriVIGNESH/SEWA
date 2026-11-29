package com.vig.sewa.patient.application;

import com.vig.sewa.clinical.fhir.FhirSyncService;
import com.vig.sewa.patient.domain.Encounter;
import com.vig.sewa.patient.domain.Patient;
import com.vig.sewa.patient.infrastructure.EncounterRepository;
import com.vig.sewa.patient.infrastructure.PatientRepository;
import com.vig.sewa.shared.domain.DomainEnums.EncounterStatus;
import com.vig.sewa.shared.error.ConflictException;
import com.vig.sewa.shared.error.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.Optional;

@Service
public class EncounterService {
    private final EncounterRepository encounters;
    private final PatientRepository patients;
    private final FhirSyncService fhir;
    public EncounterService(EncounterRepository encounters, PatientRepository patients, FhirSyncService fhir) {
        this.encounters=encounters; this.patients=patients; this.fhir=fhir;
    }
    @Transactional
    public Encounter admit(Long patientId) {
        Patient p=patients.findById(patientId).orElseThrow(()->new ResourceNotFoundException("Patient",patientId));
        if(!encounters.findByPatientAndStatus(patientId,EncounterStatus.ADMITTED).isEmpty())
            throw new ConflictException("Patient already has an active encounter");
        Encounter e=new Encounter(); e.setPatient(p); e.setAdmissionTime(Instant.now()); e.setStatus(EncounterStatus.ADMITTED); e=encounters.save(e);
        try { fhir.ensurePatient(p); fhir.ensureEncounter(e); } catch(RuntimeException ex) { p.setFhirSyncStatus(Patient.FhirSyncStatus.PENDING); }
        return e;
    }
    @Transactional
    public Encounter discharge(Long encounterId) {
        Encounter e=encounters.findWithPatientById(encounterId).orElseThrow(()->new ResourceNotFoundException("Encounter",encounterId));
        if(e.getStatus()!=EncounterStatus.ADMITTED) throw new ConflictException("Only an admitted encounter can be discharged");
        Instant now=Instant.now(); e.setStatus(EncounterStatus.DISCHARGED); e.setDischargeTime(now);
        try { fhir.finishEncounter(e); } catch(RuntimeException ignored) { /* Local discharge is authoritative; reconciliation can retry later. */ }
        return e;
    }
    @Transactional
    public Optional<Encounter> active(Long patientId) {
        return encounters.findByPatientAndStatus(patientId, EncounterStatus.ADMITTED)
                .stream().findFirst();
    }
    @Transactional public Encounter get(Long id) { return encounters.findWithPatientById(id).orElseThrow(()->new ResourceNotFoundException("Encounter",id)); }
}
