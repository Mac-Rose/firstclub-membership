package com.firstclub.membership.pattern.state;

import com.firstclub.membership.domain.entity.Plan;
import com.firstclub.membership.domain.entity.Subscription;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import com.firstclub.membership.exception.InvalidStateTransitionException;
import lombok.extern.slf4j.Slf4j;

/**
 * Expired state — the subscription's grace period has also lapsed.
 * This is a terminal state.  The user must create a new subscription.
 */
@Slf4j
public class ExpiredState implements SubscriptionState {

    @Override
    public SubscriptionStatus getStatus() {
        return SubscriptionStatus.EXPIRED;
    }

    @Override
    public void activate(Subscription subscription) {
        throw new InvalidStateTransitionException("Cannot reactivate an EXPIRED subscription — please create a new subscription");
    }

    @Override
    public void cancel(Subscription subscription) {
        throw new InvalidStateTransitionException("Cannot cancel an EXPIRED subscription");
    }

    @Override
    public void expire(Subscription subscription) {
        throw new InvalidStateTransitionException("Subscription is already EXPIRED");
    }

    @Override
    public void renew(Subscription subscription, Plan currentPlan) {
        throw new InvalidStateTransitionException("Cannot renew an EXPIRED subscription — please create a new subscription");
    }

    @Override
    public void upgrade(Subscription subscription, Plan newPlan) {
        throw new InvalidStateTransitionException("Cannot upgrade an EXPIRED subscription");
    }

    @Override
    public void downgrade(Subscription subscription, Plan newPlan) {
        throw new InvalidStateTransitionException("Cannot downgrade an EXPIRED subscription");
    }
}
