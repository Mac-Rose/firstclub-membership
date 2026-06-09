package com.firstclub.membership.pattern.state;

import com.firstclub.membership.domain.entity.Plan;
import com.firstclub.membership.domain.entity.Subscription;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import com.firstclub.membership.exception.InvalidStateTransitionException;
import lombok.extern.slf4j.Slf4j;

/**
 * Cancelled state — the user has voluntarily cancelled the subscription.
 * This is a terminal state.  The user must create a new subscription to rejoin.
 */
@Slf4j
public class CancelledState implements SubscriptionState {

    @Override
    public SubscriptionStatus getStatus() {
        return SubscriptionStatus.CANCELLED;
    }

    @Override
    public void activate(Subscription subscription) {
        throw new InvalidStateTransitionException("Cannot reactivate a CANCELLED subscription — please create a new subscription");
    }

    @Override
    public void cancel(Subscription subscription) {
        throw new InvalidStateTransitionException("Subscription is already CANCELLED");
    }

    @Override
    public void expire(Subscription subscription) {
        throw new InvalidStateTransitionException("Cannot expire a CANCELLED subscription");
    }

    @Override
    public void renew(Subscription subscription, Plan currentPlan) {
        throw new InvalidStateTransitionException("Cannot renew a CANCELLED subscription — please create a new subscription");
    }

    @Override
    public void upgrade(Subscription subscription, Plan newPlan) {
        throw new InvalidStateTransitionException("Cannot upgrade a CANCELLED subscription");
    }

    @Override
    public void downgrade(Subscription subscription, Plan newPlan) {
        throw new InvalidStateTransitionException("Cannot downgrade a CANCELLED subscription");
    }
}
