package com.sigem.marcianos.domain.exception;

/**
 * Base exception for all OO-Method domain violations (preconditions,
 * integrity rules, and state machine transition blocks).
 */
public abstract class DomainException extends RuntimeException {

    protected DomainException(String message) {
        super(message);
    }
}
