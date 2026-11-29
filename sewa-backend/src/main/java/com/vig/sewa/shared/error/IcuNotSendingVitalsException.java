package com.vig.sewa.shared.error;

import org.springframework.http.HttpStatus;

/**
 * FHIR is reachable, but the ICU is not connected or has stopped sending vitals.
 * Uses 424 (not 503) so the frontend can tell it apart from "FHIR offline".
 */
public final class IcuNotSendingVitalsException extends DomainException {
    public static final String CODE = "ICU_NOT_SENDING_VITALS";

    public IcuNotSendingVitalsException(String message) {
        super(HttpStatus.FAILED_DEPENDENCY, CODE, message);
    }
}