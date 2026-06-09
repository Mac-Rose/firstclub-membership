package com.firstclub.membership.pattern.state;

import com.firstclub.membership.domain.entity.Plan;
import com.firstclub.membership.domain.entity.Subscription;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import com.firstclub.membership.exception.InvalidStateTransitionException;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;

/**
 * Active state — the subscription is fully usable.
 * <p>
 * Allowed transitions: cancel, expire (→ GRACE_PERIOD), upgrade, downgrade, renew.
 */
@Slf4j
public class ActiveState implements SubscriptionState {

    @Override
    public SubscriptionStatus getStatus() {
        return SubscriptionStatus.ACTIVE;
    }

    @Override
    public void activate(Subscription subscription) {
        throw new InvalidStateTransitionException("Subscription is already ACTIVE");
    }

    @Override
    public void cancel(Subscription subscription) {
        log.info("Cancelling active subscription {}", subscription.getId());
        subscription.setStatus(SubscriptionStatus.CANCELLED);
        subscription.setAutoRenew(false);
    }

    @Override
    public void expire(Subscription subscription) {
        log.info("Active subscription {} entering GRACE_PERIOD", subscription.getId());
        subscription.setStatus(SubscriptionStatus.GRACE_PERIOD);
    }

    @Override
    public void renew(Subscription subscription, Plan currentPlan) {
        LocalDate newEnd = subscription.getEndDate().plusDays(currentPlan.getDurationDays());
        log.info("Renewing active subscription {} — new endDate={}", subscription.getId(), newEnd);
        subscription.setEndDate(newEnd);
    }

    @Override
    public void upgrade(Subscription subscription, Plan newPlan) {
        log.info("Upgrading subscription {} to plan {}", subscription.getId(), newPlan.getName());
        subscription.setPlan(newPlan);
        // Extend end date from today based on new plan duration
        subscription.setEndDate(LocalDate.now().plusDays(newPlan.getDurationDays()));
    }

    @Override
    public void downgrade(Subscription subscription, Plan newPlan) {
        log.info("Downgrading subscription {} to plan {}", subscription.getId(), newPlan.getName());
        subscription.setPlan(newPlan);
        // Keep current end date — user paid for the current period
    }
}
