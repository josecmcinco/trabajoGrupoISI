package com.sigem.marcianos.domain.exception;

/**
 * Thrown when a service precondition fails prior to mutating domain state.
 */
public class PreconditionViolationException extends DomainException {

    public PreconditionViolationException(String message) {
        super(message);
    }
}
