package com.firstclub.membership.service;

import com.firstclub.membership.domain.entity.Plan;
import com.firstclub.membership.dto.response.PlanResponse;
import com.firstclub.membership.exception.ResourceNotFoundException;
import com.firstclub.membership.repository.PlanRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PlanService {

    private final PlanRepository planRepository;

    /**
     * Returns all active plans. Cached in Redis (or in-memory fallback) to
     * reduce DB load — plans are highly read, rarely changed.
     */
    @Cacheable(value = "plans", key = "'active'")
    public List<PlanResponse> getActivePlans() {
        log.debug("Fetching active plans from DB (cache miss)");
        return planRepository.findByActiveTrue().stream()
                .map(PlanResponse::from)
                .toList();
    }

    public Plan getPlanEntityById(Long planId) {
        return planRepository.findById(planId)
                .orElseThrow(() -> new ResourceNotFoundException("Plan", planId));
    }
}
