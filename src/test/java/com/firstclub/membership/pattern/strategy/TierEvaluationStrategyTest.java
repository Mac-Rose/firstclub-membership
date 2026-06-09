package com.firstclub.membership.pattern.strategy;

import com.firstclub.membership.domain.entity.Tier;
import com.firstclub.membership.domain.enums.EvaluationCriteriaType;
import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.repository.OrderRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the Strategy Pattern — Tier Evaluation Strategies.
 * Each strategy is tested in isolation with mocked repositories.
 */
@ExtendWith(MockitoExtension.class)
class TierEvaluationStrategyTest {

    @Mock
    private OrderRecordRepository orderRecordRepository;

    @InjectMocks
    private OrderCountStrategy orderCountStrategy;

    @InjectMocks
    private MonthlyOrderValueStrategy monthlyOrderValueStrategy;

    private List<Tier> tiers;
    private Tier silver, gold, platinum;

    @BeforeEach
    void setUp() {
        silver = Tier.builder().id(1L).name("Silver").tierLevel(TierLevel.SILVER)
                .priority(1).minOrderCount(0).minMonthlyOrderValue(BigDecimal.ZERO).build();
        gold = Tier.builder().id(2L).name("Gold").tierLevel(TierLevel.GOLD)
                .priority(2).minOrderCount(10).minMonthlyOrderValue(new BigDecimal("500")).build();
        platinum = Tier.builder().id(3L).name("Platinum").tierLevel(TierLevel.PLATINUM)
                .priority(3).minOrderCount(25).minMonthlyOrderValue(new BigDecimal("1500")).build();
        tiers = List.of(silver, gold, platinum);
    }

    // ── OrderCountStrategy tests ─────────────────────────────────────

    @Test
    @DisplayName("OrderCountStrategy: returns correct criteria type")
    void orderCount_criteriaType() {
        assertThat(orderCountStrategy.getCriteriaType()).isEqualTo(EvaluationCriteriaType.ORDER_COUNT);
    }

    @Test
    @DisplayName("OrderCountStrategy: 0 orders qualifies for Silver only")
    void orderCount_zeroOrders_qualifiesSilver() {
        when(orderRecordRepository.countByUserId(1L)).thenReturn(0L);

        Optional<Tier> result = orderCountStrategy.evaluate(1L, tiers);

        assertThat(result).isPresent();
        assertThat(result.get().getTierLevel()).isEqualTo(TierLevel.SILVER);
    }

    @Test
    @DisplayName("OrderCountStrategy: 15 orders qualifies for Gold")
    void orderCount_fifteenOrders_qualifiesGold() {
        when(orderRecordRepository.countByUserId(1L)).thenReturn(15L);

        Optional<Tier> result = orderCountStrategy.evaluate(1L, tiers);

        assertThat(result).isPresent();
        assertThat(result.get().getTierLevel()).isEqualTo(TierLevel.GOLD);
    }

    @Test
    @DisplayName("OrderCountStrategy: 30 orders qualifies for Platinum")
    void orderCount_thirtyOrders_qualifiesPlatinum() {
        when(orderRecordRepository.countByUserId(1L)).thenReturn(30L);

        Optional<Tier> result = orderCountStrategy.evaluate(1L, tiers);

        assertThat(result).isPresent();
        assertThat(result.get().getTierLevel()).isEqualTo(TierLevel.PLATINUM);
    }

    @Test
    @DisplayName("OrderCountStrategy: exact threshold qualifies")
    void orderCount_exactThreshold_qualifies() {
        when(orderRecordRepository.countByUserId(1L)).thenReturn(25L);

        Optional<Tier> result = orderCountStrategy.evaluate(1L, tiers);

        assertThat(result).isPresent();
        assertThat(result.get().getTierLevel()).isEqualTo(TierLevel.PLATINUM);
    }

    // ── MonthlyOrderValueStrategy tests ──────────────────────────────

    @Test
    @DisplayName("MonthlyOrderValueStrategy: returns correct criteria type")
    void monthlyValue_criteriaType() {
        assertThat(monthlyOrderValueStrategy.getCriteriaType())
                .isEqualTo(EvaluationCriteriaType.MONTHLY_ORDER_VALUE);
    }

    @Test
    @DisplayName("MonthlyOrderValueStrategy: $0 spend qualifies for Silver")
    void monthlyValue_zeroSpend_qualifiesSilver() {
        when(orderRecordRepository.sumOrderValueByUserIdSince(eq(1L), any(LocalDateTime.class)))
                .thenReturn(BigDecimal.ZERO);

        Optional<Tier> result = monthlyOrderValueStrategy.evaluate(1L, tiers);

        assertThat(result).isPresent();
        assertThat(result.get().getTierLevel()).isEqualTo(TierLevel.SILVER);
    }

    @Test
    @DisplayName("MonthlyOrderValueStrategy: $750 spend qualifies for Gold")
    void monthlyValue_midSpend_qualifiesGold() {
        when(orderRecordRepository.sumOrderValueByUserIdSince(eq(1L), any(LocalDateTime.class)))
                .thenReturn(new BigDecimal("750"));

        Optional<Tier> result = monthlyOrderValueStrategy.evaluate(1L, tiers);

        assertThat(result).isPresent();
        assertThat(result.get().getTierLevel()).isEqualTo(TierLevel.GOLD);
    }

    @Test
    @DisplayName("MonthlyOrderValueStrategy: $2000 spend qualifies for Platinum")
    void monthlyValue_highSpend_qualifiesPlatinum() {
        when(orderRecordRepository.sumOrderValueByUserIdSince(eq(1L), any(LocalDateTime.class)))
                .thenReturn(new BigDecimal("2000"));

        Optional<Tier> result = monthlyOrderValueStrategy.evaluate(1L, tiers);

        assertThat(result).isPresent();
        assertThat(result.get().getTierLevel()).isEqualTo(TierLevel.PLATINUM);
    }
}
