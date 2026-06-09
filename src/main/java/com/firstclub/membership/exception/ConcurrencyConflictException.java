package com.firstclub.membership.exception;

/**
 * Thrown when an optimistic locking conflict occurs (concurrent modification).
 */
public class ConcurrencyConflictException extends RuntimeException {

    public ConcurrencyConflictException(String message) {
        super(message);
    }

    public ConcurrencyConflictException(String message, Throwable cause) {
        super(message, cause);
    }
}
