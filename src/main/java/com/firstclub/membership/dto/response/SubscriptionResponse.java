package com.firstclub.membership.dto.response;

import com.firstclub.membership.domain.entity.Subscription;
import com.firstclub.membership.domain.enums.SubscriptionStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record SubscriptionResponse(
    Long id,
    Long userId,
    PlanResponse plan,
    TierResponse tier,
    SubscriptionStatus status,
    LocalDate startDate,
    LocalDate endDate,
    Boolean autoRenew,
    Long version,
    LocalDateTime createdAt
) {
    public static SubscriptionResponse from(Subscription sub) {
        return new SubscriptionResponse(
            sub.getId(),
            sub.getUser().getId(),
            PlanResponse.from(sub.getPlan()),
            TierResponse.from(sub.getTier()),
            sub.getStatus(),
            sub.getStartDate(),
            sub.getEndDate(),
            sub.getAutoRenew(),
            sub.getVersion(),
            sub.getCreatedAt()
        );
    }
}
