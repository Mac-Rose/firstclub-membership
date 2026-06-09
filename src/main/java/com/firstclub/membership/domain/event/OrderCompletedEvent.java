package com.firstclub.membership.domain.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.math.BigDecimal;

/**
 * Spring Application Event published when the external Checkout/Order Service
 * notifies us of a completed order.
 * <p>
 * Consumed asynchronously by the Tier Evaluation Engine to re-assess the
 * user's tier qualification without blocking the main checkout flow.
 */
@Getter
public class OrderCompletedEvent extends ApplicationEvent {

    private final Long userId;
    private final String externalOrderId;
    private final BigDecimal orderValue;

    public OrderCompletedEvent(Object source, Long userId, String externalOrderId, BigDecimal orderValue) {
        super(source);
        this.userId = userId;
        this.externalOrderId = externalOrderId;
        this.orderValue = orderValue;
    }
}
