package com.firstclub.membership.domain.enums;

/**
 * Lifecycle states for a {@link com.firstclub.membership.domain.entity.Subscription}.
 * Transitions are governed by the State Pattern implementation.
 */
public enum SubscriptionStatus {
    ACTIVE,
    GRACE_PERIOD,
    CANCELLED,
    EXPIRED
}
