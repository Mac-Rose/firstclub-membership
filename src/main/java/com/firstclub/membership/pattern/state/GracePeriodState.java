package com.firstclub.membership.pattern.state;

import com.firstclub.membership.domain.entity.Plan;
import com.firstclub.membership.domain.entity.Subscription;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import com.firstclub.membership.exception.InvalidStateTransitionException;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;

/**
 * Grace-period state — the subscription has expired but the user has a
 * short window to renew before it becomes fully expired.
 * <p>
 * Allowed transitions: renew (→ ACTIVE), expire (→ EXPIRED).
 */
@Slf4j
public class GracePeriodState implements SubscriptionState {

    @Override
    public SubscriptionStatus getStatus() {
        return SubscriptionStatus.GRACE_PERIOD;
    }

    @Override
    public void activate(Subscription subscription) {
        throw new InvalidStateTransitionException("Cannot directly activate from GRACE_PERIOD — use renew instead");
    }

    @Override
    public void cancel(Subscription subscription) {
        log.info("Cancelling subscription {} in grace period", subscription.getId());
        subscription.setStatus(SubscriptionStatus.CANCELLED);
        subscription.setAutoRenew(false);
    }

    @Override
    public void expire(Subscription subscription) {
        log.info("Grace period expired for subscription {}", subscription.getId());
        subscription.setStatus(SubscriptionStatus.EXPIRED);
        subscription.setAutoRenew(false);
    }

    @Override
    public void renew(Subscription subscription, Plan currentPlan) {
        log.info("Renewing subscription {} from grace period", subscription.getId());
        subscription.setStatus(SubscriptionStatus.ACTIVE);
        subscription.setEndDate(LocalDate.now().plusDays(currentPlan.getDurationDays()));
    }

    @Override
    public void upgrade(Subscription subscription, Plan newPlan) {
        throw new InvalidStateTransitionException("Cannot upgrade during GRACE_PERIOD — renew first");
    }

    @Override
    public void downgrade(Subscription subscription, Plan newPlan) {
        throw new InvalidStateTransitionException("Cannot downgrade during GRACE_PERIOD — renew first");
    }
}
