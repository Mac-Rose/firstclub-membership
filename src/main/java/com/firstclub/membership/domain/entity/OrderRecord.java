package com.firstclub.membership.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Records an order event received from the external Checkout/Order Service.
 * Used by the Tier Evaluation Engine to assess tier qualification.
 */
@Entity
@Table(name = "order_records",
       indexes = {
           @Index(name = "idx_order_user", columnList = "user_id"),
           @Index(name = "idx_order_date", columnList = "orderDate")
       })
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Reference to the user — intentionally not an FK to keep decoupled from User lifecycle. */
    @Column(nullable = false)
    private Long userId;

    /** External order ID from the Checkout/Order Service. */
    @Column(nullable = false, unique = true, length = 100)
    private String externalOrderId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal orderValue;

    @Column(nullable = false)
    private LocalDateTime orderDate;
}
