package com.firstclub.membership.domain.entity;

import com.firstclub.membership.domain.enums.TierLevel;
import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Represents a membership tier (Silver / Gold / Platinum).
 * <p>
 * Tier qualification thresholds are stored here and consumed by the
 * Strategy-based Tier Evaluation Engine. Adding a new criterion only
 * requires adding a column here and a new Strategy — no core logic changes.
 */
@Entity
@Table(name = "tiers")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Tier implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true, length = 20)
    private TierLevel tierLevel;

    /** Minimum total order count required (used by OrderCountStrategy). */
    @Column(nullable = false)
    @Builder.Default
    private Integer minOrderCount = 0;

    /** Minimum monthly order value in USD (used by MonthlyOrderValueStrategy). */
    @Column(nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal minMonthlyOrderValue = BigDecimal.ZERO;

    /**
     * Comma-separated list of cohort names that qualify for this tier
     * (used by CohortBasedStrategy). Example: "VIP,EARLY_ADOPTER"
     */
    @Column(length = 500)
    private String cohortQualifications;

    /** Higher priority = higher tier. Used to resolve ties across strategies. */
    @Column(nullable = false)
    private Integer priority;

    @Column(length = 500)
    private String description;
}
