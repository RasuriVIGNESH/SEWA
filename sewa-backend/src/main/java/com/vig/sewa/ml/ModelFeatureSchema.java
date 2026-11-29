package com.vig.sewa.ml;

import java.util.List;

public final class ModelFeatureSchema {
    private ModelFeatureSchema() {}
    public static final String VERSION = "sepsis-features-v1";
    public static final List<String> FEATURES = List.of("HR","O2Sat","Temp","SBP","MAP","DBP","Resp","EtCO2","BaseExcess","HCO3","FiO2","pH","PaCO2","SaO2","AST","BUN","Alkalinephos","Calcium","Chloride","Creatinine","Bilirubin_direct","Glucose","Lactate","Magnesium","Phosphate","Potassium","Bilirubin_total","TroponinI","Hct","Hgb","PTT","WBC","Fibrinogen","Platelets","Age","Gender");
    public static final int SIZE = FEATURES.size();
}
