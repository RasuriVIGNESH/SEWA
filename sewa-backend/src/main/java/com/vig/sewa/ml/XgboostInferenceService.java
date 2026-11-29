package com.vig.sewa.ml;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import ml.dmlc.xgboost4j.java.Booster;
import ml.dmlc.xgboost4j.java.DMatrix;
import ml.dmlc.xgboost4j.java.XGBoost;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import java.io.InputStream;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class XgboostInferenceService {
    @Value("${sewa.model.path}") private Resource modelResource;
    @Value("${sewa.model.medians}") private Resource mediansResource;
    @Value("${sewa.model.version}") private String modelVersion;
    @Value("${sewa.model.threshold}") private double threshold;
    private Booster booster;
    private Map<String, Double> medians;

    @PostConstruct
    void load() {
        try (InputStream model = modelResource.getInputStream(); InputStream mediansJson = mediansResource.getInputStream()) {
            booster = XGBoost.loadModel(model);
            var mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            medians = mapper.readValue(mediansJson, mapper.getTypeFactory().constructMapType(Map.class, String.class, Double.class));
            for (String feature : ModelFeatureSchema.FEATURES) if (!medians.containsKey(feature)) throw new IllegalStateException("Missing median for " + feature);
            log.info("Loaded XGBoost model version={} features={}", modelVersion, ModelFeatureSchema.SIZE);
        } catch (Exception ex) { throw new IllegalStateException("Unable to load sepsis model", ex); }
    }

    public PredictionResult predict(Map<String, Double> rawFeatures) {
        if (booster == null) throw new IllegalStateException("Sepsis model is not loaded");
        List<Float> vector = new ArrayList<>(ModelFeatureSchema.SIZE);
        List<String> imputed = new ArrayList<>();
        Map<String, Double> used = new LinkedHashMap<>();
        for (String feature : ModelFeatureSchema.FEATURES) {
            Double value = rawFeatures.get(feature);
            if (value == null || !Double.isFinite(value)) { value = medians.get(feature); imputed.add(feature); }
            used.put(feature, value); vector.add(value.floatValue());
        }
        try {
            float[] row = new float[vector.size()];
            for (int i = 0; i < vector.size(); i++) row[i] = vector.get(i);
            DMatrix matrix = new DMatrix(row, 1, ModelFeatureSchema.SIZE, Float.NaN);
            try {
                double score = Math.max(0.0, Math.min(1.0, booster.predict(matrix)[0][0]));
                String level = score >= threshold ? "HIGH" : score >= 0.30 ? "MODERATE" : "LOW";
                return new PredictionResult(score, level, score >= threshold, modelVersion, ModelFeatureSchema.VERSION, Instant.now(), used, imputed);
            } finally {
                matrix.dispose();
            }
        } catch (Exception ex) { throw new IllegalStateException("Sepsis model inference failed", ex); }
    }
}
