package com.firstclub.membership.controller;

import com.firstclub.membership.dto.response.ApiResponse;
import com.firstclub.membership.dto.response.BenefitResponse;
import com.firstclub.membership.dto.response.TierResponse;
import com.firstclub.membership.service.BenefitService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST API for browsing tier structures and their associated benefits.
 */
@RestController
@RequestMapping("/api/v1/tiers")
@RequiredArgsConstructor
public class TierController {

    private final BenefitService benefitService;

    /** GET /api/v1/tiers — List all tiers with their benefits (cached). */
    @GetMapping
    public ResponseEntity<ApiResponse<List<TierResponse>>> getAllTiers() {
        List<TierResponse> tiers = benefitService.getAllTiersWithBenefits();
        return ResponseEntity.ok(ApiResponse.ok(tiers));
    }

    /** GET /api/v1/tiers/{tierId}/benefits — Get benefits for a specific tier. */
    @GetMapping("/{tierId}/benefits")
    public ResponseEntity<ApiResponse<List<BenefitResponse>>> getTierBenefits(
            @PathVariable Long tierId) {
        List<BenefitResponse> benefits = benefitService.getBenefitsForTier(tierId);
        return ResponseEntity.ok(ApiResponse.ok(benefits));
    }
}
