package com.vig.sewa.ml;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record PredictionResult(double riskScore, String riskLevel, boolean highRisk, String modelVersion, String featureSchemaVersion, Instant predictedAt, Map<String, Double> features, List<String> imputedFeatures) {
    public double riskScorePercent() { return riskScore * 100.0; }
    public double completenessRatio() { return (double) (features.size() - imputedFeatures.size()) / features.size(); }
}
