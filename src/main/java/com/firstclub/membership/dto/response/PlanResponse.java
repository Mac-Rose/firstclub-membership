package com.firstclub.membership.dto.response;

import com.firstclub.membership.domain.entity.Plan;
import com.firstclub.membership.domain.enums.PlanType;

import java.math.BigDecimal;

public record PlanResponse(
    Long id,
    String name,
    PlanType planType,
    BigDecimal price,
    Integer durationDays,
    String description,
    Boolean active
) {
    public static PlanResponse from(Plan plan) {
        return new PlanResponse(
            plan.getId(),
            plan.getName(),
            plan.getPlanType(),
            plan.getPrice(),
            plan.getDurationDays(),
            plan.getDescription(),
            plan.getActive()
        );
    }
}
