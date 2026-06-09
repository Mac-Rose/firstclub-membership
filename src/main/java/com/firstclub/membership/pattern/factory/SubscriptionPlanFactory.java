package com.firstclub.membership.pattern.factory;

import com.firstclub.membership.domain.entity.Plan;
import com.firstclub.membership.domain.entity.Subscription;
import com.firstclub.membership.domain.entity.Tier;
import com.firstclub.membership.domain.entity.User;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * <strong>Factory Method Pattern</strong> — creates a properly initialised
 * {@link Subscription} entity based on the selected {@link Plan}.
 * <p>
 * Centralises the calculation of start/end dates, default status, and
 * initial tier assignment.  If a new plan type with custom initialisation
 * logic is added, it only needs to be handled here.
 */
@Slf4j
@Component
public class SubscriptionPlanFactory {

    /**
     * Creates a new subscription for the given user, plan, and starting tier.
     *
     * @param user         the subscribing user
     * @param plan         the selected plan
     * @param startingTier the tier the user qualifies for at subscription time
     * @return a fully initialised (but not yet persisted) Subscription entity
     */
    public Subscription createSubscription(User user, Plan plan, Tier startingTier) {
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(plan.getDurationDays());

        Subscription subscription = Subscription.builder()
                .user(user)
                .plan(plan)
                .tier(startingTier)
                .status(SubscriptionStatus.ACTIVE)
                .startDate(startDate)
                .endDate(endDate)
                .autoRenew(true)
                .build();

        log.info("Factory created subscription: user={}, plan={}, tier={}, endDate={}",
                 user.getId(), plan.getName(), startingTier.getName(), endDate);

        return subscription;
    }
}
