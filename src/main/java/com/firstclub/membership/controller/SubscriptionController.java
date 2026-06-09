package com.firstclub.membership.controller;

import com.firstclub.membership.dto.request.ChangePlanRequest;
import com.firstclub.membership.dto.request.SubscribeRequest;
import com.firstclub.membership.dto.response.ApiResponse;
import com.firstclub.membership.dto.response.SubscriptionResponse;
import com.firstclub.membership.service.SubscriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST API for subscription lifecycle management.
 */
@RestController
@RequestMapping("/api/v1/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    /** POST /api/v1/subscriptions — Subscribe a user to a plan. */
    @PostMapping
    public ResponseEntity<ApiResponse<SubscriptionResponse>> subscribe(
            @Valid @RequestBody SubscribeRequest request) {
        SubscriptionResponse response = subscriptionService.subscribe(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Subscription created successfully", response));
    }

    /** GET /api/v1/subscriptions/{userId} — Get current active subscription. */
    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> getSubscription(
            @PathVariable Long userId) {
        SubscriptionResponse response = subscriptionService.getSubscription(userId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    /** GET /api/v1/subscriptions/{userId}/history — Get full subscription history. */
    @GetMapping("/{userId}/history")
    public ResponseEntity<ApiResponse<List<SubscriptionResponse>>> getHistory(
            @PathVariable Long userId) {
        List<SubscriptionResponse> history = subscriptionService.getSubscriptionHistory(userId);
        return ResponseEntity.ok(ApiResponse.ok(history));
    }

    /** PUT /api/v1/subscriptions/{userId}/upgrade — Upgrade to a higher plan. */
    @PutMapping("/{userId}/upgrade")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> upgrade(
            @PathVariable Long userId,
            @Valid @RequestBody ChangePlanRequest request) {
        SubscriptionResponse response = subscriptionService.upgradePlan(userId, request);
        return ResponseEntity.ok(ApiResponse.ok("Plan upgraded successfully", response));
    }

    /** PUT /api/v1/subscriptions/{userId}/downgrade — Downgrade to a lower plan. */
    @PutMapping("/{userId}/downgrade")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> downgrade(
            @PathVariable Long userId,
            @Valid @RequestBody ChangePlanRequest request) {
        SubscriptionResponse response = subscriptionService.downgradePlan(userId, request);
        return ResponseEntity.ok(ApiResponse.ok("Plan downgraded successfully", response));
    }

    /** POST /api/v1/subscriptions/{userId}/cancel — Cancel the subscription. */
    @PostMapping("/{userId}/cancel")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> cancel(
            @PathVariable Long userId) {
        SubscriptionResponse response = subscriptionService.cancel(userId);
        return ResponseEntity.ok(ApiResponse.ok("Subscription cancelled", response));
    }

    /** POST /api/v1/subscriptions/{userId}/renew — Renew the subscription. */
    @PostMapping("/{userId}/renew")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> renew(
            @PathVariable Long userId) {
        SubscriptionResponse response = subscriptionService.renew(userId);
        return ResponseEntity.ok(ApiResponse.ok("Subscription renewed", response));
    }
}
