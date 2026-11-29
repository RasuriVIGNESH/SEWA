package com.vig.sewa.shared.error;

import org.springframework.http.HttpStatus;

public final class ResourceNotFoundException extends DomainException {
    public ResourceNotFoundException(String resource, Object id) { super(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", resource + " was not found: " + id); }
}
