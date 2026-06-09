package com.firstclub.membership.domain.entity;

import com.firstclub.membership.domain.enums.PlanType;
import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Represents a subscription plan (Monthly / Quarterly / Yearly) with pricing.
 * Plans are configurable and stored in the database — never hard-coded.
 */
@Entity
@Table(name = "plans")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Plan implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PlanType planType;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    /** Duration of the plan in days (e.g. 30, 90, 365). */
    @Column(nullable = false)
    private Integer durationDays;

    @Column(length = 500)
    private String description;

    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;
}
