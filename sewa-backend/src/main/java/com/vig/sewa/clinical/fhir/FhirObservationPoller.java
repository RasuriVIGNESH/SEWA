package com.vig.sewa.clinical.fhir;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.rest.client.api.IGenericClient;
import com.vig.sewa.clinical.observation.domain.ClinicalObservation;
import com.vig.sewa.clinical.observation.infrastructure.ClinicalObservationRepository;
import com.vig.sewa.clinical.fhir.domain.FhirSyncState;
import com.vig.sewa.clinical.fhir.infrastructure.FhirSyncStateRepository;
import com.vig.sewa.ml.application.RiskAssessmentService;
import com.vig.sewa.patient.domain.Encounter;
import com.vig.sewa.patient.domain.Patient;
import com.vig.sewa.patient.infrastructure.EncounterRepository;
import com.vig.sewa.patient.infrastructure.PatientRepository;
import com.vig.sewa.shared.domain.DomainEnums;
import com.vig.sewa.shared.domain.DomainEnums.ObservationStatus;
import com.vig.sewa.shared.error.FhirUnavailableException;
import com.vig.sewa.shared.error.IcuNotSendingVitalsException;
import lombok.RequiredArgsConstructor;
import org.hl7.fhir.r4.model.Bundle;
import lombok.extern.slf4j.Slf4j;
import org.hl7.fhir.r4.model.Observation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Date;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class FhirObservationPoller {
    private static final java.time.Duration RECONCILE_RETRY_INTERVAL = java.time.Duration.ofSeconds(30);
    public static final String SOURCE = "hapi-fhir";
    private final FhirContext fhirContext;
    private final IGenericClient client;
    private final PatientRepository patients;
    private final EncounterRepository encounters;
    private final ClinicalObservationRepository observations;
    private final FhirSyncStateRepository syncStates;
    private final RiskAssessmentService riskAssessmentService;
    private final FhirSyncService fhirSyncService;
    private volatile Instant lastReconcileAttempt = Instant.EPOCH;
    private volatile boolean icuSilenceLogged = false;

    /** If the newest observation in FHIR is older than this, the ICU is treated as not sending. 0 disables the check. */
    @Value("${sewa.fhir.vitals-stale-after-seconds:120}")
    private long vitalsStaleAfterSeconds;

    /**
     * Background sync. Runs independently of any browser tab, so observations are imported and
     * assessed as soon as FHIR is reachable, whichever of FHIR or this backend started first.
     */
    @Scheduled(fixedDelayString = "${sewa.fhir.poll-interval-ms:5000}",
            initialDelayString = "${sewa.fhir.poll-interval-ms:5000}")
    public void scheduledSync() {
        try {
            reconcilePatientsIfNeeded();
            syncNow();
            if (icuSilenceLogged) {
                log.info("ICU vitals are being received again");
                icuSilenceLogged = false;
            }
        } catch (IcuNotSendingVitalsException ex) {
            if (!icuSilenceLogged) { // log once per outage, not every poll
                log.warn("{}", ex.getMessage());
                icuSilenceLogged = true;
            }
        } catch (FhirUnavailableException ex) {
            log.debug("FHIR unavailable, will retry on next poll: {}", ex.getMessage());
        } catch (Exception ex) {
            log.warn("Scheduled FHIR sync failed: {}", ex.getMessage());
        }
    }

    /**
     * Reconcile all local patients and encounters periodically. This is intentionally not
     * limited to locally unlinked patients: HAPI may have been reset while the local database
     * still says SYNCED, leaving stale FHIR ids that must be recreated from stable identifiers.
     */
    private void reconcilePatientsIfNeeded() {
        Instant now = Instant.now();
        if (java.time.Duration.between(lastReconcileAttempt, now).compareTo(RECONCILE_RETRY_INTERVAL) < 0) return;
        lastReconcileAttempt = now;
        fhirSyncService.reconcile();
    }

    private boolean isUnlinked(Patient patient) {
        return patient.getFhirPatientId() == null || patient.getFhirPatientId().isBlank()
                || patient.getFhirSyncStatus() != Patient.FhirSyncStatus.SYNCED;
    }

    /** Synchronized so the scheduled job and manual /api/fhir/sync calls never import concurrently. */
    public synchronized SyncResult syncNow() {
        var allPatients = patients.findAll();
        int unlinked = (int) allPatients.stream().filter(this::isUnlinked).count();
        var fhirPatientIds = allPatients.stream()
                .map(Patient::getFhirPatientId)
                .filter(id -> id != null && !id.isBlank())
                .toList();
        if (fhirPatientIds.isEmpty()) {
            markSuccessfulSync(Instant.now());
            return new SyncResult(0, 0, 0, unlinked);
        }
        Bundle bundle = fetchObservations(fhirPatientIds);
        log.debug("FHIR returned {} observation(s) for {} linked patient(s)", bundle.getEntry().size(), fhirPatientIds.size());

        int imported = 0;
        int assessed = 0;
        int failed = 0;
        int received = 0;
        Instant newestArrival = null;
        for (Bundle.BundleEntryComponent entry : bundle.getEntry()) {
            if (!(entry.getResource() instanceof Observation observation)) continue;
            received++;
            if (observation.getMeta() != null && observation.getMeta().getLastUpdated() != null) {
                Instant arrived = observation.getMeta().getLastUpdated().toInstant();
                if (newestArrival == null || arrived.isAfter(newestArrival)) newestArrival = arrived;
            }
            try {
                PersistResult result = persist(observation);
                if (result.imported()) imported++;
                if (result.assessed()) assessed++;
            } catch (Exception ex) {
                failed++;
                log.error("Failed to import FHIR observation {}: {}", observation.getIdElement().getIdPart(), ex.getMessage());
            }
        }
        if (imported > 0 || failed > 0) {
            log.info("FHIR sync finished: imported={}, assessmentsCreated={}, failed={}", imported, assessed, failed);
        }
        markSuccessfulSync(Instant.now());

        // FHIR answered, so the server is online. Now check that the ICU is actually feeding it.
        if (received == 0) {
            throw new IcuNotSendingVitalsException(
                    "FHIR is online, but the ICU is not connected or is not sending vitals. "
                            + "No observations have been received for the linked patients.");
        }
        if (vitalsStaleAfterSeconds > 0 && newestArrival != null
                && newestArrival.plusSeconds(vitalsStaleAfterSeconds).isBefore(Instant.now())) {
            throw new IcuNotSendingVitalsException(
                    "FHIR is online, but the ICU has stopped sending vitals. No new observations for over "
                            + vitalsStaleAfterSeconds + " seconds (last received " + newestArrival + ").");
        }
        return new SyncResult(imported, assessed, failed, unlinked);
    }

    private Bundle fetchObservations(java.util.List<String> fhirPatientIds) {
        try {
            return client.search().forResource(Observation.class)
                    .where(Observation.SUBJECT.hasAnyOfIds(fhirPatientIds.toArray(new String[0])))
                    .sort().descending(Observation.DATE)
                    .returnBundle(Bundle.class)
                    .execute();
        } catch (RuntimeException ex) {
            throw new FhirUnavailableException(
                    "FHIR server is unavailable at the configured URL. Start HAPI FHIR and try again.", ex);
        }
    }

    private void markSuccessfulSync(Instant now) {
        FhirSyncState state = syncStates.findBySourceNameAndResourceType(SOURCE, "Observation")
                .orElseGet(() -> {
                    FhirSyncState created = new FhirSyncState();
                    created.setSourceName(SOURCE);
                    created.setResourceType("Observation");
                    return created;
                });
        state.setLastAttemptAt(now);
        state.setLastSuccessAt(now);
        state.setLastSuccessfulCursor(now);
        state.setLastError(null);
        syncStates.save(state);
    }

    protected PersistResult persist(Observation source) {
        String fhirId = source.getIdElement().getIdPart();
        if (fhirId == null || fhirId.isBlank()) return new PersistResult(false, false);

        String version = source.getMeta() != null && source.getMeta().getVersionId() != null
                ? source.getMeta().getVersionId() : "1";
        if (observations.existsByFhirObservationIdAndFhirVersion(fhirId, version)) {
            return new PersistResult(false, false);
        }

        Patient patient = resolvePatient(source);
        if (patient == null) {
            log.warn("FHIR observation {} skipped: subject {} does not match any local patient",
                    fhirId, source.hasSubject() ? source.getSubject().getReference() : "none");
            return new PersistResult(false, false);
        }

        ClinicalObservation target = new ClinicalObservation();
        target.setPatient(patient);
        target.setEncounter(resolveEncounter(source, patient));
        target.setFhirObservationId(fhirId);
        target.setFhirVersion(version);
        target.setObservedAt(observedAt(source));
        target.setReceivedAt(Instant.now());
        target.setStatus(observationStatus(source));
        target.setRawResourceJson(fhirContext.newJsonParser().encodeResourceToString(source));
        target.setProcessingStatus(DomainEnums.ProcessingStatus.RECEIVED);
        target = observations.save(target);

        Map<String, Double> features = FhirFeatureMapper.extract(source);
        log.info("FHIR vitals received | patient=\"{}\" (localId={}, fhirPatientId={}) | observation={} v{} | observedAt={} | vitals={}",
                patient.displayName(), patient.getId(), patient.getFhirPatientId(),
                fhirId, version, target.getObservedAt(), features);
        if (features.isEmpty()) {
            log.warn("FHIR observation {} for patient \"{}\" has no recognized vital components and was ignored",
                    fhirId, patient.displayName());
            target.setProcessingStatus(DomainEnums.ProcessingStatus.IGNORED);
            target.setProcessingError("Observation contained no recognized model feature components");
            observations.save(target);
            return new PersistResult(true, false);
        }

        try {
            riskAssessmentService.assess(patient.getId(), features, target);
            target.setProcessingStatus(DomainEnums.ProcessingStatus.PROCESSED);
            target.setProcessingError(null);
            observations.save(target);
            return new PersistResult(true, true);
        } catch (Exception ex) {
            target.setProcessingStatus(DomainEnums.ProcessingStatus.FAILED);
            target.setProcessingError(trim(ex.getMessage()));
            observations.save(target);
            throw ex;
        }
    }

    private Patient resolvePatient(Observation source) {
        if (!source.hasSubject() || !source.getSubject().hasReference()) return null;
        String reference = source.getSubject().getReference();
        String fhirId = reference.substring(reference.lastIndexOf('/') + 1);
        return patients.findByFhirPatientId(fhirId).orElse(null);
    }

    private Encounter resolveEncounter(Observation source, Patient patient) {
        if (source.hasEncounter() && source.getEncounter().hasReference()) {
            String reference = source.getEncounter().getReference();
            String fhirId = reference.substring(reference.lastIndexOf('/') + 1);
            Encounter encounter = encounters.findByFhirEncounterId(fhirId).orElse(null);
            if (encounter != null) return encounter;
        }
        return encounters.findByPatientAndStatus(
                patient.getId(), DomainEnums.EncounterStatus.ADMITTED).stream().findFirst().orElse(null);
    }

    private Instant observedAt(Observation source) {
        Date date = source.hasEffectiveDateTimeType() ? source.getEffectiveDateTimeType().getValue() : null;
        return date == null ? Instant.now() : date.toInstant();
    }

    private ObservationStatus observationStatus(Observation source) {
        if (source.getStatus() == null) return ObservationStatus.PRELIMINARY;
        return switch (source.getStatus()) {
            case PRELIMINARY -> ObservationStatus.PRELIMINARY;
            case FINAL -> ObservationStatus.FINAL;
            case AMENDED, CORRECTED -> ObservationStatus.AMENDED;
            case ENTEREDINERROR -> ObservationStatus.ENTERED_IN_ERROR;
            default -> ObservationStatus.PRELIMINARY;
        };
    }

    private String trim(String message) {
        if (message == null) return "Automatic assessment failed";
        return message.length() <= 1000 ? message : message.substring(0, 1000);
    }

    public record PersistResult(boolean imported, boolean assessed) {}
    /** unlinkedPatients = patients that do not yet have a synced FHIR identity (their data cannot arrive). */
    public record SyncResult(int importedObservations, int assessmentsCreated, int failedObservations,
                             int unlinkedPatients) {
        public SyncResult(int importedObservations, int assessmentsCreated, int failedObservations) {
            this(importedObservations, assessmentsCreated, failedObservations, 0);
        }
    }
}
