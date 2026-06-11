package com.ecommerce.tpc.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Coordinator durable log for a distributed transaction.
 *
 * State machine:
 *   STARTED ──► PREPARE_SENT ──► COMMITTED
 *                            └──► ABORTED
 */
@Entity @Table(name = "transaction_log")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TransactionLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String transactionId;
    /** Current global state: STARTED | PREPARE_SENT | COMMITTED | ABORTED */
    @Column(nullable = false)
    private String status;
    @Column(length = 2000)
    private String participantVotes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
