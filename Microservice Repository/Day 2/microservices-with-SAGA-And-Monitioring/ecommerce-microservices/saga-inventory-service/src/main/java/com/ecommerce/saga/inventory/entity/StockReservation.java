package com.ecommerce.saga.inventory.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
/**
 * Durable record of a stock reservation for a saga.
 * Used by the compensation transaction to know how much stock to return.
 * State: RESERVED → RELEASED (compensation) | FAILED
 */
@Entity @Table(name = "stock_reservation")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class StockReservation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String sagaId;
    @Column(nullable = false)
    private String productId;
    private int quantity;
    /** RESERVED | RELEASED | FAILED */
    @Column(nullable = false)
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
