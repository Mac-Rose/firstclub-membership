package com.firstclub.membership.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Request to upgrade or downgrade a subscription to a different plan.
 */
public record ChangePlanRequest(

    @NotNull(message = "newPlanId is required")
    @Positive
    Long newPlanId
) {}
