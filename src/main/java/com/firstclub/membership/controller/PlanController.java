package com.firstclub.membership.controller;

import com.firstclub.membership.dto.response.ApiResponse;
import com.firstclub.membership.dto.response.PlanResponse;
import com.firstclub.membership.service.PlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST API for browsing available membership plans.
 */
@RestController
@RequestMapping("/api/v1/plans")
@RequiredArgsConstructor
public class PlanController {

    private final PlanService planService;

    /** GET /api/v1/plans — Fetch all active subscription plans. */
    @GetMapping
    public ResponseEntity<ApiResponse<List<PlanResponse>>> getAvailablePlans() {
        List<PlanResponse> plans = planService.getActivePlans();
        return ResponseEntity.ok(ApiResponse.ok(plans));
    }
}
