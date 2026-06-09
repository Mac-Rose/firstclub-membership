package com.firstclub.membership.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * Simulates an incoming order-completed webhook from the Checkout/Order Service.
 */
public record OrderCompletedRequest(

    @NotNull(message = "userId is required")
    @Positive
    Long userId,

    @NotBlank(message = "externalOrderId is required")
    String externalOrderId,

    @NotNull(message = "orderValue is required")
    @Positive
    BigDecimal orderValue
) {}
