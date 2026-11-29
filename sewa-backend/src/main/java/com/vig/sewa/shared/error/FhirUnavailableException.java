package com.vig.sewa.shared.error;

/** Indicates that the local backend cannot currently reach the configured HAPI FHIR server. */
public class FhirUnavailableException extends RuntimeException {
    public FhirUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
