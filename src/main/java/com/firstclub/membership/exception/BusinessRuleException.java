package com.firstclub.membership.exception;

/**
 * Thrown when a business rule is violated (e.g., user already has an active subscription).
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
