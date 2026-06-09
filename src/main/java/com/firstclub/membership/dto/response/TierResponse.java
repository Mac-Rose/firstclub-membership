package com.firstclub.membership.dto.response;

import com.firstclub.membership.domain.entity.Tier;
import com.firstclub.membership.domain.enums.TierLevel;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

public record TierResponse(
    Long id,
    String name,
    TierLevel tierLevel,
    Integer minOrderCount,
    BigDecimal minMonthlyOrderValue,
    String description,
    List<BenefitResponse> benefits
) implements Serializable {

    /** Tier without benefits (used when benefits are not loaded). */
    public static TierResponse from(Tier tier) {
        return new TierResponse(
            tier.getId(),
            tier.getName(),
            tier.getTierLevel(),
            tier.getMinOrderCount(),
            tier.getMinMonthlyOrderValue(),
            tier.getDescription(),
            List.of()
        );
    }

    /** Tier with associated benefits. */
    public static TierResponse withBenefits(Tier tier, List<BenefitResponse> benefits) {
        return new TierResponse(
            tier.getId(),
            tier.getName(),
            tier.getTierLevel(),
            tier.getMinOrderCount(),
            tier.getMinMonthlyOrderValue(),
            tier.getDescription(),
            benefits
        );
    }
}
