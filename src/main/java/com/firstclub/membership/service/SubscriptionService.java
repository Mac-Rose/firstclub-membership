package com.firstclub.membership.service;

import com.firstclub.membership.domain.entity.Plan;
import com.firstclub.membership.domain.entity.Subscription;
import com.firstclub.membership.domain.entity.Tier;
import com.firstclub.membership.domain.entity.User;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import com.firstclub.membership.dto.request.ChangePlanRequest;
import com.firstclub.membership.dto.request.SubscribeRequest;
import com.firstclub.membership.dto.response.SubscriptionResponse;
import com.firstclub.membership.exception.BusinessRuleException;
import com.firstclub.membership.exception.ConcurrencyConflictException;
import com.firstclub.membership.exception.ResourceNotFoundException;
import com.firstclub.membership.pattern.factory.SubscriptionPlanFactory;
import com.firstclub.membership.pattern.state.SubscriptionState;
import com.firstclub.membership.pattern.state.SubscriptionStateResolver;
import com.firstclub.membership.repository.SubscriptionRepository;
import com.firstclub.membership.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Core subscription management service.
 * <p>
 * Integrates:
 * <ul>
 *   <li><strong>State Pattern</strong> — lifecycle transitions via {@link SubscriptionStateResolver}</li>
 *   <li><strong>Factory Method</strong> — subscription creation via {@link SubscriptionPlanFactory}</li>
 *   <li><strong>Optimistic Locking</strong> — {@code @Version} on Subscription prevents race conditions</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;
    private final PlanService planService;
    private final TierEvaluationService tierEvaluationService;
    private final SubscriptionPlanFactory subscriptionPlanFactory;
    private final SubscriptionStateResolver stateResolver;

    /**
     * Subscribe a user to a plan.
     * The user starts at the tier determined by the evaluation engine.
     */
    @Transactional
    public SubscriptionResponse subscribe(SubscribeRequest request) {
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User", request.userId()));
        Plan plan = planService.getPlanEntityById(request.planId());

        // Guard: user cannot have an existing active or grace-period subscription
        Optional<Subscription> existing = subscriptionRepository.findActiveOrGraceByUserId(
                user.getId(), List.of(SubscriptionStatus.ACTIVE, SubscriptionStatus.GRACE_PERIOD));
        if (existing.isPresent()) {
            throw new BusinessRuleException(
                    "User already has an active subscription (id=" + existing.get().getId() + "). " +
                    "Cancel or let it expire before subscribing again.");
        }

        // Evaluate starting tier via Strategy Pattern
        Tier startingTier = tierEvaluationService.evaluateTier(user.getId());

        // Create subscription via Factory Method Pattern
        Subscription subscription = subscriptionPlanFactory.createSubscription(user, plan, startingTier);
        subscription = subscriptionRepository.save(subscription);

        log.info("Created subscription {} for user {} on plan {} at tier {}",
                 subscription.getId(), user.getId(), plan.getName(), startingTier.getTierLevel());

        return SubscriptionResponse.from(subscription);
    }

    /**
     * Upgrade the subscription to a higher plan.
     * Uses the State Pattern to validate the transition.
     */
    @Transactional
    public SubscriptionResponse upgradePlan(Long userId, ChangePlanRequest request) {
        Subscription subscription = getActiveSubscription(userId);
        Plan newPlan = planService.getPlanEntityById(request.newPlanId());

        if (newPlan.getPrice().compareTo(subscription.getPlan().getPrice()) <= 0) {
            throw new BusinessRuleException("Upgrade requires a plan with a higher price. Use downgrade instead.");
        }

        try {
            SubscriptionState state = stateResolver.resolve(subscription.getStatus());
            state.upgrade(subscription, newPlan);
            subscription = subscriptionRepository.save(subscription);
            log.info("Upgraded subscription {} to plan {}", subscription.getId(), newPlan.getName());
            return SubscriptionResponse.from(subscription);
        } catch (ObjectOptimisticLockingFailureException e) {
            throw new ConcurrencyConflictException(
                    "Subscription was modified concurrently — please retry", e);
        }
    }

    /**
     * Downgrade the subscription to a lower plan.
     * Uses the State Pattern to validate the transition.
     */
    @Transactional
    public SubscriptionResponse downgradePlan(Long userId, ChangePlanRequest request) {
        Subscription subscription = getActiveSubscription(userId);
        Plan newPlan = planService.getPlanEntityById(request.newPlanId());

        if (newPlan.getPrice().compareTo(subscription.getPlan().getPrice()) >= 0) {
            throw new BusinessRuleException("Downgrade requires a plan with a lower price. Use upgrade instead.");
        }

        try {
            SubscriptionState state = stateResolver.resolve(subscription.getStatus());
            state.downgrade(subscription, newPlan);
            subscription = subscriptionRepository.save(subscription);
            log.info("Downgraded subscription {} to plan {}", subscription.getId(), newPlan.getName());
            return SubscriptionResponse.from(subscription);
        } catch (ObjectOptimisticLockingFailureException e) {
            throw new ConcurrencyConflictException(
                    "Subscription was modified concurrently — please retry", e);
        }
    }

    /**
     * Cancel the subscription. State Pattern enforces valid transitions.
     */
    @Transactional
    public SubscriptionResponse cancel(Long userId) {
        Subscription subscription = getActiveSubscription(userId);

        try {
            SubscriptionState state = stateResolver.resolve(subscription.getStatus());
            state.cancel(subscription);
            subscription = subscriptionRepository.save(subscription);
            log.info("Cancelled subscription {} for user {}", subscription.getId(), userId);
            return SubscriptionResponse.from(subscription);
        } catch (ObjectOptimisticLockingFailureException e) {
            throw new ConcurrencyConflictException(
                    "Subscription was modified concurrently — please retry", e);
        }
    }

    /**
     * Renew the subscription (extend end date by plan duration).
     */
    @Transactional
    public SubscriptionResponse renew(Long userId) {
        Subscription subscription = getActiveOrGraceSubscription(userId);

        try {
            SubscriptionState state = stateResolver.resolve(subscription.getStatus());
            state.renew(subscription, subscription.getPlan());
            subscription = subscriptionRepository.save(subscription);
            log.info("Renewed subscription {} for user {}", subscription.getId(), userId);
            return SubscriptionResponse.from(subscription);
        } catch (ObjectOptimisticLockingFailureException e) {
            throw new ConcurrencyConflictException(
                    "Subscription was modified concurrently — please retry", e);
        }
    }

    /**
     * Get the user's current subscription details.
     */
    @Transactional(readOnly = true)
    public SubscriptionResponse getSubscription(Long userId) {
        Subscription subscription = getActiveOrGraceSubscription(userId);
        return SubscriptionResponse.from(subscription);
    }

    /**
     * Get all subscriptions for a user (including cancelled/expired history).
     */
    @Transactional(readOnly = true)
    public List<SubscriptionResponse> getSubscriptionHistory(Long userId) {
        return subscriptionRepository.findAllByUserId(userId).stream()
                .map(SubscriptionResponse::from)
                .toList();
    }

    /**
     * Update the tier on an existing subscription (called by the async tier-evaluation flow).
     * Wrapped in its own transaction with optimistic lock handling.
     */
    @Transactional
    public void updateSubscriptionTier(Long userId, Tier newTier) {
        Optional<Subscription> subOpt = subscriptionRepository.findByUserIdAndStatus(
                userId, SubscriptionStatus.ACTIVE);
        if (subOpt.isEmpty()) {
            log.debug("No active subscription for user {} — skipping tier update", userId);
            return;
        }

        Subscription subscription = subOpt.get();
        if (subscription.getTier().getTierLevel() == newTier.getTierLevel()) {
            log.debug("Tier unchanged for user {} — still {}", userId, newTier.getTierLevel());
            return;
        }

        try {
            subscription.setTier(newTier);
            subscriptionRepository.save(subscription);
            log.info("Updated subscription {} tier to {}", subscription.getId(), newTier.getTierLevel());
        } catch (ObjectOptimisticLockingFailureException e) {
            throw new ConcurrencyConflictException(
                    "Concurrent tier update for subscription " + subscription.getId(), e);
        }
    }

    // ── helpers ──────────────────────────────────────────────────────────

    private Subscription getActiveSubscription(Long userId) {
        return subscriptionRepository.findByUserIdAndStatus(userId, SubscriptionStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No active subscription found for user " + userId));
    }

    private Subscription getActiveOrGraceSubscription(Long userId) {
        return subscriptionRepository.findActiveOrGraceByUserId(
                userId, List.of(SubscriptionStatus.ACTIVE, SubscriptionStatus.GRACE_PERIOD))
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No active or grace-period subscription found for user " + userId));
    }
}
