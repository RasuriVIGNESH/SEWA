package com.vig.sewa.monitoring.api;

import com.vig.sewa.ml.XgboostInferenceService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/monitoring")
public class MonitoringController {
    private final XgboostInferenceService inference;
    public MonitoringController(XgboostInferenceService inference) { this.inference = inference; }
    @PostMapping("/score")
    public ResponseEntity<ScoreResponse> score(@Valid @RequestBody ScoreRequest request) {
        var result = inference.predict(request.features());
        return ResponseEntity.ok(new ScoreResponse(result.riskScore(), result.riskScorePercent(), result.riskLevel(), result.highRisk(), result.modelVersion(), result.featureSchemaVersion(), result.completenessRatio(), result.imputedFeatures()));
    }
    public record ScoreRequest(@NotEmpty Map<String, Double> features) {}
    public record ScoreResponse(double riskScore, double riskScorePercent, String riskLevel, boolean highRisk, String modelVersion, String featureSchemaVersion, double completenessRatio, java.util.List<String> imputedFeatures) {}
}
