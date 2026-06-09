package com.firstclub.membership.dto.response;

import com.firstclub.membership.domain.entity.Benefit;
import com.firstclub.membership.domain.entity.TierBenefit;
import com.firstclub.membership.domain.enums.BenefitType;

import java.io.Serializable;

public record BenefitResponse(
    Long id,
    String name,
    BenefitType benefitType,
    String description,
    String configValue
) implements Serializable {

    public static BenefitResponse from(Benefit benefit) {
        return new BenefitResponse(
            benefit.getId(),
            benefit.getName(),
            benefit.getBenefitType(),
            benefit.getDescription(),
            null
        );
    }

    public static BenefitResponse from(TierBenefit tierBenefit) {
        Benefit b = tierBenefit.getBenefit();
        return new BenefitResponse(
            b.getId(),
            b.getName(),
            b.getBenefitType(),
            b.getDescription(),
            tierBenefit.getConfigValue()
        );
    }
}
