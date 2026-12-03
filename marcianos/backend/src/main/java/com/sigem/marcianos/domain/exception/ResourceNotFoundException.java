package com.sigem.marcianos.domain.exception;

/**
 * Thrown when a requested domain aggregate does not exist.
 */
public class ResourceNotFoundException extends DomainException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
