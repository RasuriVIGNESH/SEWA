package com.vig.sewa.clinical.fhir;

import com.vig.sewa.clinical.fhir.domain.FhirSyncState;
import com.vig.sewa.clinical.fhir.infrastructure.FhirSyncStateRepository;
import com.vig.sewa.patient.domain.Patient;
import com.vig.sewa.patient.infrastructure.EncounterRepository;
import com.vig.sewa.patient.infrastructure.PatientRepository;
import com.vig.sewa.shared.domain.DomainEnums.EncounterStatus;
import com.vig.sewa.shared.error.IcuNotSendingVitalsException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/fhir")
public class FhirSyncController {
    private final FhirSyncStateRepository states;
    private final FhirObservationPoller poller;
    private final FhirSyncService sync;
    private final PatientRepository patients;
    private final EncounterRepository encounters;

    public FhirSyncController(FhirSyncStateRepository states, FhirObservationPoller poller,
                              FhirSyncService sync, PatientRepository patients,
                              EncounterRepository encounters) {
        this.states = states;
        this.poller = poller;
        this.sync = sync;
        this.patients = patients;
        this.encounters = encounters;
    }

    /** Imports all observations currently present in HAPI and automatically runs ML for new observations. */
    @PostMapping("/sync")
    public FhirObservationPoller.SyncResult syncNow() {
        return poller.syncNow();
    }

    /** Reconnects/reconciles local patients and encounters, then imports current observations. */
    @PostMapping("/connect")
    public ConnectResult connect() {
        var reconciled = sync.reconcile();
        FhirObservationPoller.SyncResult observations = null;
        if (reconciled.fhirReachable()) {
            try {
                observations = poller.syncNow();
            } catch (IcuNotSendingVitalsException ex) {
                // FHIR is connected and patients are reconciled; the ICU just has not sent vitals yet.
                // The live sync (POST /api/fhir/sync) reports ICU_NOT_SENDING_VITALS to the page.
                observations = new FhirObservationPoller.SyncResult(0, 0, 0);
            }
        }
        return new ConnectResult(reconciled, observations);
    }

    @GetMapping("/status")
    public FhirSyncState status() {
        return states.findBySourceNameAndResourceType(FhirObservationPoller.SOURCE, "Observation").orElse(null);
    }

    /** Shows whether each local patient has a synchronized FHIR identity and an active encounter. */
    @GetMapping("/patients/status")
    public List<PatientStatus> patientStatus() {
        return patients.findAll().stream().map(patient -> {
            boolean activeEncounter = !encounters.findByPatientAndStatus(
                    patient.getId(), EncounterStatus.ADMITTED).isEmpty();
            boolean online = patient.getFhirSyncStatus() == Patient.FhirSyncStatus.SYNCED
                    && patient.getFhirPatientId() != null;
            return new PatientStatus(patient.getId(), patient.displayName(), patient.getFhirPatientId(),
                    patient.getFhirSyncStatus().name(), activeEncounter, online,
                    patient.getAssignedDoctor() == null ? null : patient.getAssignedDoctor().getId());
        }).toList();
    }

    public record ConnectResult(FhirSyncService.ReconcileResult patients,
                                FhirObservationPoller.SyncResult observations) {}

    public record PatientStatus(Long patientId, String displayName, String fhirPatientId,
                                String fhirSyncStatus, boolean activeEncounter, boolean online,
                                Long assignedDoctorId) {}
}