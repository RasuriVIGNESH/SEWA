package com.vig.sewa.shared.error;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(DomainException.class)
    ResponseEntity<ApiError> domain(DomainException ex, HttpServletRequest req) { return ResponseEntity.status(ex.status()).body(ApiError.of(ex.status().value(), ex.code(), ex.getMessage(), req.getRequestURI())); }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiError> validation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        var errors = ex.getBindingResult().getFieldErrors().stream().collect(Collectors.toMap(e -> e.getField(), e -> e.getDefaultMessage() == null ? "Invalid value" : e.getDefaultMessage(), (a,b) -> a));
        return ResponseEntity.badRequest().body(new ApiError(java.time.Instant.now(), 400, "VALIDATION_ERROR", "Request validation failed", req.getRequestURI(), errors));
    }
    @ExceptionHandler({ConstraintViolationException.class, IllegalArgumentException.class})
    ResponseEntity<ApiError> badRequest(Exception ex, HttpServletRequest req) { return ResponseEntity.badRequest().body(ApiError.of(400, "BAD_REQUEST", ex.getMessage(), req.getRequestURI())); }
    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ApiError> conflict(DataIntegrityViolationException ex, HttpServletRequest req) { return ResponseEntity.status(HttpStatus.CONFLICT).body(ApiError.of(409, "DATA_INTEGRITY_ERROR", "The requested change violates a data constraint", req.getRequestURI())); }
    @ExceptionHandler(FhirUnavailableException.class)
    ResponseEntity<ApiError> fhirUnavailable(FhirUnavailableException ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(ApiError.of(503, "FHIR_UNAVAILABLE", ex.getMessage(), req.getRequestURI()));
    }
    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiError> unexpected(Exception ex, HttpServletRequest req) { return ResponseEntity.status(500).body(ApiError.of(500, "INTERNAL_ERROR", "An unexpected server error occurred", req.getRequestURI())); }
}
