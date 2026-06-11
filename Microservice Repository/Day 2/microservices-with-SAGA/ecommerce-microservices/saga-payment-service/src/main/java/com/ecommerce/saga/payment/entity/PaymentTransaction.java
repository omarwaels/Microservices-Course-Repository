package com.ecommerce.saga.payment.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
/**
 * Durable record of a payment charge for a saga.
 * Used by the compensation transaction to issue an exact refund.
 * State: CHARGED → REFUNDED (compensation) | FAILED
 */
@Entity @Table(name = "payment_transaction")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PaymentTransaction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String sagaId;
    @Column(nullable = false)
    private String userId;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;
    /** CHARGED | REFUNDED | FAILED */
    @Column(nullable = false)
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
