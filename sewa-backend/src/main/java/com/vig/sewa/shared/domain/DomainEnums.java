package com.vig.sewa.shared.domain;

public final class DomainEnums {
    private DomainEnums() {}
    public enum EncounterStatus { ADMITTED, DISCHARGED, TRANSFERRED, CANCELLED }
    public enum ObservationStatus { PRELIMINARY, FINAL, AMENDED, ENTERED_IN_ERROR }
    public enum ProcessingStatus { RECEIVED, PROCESSED, FAILED, IGNORED }
    public enum RiskLevel { LOW, MODERATE, HIGH, DATA_INSUFFICIENT }
    public enum AlertType { NEW_HIGH_RISK, RAPID_RISK_INCREASE, PERSISTENT_HIGH_RISK }
    public enum AlertSeverity { WARNING, URGENT, EMERGENCY }
    public enum AlertStatus { OPEN, ACKNOWLEDGED, RESOLVED, DISMISSED }
}
