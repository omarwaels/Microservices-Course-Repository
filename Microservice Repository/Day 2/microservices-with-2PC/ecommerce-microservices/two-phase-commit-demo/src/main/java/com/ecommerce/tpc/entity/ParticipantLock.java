package com.ecommerce.tpc.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * A resource "prepared" (tentatively locked) by a participant during Phase 1.
 */
@Entity @Table(name = "participant_lock")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ParticipantLock {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String transactionId;
    private String participantName;  // "inventory" | "payment"
    private String resourceDetail;
    private String vote;             // PREPARED | ABORTED
    private LocalDateTime lockedAt;
}
