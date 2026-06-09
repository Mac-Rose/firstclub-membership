package com.firstclub.membership.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

/**
 * Join entity linking a {@link Tier} to a {@link Benefit} with a
 * tier-specific configuration value.
 * <p>
 * Examples of {@code configValue}:
 * <ul>
 *   <li>"true" – free delivery enabled</li>
 *   <li>"10" – 10% discount</li>
 *   <li>"48h" – 48-hour early access window</li>
 * </ul>
 */
@Entity
@Table(name = "tier_benefits",
       uniqueConstraints = @UniqueConstraint(columnNames = {"tier_id", "benefit_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TierBenefit implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tier_id", nullable = false)
    private Tier tier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "benefit_id", nullable = false)
    private Benefit benefit;

    /**
     * Tier-specific configuration value for this benefit.
     * Interpretation depends on the {@link Benefit#getBenefitType()}.
     */
    @Column(nullable = false, length = 255)
    private String configValue;
}
