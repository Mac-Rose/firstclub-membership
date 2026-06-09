package com.firstclub.membership.pattern.strategy;

import com.firstclub.membership.domain.entity.Tier;
import com.firstclub.membership.domain.enums.EvaluationCriteriaType;
import com.firstclub.membership.repository.OrderRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Evaluates tier qualification based on the <strong>total order value</strong>
 * within the current calendar month.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MonthlyOrderValueStrategy implements TierEvaluationStrategy {

    private final OrderRecordRepository orderRecordRepository;

    @Override
    public EvaluationCriteriaType getCriteriaType() {
        return EvaluationCriteriaType.MONTHLY_ORDER_VALUE;
    }

    @Override
    public Optional<Tier> evaluate(Long userId, List<Tier> tiers) {
        LocalDateTime startOfMonth = LocalDateTime.now()
                .with(TemporalAdjusters.firstDayOfMonth())
                .withHour(0).withMinute(0).withSecond(0).withNano(0);

        BigDecimal monthlyTotal = orderRecordRepository.sumOrderValueByUserIdSince(userId, startOfMonth);
        log.debug("MonthlyOrderValueStrategy — userId={}, monthlyTotal={}", userId, monthlyTotal);

        return tiers.stream()
                .filter(tier -> monthlyTotal.compareTo(tier.getMinMonthlyOrderValue()) >= 0)
                .max(Comparator.comparingInt(Tier::getPriority));
    }
}
