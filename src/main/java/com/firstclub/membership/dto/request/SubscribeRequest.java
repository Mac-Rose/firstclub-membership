package com.firstclub.membership.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Request to subscribe a user to a membership plan.
 */
public record SubscribeRequest(

    @NotNull(message = "userId is required")
    @Positive
    Long userId,

    @NotNull(message = "planId is required")
    @Positive
    Long planId
) {}
