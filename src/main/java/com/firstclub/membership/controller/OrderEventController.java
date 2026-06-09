package com.firstclub.membership.controller;

import com.firstclub.membership.dto.request.OrderCompletedRequest;
import com.firstclub.membership.dto.response.ApiResponse;
import com.firstclub.membership.service.OrderEventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST API simulating a webhook from the external Checkout/Order Service.
 * <p>
 * In production, this would be an internal API secured by an API key or
 * message-queue consumer (Kafka, SQS).
 */
@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class OrderEventController {

    private final OrderEventService orderEventService;

    /**
     * POST /api/v1/events/order-completed — Receive an order-completed event.
     * <p>
     * Persists the order synchronously, then publishes an async event for
     * tier re-evaluation (decoupled from the checkout flow).
     */
    @PostMapping("/order-completed")
    public ResponseEntity<ApiResponse<Void>> orderCompleted(
            @Valid @RequestBody OrderCompletedRequest request) {
        orderEventService.receiveOrderCompleted(request);
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(ApiResponse.ok("Order event received — tier evaluation queued", null));
    }
}
