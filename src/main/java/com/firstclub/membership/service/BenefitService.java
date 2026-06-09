package com.firstclub.membership.service;

import com.firstclub.membership.domain.entity.TierBenefit;
import com.firstclub.membership.dto.response.BenefitResponse;
import com.firstclub.membership.dto.response.TierResponse;
import com.firstclub.membership.repository.TierBenefitRepository;
import com.firstclub.membership.repository.TierRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BenefitService {

    private final TierRepository tierRepository;
    private final TierBenefitRepository tierBenefitRepository;

    /**
     * Returns all tiers with their associated benefits.
     * Cached because tier/benefit structures are highly read, rarely changed.
     */
    @Cacheable(value = "tierBenefits", key = "'all'")
    public List<TierResponse> getAllTiersWithBenefits() {
        log.debug("Fetching all tiers with benefits from DB (cache miss)");

        // Load all tier-benefit mappings in one query to avoid N+1
        List<TierBenefit> allMappings = tierBenefitRepository.findAllWithDetails();

        Map<Long, List<BenefitResponse>> benefitsByTierId = allMappings.stream()
                .collect(Collectors.groupingBy(
                        tb -> tb.getTier().getId(),
                        Collectors.mapping(BenefitResponse::from, Collectors.toList())
                ));

        return tierRepository.findAllByOrderByPriorityAsc().stream()
                .map(tier -> TierResponse.withBenefits(
                        tier,
                        benefitsByTierId.getOrDefault(tier.getId(), List.of())
                ))
                .toList();
    }

    /**
     * Returns benefits for a specific tier by tier ID. Cached per tier.
     */
    @Cacheable(value = "tierBenefits", key = "#tierId")
    public List<BenefitResponse> getBenefitsForTier(Long tierId) {
        log.debug("Fetching benefits for tier {} from DB (cache miss)", tierId);
        return tierBenefitRepository.findByTierIdWithBenefit(tierId).stream()
                .map(BenefitResponse::from)
                .toList();
    }
}
