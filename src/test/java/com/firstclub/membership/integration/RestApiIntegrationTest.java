package com.firstclub.membership.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.firstclub.membership.config.TestCacheConfig;
import com.firstclub.membership.dto.request.ChangePlanRequest;
import com.firstclub.membership.dto.request.OrderCompletedRequest;
import com.firstclub.membership.dto.request.SubscribeRequest;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for the full REST API flow.
 * Uses H2 + simple cache (mocked Redis) via the test profile.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestCacheConfig.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class RestApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @Order(1)
    @DisplayName("GET /api/v1/plans — returns seeded plans")
    void getPlans() throws Exception {
        mockMvc.perform(get("/api/v1/plans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(3)))
                .andExpect(jsonPath("$.data[0].name").exists());
    }

    @Test
    @Order(2)
    @DisplayName("GET /api/v1/tiers — returns tiers with benefits")
    void getTiers() throws Exception {
        mockMvc.perform(get("/api/v1/tiers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(3)))
                .andExpect(jsonPath("$.data[2].tierLevel").value("PLATINUM"));
    }

    @Test
    @Order(3)
    @DisplayName("POST /api/v1/subscriptions — subscribe user to monthly plan")
    void subscribe() throws Exception {
        SubscribeRequest req = new SubscribeRequest(1L, 1L);

        mockMvc.perform(post("/api/v1/subscriptions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"))
                .andExpect(jsonPath("$.data.plan.planType").value("MONTHLY"))
                .andExpect(jsonPath("$.data.tier.tierLevel").value("SILVER"));
    }

    @Test
    @Order(4)
    @DisplayName("GET /api/v1/subscriptions/{userId} — get current subscription")
    void getSubscription() throws Exception {
        // First subscribe
        SubscribeRequest req = new SubscribeRequest(1L, 1L);
        mockMvc.perform(post("/api/v1/subscriptions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)));

        mockMvc.perform(get("/api/v1/subscriptions/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.userId").value(1))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"));
    }

    @Test
    @Order(5)
    @DisplayName("PUT /api/v1/subscriptions/{userId}/upgrade — upgrade plan")
    void upgradePlan() throws Exception {
        // Subscribe to monthly (cheapest)
        SubscribeRequest subReq = new SubscribeRequest(1L, 1L);
        mockMvc.perform(post("/api/v1/subscriptions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(subReq)));

        // Upgrade to quarterly
        ChangePlanRequest upgradeReq = new ChangePlanRequest(2L);
        mockMvc.perform(put("/api/v1/subscriptions/1/upgrade")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(upgradeReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.plan.planType").value("QUARTERLY"));
    }

    @Test
    @Order(6)
    @DisplayName("POST /api/v1/subscriptions/{userId}/cancel — cancel subscription")
    void cancelSubscription() throws Exception {
        SubscribeRequest req = new SubscribeRequest(1L, 1L);
        mockMvc.perform(post("/api/v1/subscriptions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)));

        mockMvc.perform(post("/api/v1/subscriptions/1/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CANCELLED"));
    }

    @Test
    @Order(7)
    @DisplayName("POST /api/v1/subscriptions/{userId}/cancel — cancel after cancel returns 404 (no active sub)")
    void cancelAfterCancel_fails() throws Exception {
        SubscribeRequest req = new SubscribeRequest(1L, 1L);
        mockMvc.perform(post("/api/v1/subscriptions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)));
        mockMvc.perform(post("/api/v1/subscriptions/1/cancel"));

        mockMvc.perform(post("/api/v1/subscriptions/1/cancel"))
                .andExpect(status().isNotFound());
    }

    @Test
    @Order(8)
    @DisplayName("Duplicate subscription for same user is rejected")
    void duplicateSubscription_rejected() throws Exception {
        SubscribeRequest req = new SubscribeRequest(1L, 1L);
        mockMvc.perform(post("/api/v1/subscriptions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)));

        mockMvc.perform(post("/api/v1/subscriptions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @Order(9)
    @DisplayName("POST /api/v1/events/order-completed — accepts order event")
    void orderCompleted() throws Exception {
        OrderCompletedRequest req = new OrderCompletedRequest(1L, "ORD-001", new BigDecimal("150.00"));

        mockMvc.perform(post("/api/v1/events/order-completed")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @Order(10)
    @DisplayName("Duplicate order event is rejected (idempotency)")
    void duplicateOrderEvent_rejected() throws Exception {
        OrderCompletedRequest req = new OrderCompletedRequest(1L, "ORD-DUP", new BigDecimal("50.00"));

        mockMvc.perform(post("/api/v1/events/order-completed")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)));

        mockMvc.perform(post("/api/v1/events/order-completed")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @Order(11)
    @DisplayName("Validation: subscribe with null userId returns 400")
    void subscribeValidationFails() throws Exception {
        String body = "{\"planId\": 1}";

        mockMvc.perform(post("/api/v1/subscriptions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @Order(12)
    @DisplayName("POST /api/v1/subscriptions/{userId}/renew — renew active subscription")
    void renewSubscription() throws Exception {
        SubscribeRequest req = new SubscribeRequest(1L, 1L);
        mockMvc.perform(post("/api/v1/subscriptions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)));

        mockMvc.perform(post("/api/v1/subscriptions/1/renew"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ACTIVE"));
    }

    @Test
    @Order(13)
    @DisplayName("GET /api/v1/tiers/{tierId}/benefits — returns tier benefits")
    void getTierBenefits() throws Exception {
        mockMvc.perform(get("/api/v1/tiers/3/benefits"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(4)));
    }
}
