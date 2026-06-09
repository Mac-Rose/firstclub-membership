package com.firstclub.membership.pattern.state;

import com.firstclub.membership.domain.entity.Plan;
import com.firstclub.membership.domain.entity.Subscription;
import com.firstclub.membership.domain.enums.SubscriptionStatus;

/**
 * <strong>State Pattern</strong> — defines the behaviour available in each
 * subscription lifecycle state.
 * <p>
 * Each concrete state decides which transitions are legal and how they
 * mutate the {@link Subscription} entity.  Invalid transitions throw
 * {@link com.firstclub.membership.exception.InvalidStateTransitionException}.
 * <p>
 * States are stateless singletons — all mutable context lives in the entity.
 */
public interface SubscriptionState {

    /** The status enum value this state represents. */
    SubscriptionStatus getStatus();

    /** Activate or reactivate the subscription. */
    void activate(Subscription subscription);

    /** User-initiated cancellation. */
    void cancel(Subscription subscription);

    /** System-triggered expiration (end date reached). */
    void expire(Subscription subscription);

    /** Renew the subscription (extend end date). */
    void renew(Subscription subscription, Plan currentPlan);

    /** Upgrade to a higher plan. */
    void upgrade(Subscription subscription, Plan newPlan);

    /** Downgrade to a lower plan. */
    void downgrade(Subscription subscription, Plan newPlan);
}
