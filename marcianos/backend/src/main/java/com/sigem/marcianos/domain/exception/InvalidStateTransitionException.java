package com.sigem.marcianos.domain.exception;

/**
 * Thrown when an event is invoked on an object whose current DTE state
 * does not permit the transition.
 */
public class InvalidStateTransitionException extends DomainException {

    public InvalidStateTransitionException(String message) {
        super(message);
    }
}
