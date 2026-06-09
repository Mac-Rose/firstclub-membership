package com.firstclub.membership.pattern.factory;

import com.firstclub.membership.domain.enums.EvaluationCriteriaType;
import com.firstclub.membership.pattern.strategy.TierEvaluationStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * <strong>Factory Method Pattern</strong> — resolves the correct
 * {@link TierEvaluationStrategy} for a given criteria type.
 * <p>
 * All strategy beans are auto-discovered via Spring DI and registered
 * by their {@link EvaluationCriteriaType}. Adding a new strategy requires
 * only implementing {@code TierEvaluationStrategy} and annotating it
 * with {@code @Component} — this factory picks it up automatically.
 */
@Slf4j
@Component
public class EvaluationStrategyFactory {

    private final Map<EvaluationCriteriaType, TierEvaluationStrategy> strategyMap;
    private final List<TierEvaluationStrategy> allStrategies;

    /**
     * Spring injects all beans implementing {@link TierEvaluationStrategy}.
     */
    public EvaluationStrategyFactory(List<TierEvaluationStrategy> strategies) {
        this.allStrategies = strategies;
        this.strategyMap = new EnumMap<>(EvaluationCriteriaType.class);
        strategies.forEach(s -> {
            strategyMap.put(s.getCriteriaType(), s);
            log.info("Registered tier evaluation strategy: {} → {}", s.getCriteriaType(), s.getClass().getSimpleName());
        });
    }

    /**
     * Returns the strategy for the specified criteria type.
     *
     * @throws IllegalArgumentException if no strategy is registered for the type
     */
    public TierEvaluationStrategy getStrategy(EvaluationCriteriaType criteriaType) {
        TierEvaluationStrategy strategy = strategyMap.get(criteriaType);
        if (strategy == null) {
            throw new IllegalArgumentException("No strategy registered for criteria: " + criteriaType);
        }
        return strategy;
    }

    /**
     * Returns all registered strategies for aggregate evaluation.
     */
    public List<TierEvaluationStrategy> getAllStrategies() {
        return List.copyOf(allStrategies);
    }
}
