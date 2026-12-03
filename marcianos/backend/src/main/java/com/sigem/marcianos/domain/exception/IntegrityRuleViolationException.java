package com.sigem.marcianos.domain.exception;

/**
 * Thrown when a static or dynamic domain integrity rule is violated.
 */
public class IntegrityRuleViolationException extends DomainException {

    public IntegrityRuleViolationException(String message) {
        super(message);
    }
}
