package com.vig.sewa.ml.api;

import com.vig.sewa.ml.application.RiskAssessmentService;
import com.vig.sewa.ml.infrastructure.RiskAssessmentRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/patients/{patientId}/assessments")
public class RiskAssessmentController {
    private final RiskAssessmentService service; private final RiskAssessmentRepository assessments;
    public RiskAssessmentController(RiskAssessmentService service, RiskAssessmentRepository assessments) { this.service=service; this.assessments=assessments; }
    @PostMapping Response assess(@PathVariable Long patientId,@Valid @RequestBody Request request) { return toResponse(service.assess(patientId,request.features())); }
    @GetMapping("/latest")
    ResponseEntity<Response> latest(@PathVariable Long patientId) {
        return assessments.findTopByPatientIdOrderByCreatedAtDesc(patientId)
                .map(a -> ResponseEntity.ok(toResponse(a)))
                .orElseGet(() -> ResponseEntity.noContent().build()); // 204: no assessment yet
    }
    @GetMapping List<Response> history(@PathVariable Long patientId) { return assessments.findTop20ByPatientIdOrderByCreatedAtDesc(patientId).stream().map(this::toResponse).toList(); }
    private Response toResponse(com.vig.sewa.ml.domain.RiskAssessment a) { return new Response(a.getId(),a.getPatient().getId(),a.getRiskScore(),a.getRiskScorePercent(),a.getRiskLevel().name(),a.isSepsisFlag(),a.getModelVersion(),a.getFeatureSchemaVersion(),a.getCreatedAt(),a.getFeatureSnapshot().getCompletenessRatio()); }
    public record Request(@NotEmpty Map<String,Double> features) {}
    public record Response(Long id,Long patientId,double riskScore,double riskScorePercent,String riskLevel,boolean sepsisFlag,String modelVersion,String featureSchemaVersion,Instant createdAt,double completenessRatio) {}
}