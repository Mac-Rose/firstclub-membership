package com.firstclub.membership.service;

import com.firstclub.membership.domain.entity.OrderRecord;
import com.firstclub.membership.domain.entity.Subscription;
import com.firstclub.membership.domain.entity.Tier;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.domain.event.OrderCompletedEvent;
import com.firstclub.membership.dto.request.OrderCompletedRequest;
import com.firstclub.membership.exception.BusinessRuleException;
import com.firstclub.membership.repository.OrderRecordRepository;
import com.firstclub.membership.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Handles the incoming order-completed webhook.
 * <p>
 * <strong>Event-Driven Flow:</strong>
 * <ol>
 *   <li>REST endpoint receives order-completed webhook → {@link #receiveOrderCompleted}</li>
 *   <li>Order is persisted and an {@link OrderCompletedEvent} is published</li>
 *   <li>The event is consumed <strong>asynchronously</strong> by {@link #onOrderCompleted}</li>
 *   <li>Tier re-evaluation runs without blocking the checkout flow</li>
 * </ol>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderEventService {

    private final OrderRecordRepository orderRecordRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final TierEvaluationService tierEvaluationService;
    private final SubscriptionService subscriptionService;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * Receives and persists an order-completed event, then publishes a
     * Spring Application Event for asynchronous tier evaluation.
     */
    @Transactional
    public void receiveOrderCompleted(OrderCompletedRequest request) {
        // Idempotency guard
        if (orderRecordRepository.existsByExternalOrderId(request.externalOrderId())) {
            throw new BusinessRuleException(
                    "Order " + request.externalOrderId() + " has already been processed");
        }

        OrderRecord record = OrderRecord.builder()
                .userId(request.userId())
                .externalOrderId(request.externalOrderId())
                .orderValue(request.orderValue())
                .orderDate(LocalDateTime.now())
                .build();
        orderRecordRepository.save(record);

        log.info("Persisted order {} for user {} (value={})",
                 request.externalOrderId(), request.userId(), request.orderValue());

        // Publish event — consumed asynchronously to decouple from checkout
        eventPublisher.publishEvent(
                new OrderCompletedEvent(this, request.userId(),
                                        request.externalOrderId(), request.orderValue()));
    }

    /**
     * Asynchronous event listener — triggers tier re-evaluation after an order.
     * Runs on the {@code tierEvaluationExecutor} thread pool.
     */
    @Async("tierEvaluationExecutor")
    @EventListener
    @Transactional
    public void onOrderCompleted(OrderCompletedEvent event) {
        log.info("Async tier evaluation triggered for user {} (order {})",
                 event.getUserId(), event.getExternalOrderId());

        Optional<Subscription> subOpt = subscriptionRepository.findByUserIdAndStatus(
                event.getUserId(), SubscriptionStatus.ACTIVE);

        if (subOpt.isEmpty()) {
            log.debug("No active subscription for user {} — tier evaluation skipped", event.getUserId());
            return;
        }

        Subscription subscription = subOpt.get();
        TierLevel previousTier = subscription.getTier().getTierLevel();

        // Evaluate tier using Strategy Pattern and notify via Observer Pattern
        Tier newTier = tierEvaluationService.evaluateAndNotify(event.getUserId(), previousTier);

        // Update subscription tier (with optimistic locking)
        subscriptionService.updateSubscriptionTier(event.getUserId(), newTier);
    }
}
