package com.firstclub.membership.pattern.strategy;

import com.firstclub.membership.domain.entity.Tier;
import com.firstclub.membership.domain.enums.EvaluationCriteriaType;

import java.util.Optional;

/**
 * <strong>Strategy Pattern</strong> — Tier Evaluation Strategy.
 * <p>
 * Each implementation encapsulates a single tier-qualification criterion.
 * Adding a new criterion (e.g., "Referral Count") requires only implementing
 * this interface and registering it as a Spring bean — <em>zero</em> changes
 * to the core evaluation engine.
 * <p>
 * All implementations are stateless singletons managed by Spring.
 */
public interface TierEvaluationStrategy {

    /**
     * Returns the criteria type this strategy evaluates.
     */
    EvaluationCriteriaType getCriteriaType();

    /**
     * Evaluates the given user against all tiers and returns the
     * <strong>highest qualifying</strong> tier, or empty if none qualify.
     *
     * @param userId  the user to evaluate
     * @param tiers   all tiers ordered by priority ascending
     * @return the highest tier the user qualifies for, if any
     */
    Optional<Tier> evaluate(Long userId, java.util.List<Tier> tiers);
}
