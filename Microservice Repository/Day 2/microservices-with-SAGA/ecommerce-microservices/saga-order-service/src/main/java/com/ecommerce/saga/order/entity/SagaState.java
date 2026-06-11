package com.ecommerce.saga.order.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
/**
 * Durable orchestrator state for one saga instance.
 *
 * State machine:
 *   STARTED
 *     └─► INVENTORY_RESERVED
 *           └─► PAYMENT_CHARGED  → COMPLETED
 *           └─► INVENTORY_COMPENSATION_SENT → COMPENSATED
 *     └─► COMPENSATED  (inventory failed, nothing to undo)
 */
@Entity @Table(name = "saga_state")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class SagaState {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String sagaId;
    @Column(nullable = false)
    private String status;
    @Column(length = 4000)
    private String stepLog;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
