package com.vig.sewa.clinical.fhir;

import org.hl7.fhir.r4.model.Observation;

import java.util.LinkedHashMap;
import java.util.Map;

/** Converts the ICU simulator's Observation components into the XGBoost feature schema. */
public final class FhirFeatureMapper {
    private static final Map<String, String> CODE_TO_FEATURE = Map.ofEntries(
            Map.entry("8867-4", "HR"), Map.entry("59408-5", "O2Sat"),
            Map.entry("8310-5", "Temp"), Map.entry("8480-6", "SBP"),
            Map.entry("8478-0", "MAP"), Map.entry("8462-4", "DBP"),
            Map.entry("9279-1", "Resp"), Map.entry("19889-5", "EtCO2"),
            Map.entry("1927-5", "BaseExcess"), Map.entry("1963-0", "HCO3"),
            Map.entry("19994-3", "FiO2"), Map.entry("11558-4", "pH"),
            Map.entry("11557-6", "PaCO2"), Map.entry("2708-6", "SaO2"),
            Map.entry("1920-8", "AST"), Map.entry("3094-0", "BUN"),
            Map.entry("6768-6", "Alkalinephos"), Map.entry("17861-6", "Calcium"),
            Map.entry("2075-0", "Chloride"), Map.entry("2160-0", "Creatinine"),
            Map.entry("1968-9", "Bilirubin_direct"), Map.entry("2339-0", "Glucose"),
            Map.entry("2524-7", "Lactate"), Map.entry("19123-9", "Magnesium"),
            Map.entry("2777-1", "Phosphate"), Map.entry("2823-3", "Potassium"),
            Map.entry("1975-4", "Bilirubin_total"), Map.entry("10839-9", "TroponinI"),
            Map.entry("4544-3", "Hct"), Map.entry("718-7", "Hgb"),
            Map.entry("3173-2", "PTT"), Map.entry("6690-2", "WBC"),
            Map.entry("3255-7", "Fibrinogen"), Map.entry("777-3", "Platelets"),
            Map.entry("30525-0", "Age"), Map.entry("76689-9", "Gender"),
            Map.entry("ICU-LOS", "ICULOS")
    );

    private FhirFeatureMapper() {}

    public static Map<String, Double> extract(Observation observation) {
        Map<String, Double> result = new LinkedHashMap<>();
        for (Observation.ObservationComponentComponent component : observation.getComponent()) {
            if (!component.hasCode() || !component.hasValueQuantity()
                    || !component.getValueQuantity().hasValue()) continue;
            String feature = component.getCode().getCoding().stream()
                    .map(coding -> coding.getCode())
                    .filter(CODE_TO_FEATURE::containsKey)
                    .map(CODE_TO_FEATURE::get)
                    .findFirst().orElse(null);
            if (feature != null) result.put(feature, component.getValueQuantity().getValue().doubleValue());
        }
        return result;
    }
}
