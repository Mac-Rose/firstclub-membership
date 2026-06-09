package com.firstclub.membership.pattern.strategy;

import com.firstclub.membership.domain.entity.Tier;
import com.firstclub.membership.domain.enums.EvaluationCriteriaType;
import com.firstclub.membership.repository.OrderRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Evaluates tier qualification based on the <strong>total number of orders</strong>
 * placed by the user (lifetime).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderCountStrategy implements TierEvaluationStrategy {

    private final OrderRecordRepository orderRecordRepository;

    @Override
    public EvaluationCriteriaType getCriteriaType() {
        return EvaluationCriteriaType.ORDER_COUNT;
    }

    @Override
    public Optional<Tier> evaluate(Long userId, List<Tier> tiers) {
        long orderCount = orderRecordRepository.countByUserId(userId);
        log.debug("OrderCountStrategy — userId={}, orderCount={}", userId, orderCount);

        return tiers.stream()
                .filter(tier -> orderCount >= tier.getMinOrderCount())
                .max(Comparator.comparingInt(Tier::getPriority));
    }
}
