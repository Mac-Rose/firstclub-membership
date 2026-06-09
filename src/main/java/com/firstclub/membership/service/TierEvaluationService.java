package com.firstclub.membership.service;

import com.firstclub.membership.domain.entity.Tier;
import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.domain.event.TierUpgradeEvent;
import com.firstclub.membership.pattern.factory.EvaluationStrategyFactory;
import com.firstclub.membership.pattern.observer.TierChangeNotifier;
import com.firstclub.membership.pattern.strategy.TierEvaluationStrategy;
import com.firstclub.membership.repository.TierRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Tier Evaluation Engine — runs all registered strategies to determine
 * the highest tier a user qualifies for.
 * <p>
 * Uses the <strong>Strategy Pattern</strong> (via {@link EvaluationStrategyFactory})
 * and the <strong>Observer Pattern</strong> (via {@link TierChangeNotifier}).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TierEvaluationService {

    private final EvaluationStrategyFactory strategyFactory;
    private final TierRepository tierRepository;
    private final TierChangeNotifier tierChangeNotifier;

    /**
     * Evaluates all strategies and returns the highest qualifying tier.
     * Falls back to the lowest tier (Silver) if no strategy qualifies.
     */
    @Transactional(readOnly = true)
    public Tier evaluateTier(Long userId) {
        List<Tier> allTiers = getAllTiersSorted();
        List<TierEvaluationStrategy> strategies = strategyFactory.getAllStrategies();

        log.info("Evaluating tier for userId={} across {} strategies", userId, strategies.size());

        Optional<Tier> bestTier = strategies.stream()
                .map(strategy -> {
                    Optional<Tier> result = strategy.evaluate(userId, allTiers);
                    result.ifPresent(t -> log.debug("Strategy {} qualifies user {} for tier {}",
                            strategy.getCriteriaType(), userId, t.getTierLevel()));
                    return result;
                })
                .filter(Optional::isPresent)
                .map(Optional::get)
                .max(Comparator.comparingInt(Tier::getPriority));

        Tier result = bestTier.orElseGet(() -> getDefaultTier(allTiers));
        log.info("Tier evaluation result for userId={}: {}", userId, result.getTierLevel());
        return result;
    }

    /**
     * Evaluates tier and notifies observers if the tier has changed.
     */
    @Transactional(readOnly = true)
    public Tier evaluateAndNotify(Long userId, TierLevel previousTierLevel) {
        Tier newTier = evaluateTier(userId);

        if (newTier.getTierLevel() != previousTierLevel) {
            log.info("Tier changed for userId={}: {} → {}", userId, previousTierLevel, newTier.getTierLevel());
            TierUpgradeEvent event = new TierUpgradeEvent(userId, previousTierLevel, newTier.getTierLevel());
            tierChangeNotifier.notifyObservers(event);
        }

        return newTier;
    }

    @Cacheable(value = "tiers", key = "'allSorted'")
    public List<Tier> getAllTiersSorted() {
        return tierRepository.findAllByOrderByPriorityAsc();
    }

    private Tier getDefaultTier(List<Tier> tiers) {
        return tiers.stream()
                .min(Comparator.comparingInt(Tier::getPriority))
                .orElseThrow(() -> new IllegalStateException("No tiers configured in the system"));
    }
}
