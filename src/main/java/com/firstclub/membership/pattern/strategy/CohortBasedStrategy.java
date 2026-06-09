package com.firstclub.membership.pattern.strategy;

import com.firstclub.membership.domain.entity.Tier;
import com.firstclub.membership.domain.entity.User;
import com.firstclub.membership.domain.enums.EvaluationCriteriaType;
import com.firstclub.membership.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Evaluates tier qualification based on the <strong>user's cohort classification</strong>.
 * <p>
 * Each tier may define a comma-separated list of qualifying cohorts
 * (e.g. "VIP,EARLY_ADOPTER"). If the user's cohort matches, they qualify.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CohortBasedStrategy implements TierEvaluationStrategy {

    private final UserRepository userRepository;

    @Override
    public EvaluationCriteriaType getCriteriaType() {
        return EvaluationCriteriaType.COHORT;
    }

    @Override
    public Optional<Tier> evaluate(Long userId, List<Tier> tiers) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            log.warn("CohortBasedStrategy — user {} not found", userId);
            return Optional.empty();
        }

        String userCohort = userOpt.get().getCohort();
        log.debug("CohortBasedStrategy — userId={}, cohort={}", userId, userCohort);

        return tiers.stream()
                .filter(tier -> tier.getCohortQualifications() != null)
                .filter(tier -> {
                    Set<String> qualifying = Arrays.stream(tier.getCohortQualifications().split(","))
                            .map(String::trim)
                            .map(String::toUpperCase)
                            .collect(Collectors.toSet());
                    return qualifying.contains(userCohort.toUpperCase());
                })
                .max(Comparator.comparingInt(Tier::getPriority));
    }
}
