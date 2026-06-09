package com.firstclub.membership.exception;

/**
 * Thrown when an invalid subscription state transition is attempted.
 * Governed by the State Pattern.
 */
public class InvalidStateTransitionException extends RuntimeException {

    public InvalidStateTransitionException(String message) {
        super(message);
    }
}
