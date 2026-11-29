package com.vig.sewa.clinical.observation.api;

import ca.uhn.fhir.context.FhirContext;
import com.vig.sewa.clinical.fhir.FhirFeatureMapper;
import com.vig.sewa.clinical.observation.domain.ClinicalObservation;
import com.vig.sewa.clinical.observation.infrastructure.ClinicalObservationRepository;
import lombok.RequiredArgsConstructor;
import org.hl7.fhir.r4.model.Observation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/patients/{patientId}/vitals")
@RequiredArgsConstructor
public class ClinicalObservationController {
    private final ClinicalObservationRepository observations;
    private final FhirContext fhirContext;

    @GetMapping("/latest")
    public ResponseEntity<VitalResponse> latest(@PathVariable Long patientId) {
        return observations.findTopByPatientIdOrderByObservedAtDesc(patientId)
                .map(observation -> ResponseEntity.ok(toResponse(observation)))
                .orElseGet(() -> ResponseEntity.noContent().build()); // 204: no observations yet
    }

    @GetMapping
    public List<VitalResponse> recent(@PathVariable Long patientId) {
        return observations.findTop20ByPatientIdOrderByObservedAtDesc(patientId)
                .stream().map(this::toResponse).toList();
    }

    private VitalResponse toResponse(ClinicalObservation observation) {
        Map<String, Double> features = Map.of();
        try {
            Observation resource = fhirContext.newJsonParser()
                    .parseResource(Observation.class, observation.getRawResourceJson());
            features = FhirFeatureMapper.extract(resource);
        } catch (Exception ignored) {
            // The raw FHIR document remains available through the observation record.
        }
        return new VitalResponse(observation.getId(), observation.getFhirObservationId(),
                observation.getObservedAt(), observation.getReceivedAt(),
                observation.getEncounter() == null ? null : observation.getEncounter().getId(),
                observation.getProcessingStatus().name(), features);
    }

    public record VitalResponse(Long id, String fhirObservationId, Instant observedAt,
                                Instant receivedAt, Long encounterId, String processingStatus,
                                Map<String, Double> features) {}
}