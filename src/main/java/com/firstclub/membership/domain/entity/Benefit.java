package com.firstclub.membership.domain.entity;

import com.firstclub.membership.domain.enums.BenefitType;
import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

/**
 * A configurable membership benefit (e.g., free delivery, 15% discount).
 */
@Entity
@Table(name = "benefits")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Benefit implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private BenefitType benefitType;

    @Column(length = 500)
    private String description;
}
