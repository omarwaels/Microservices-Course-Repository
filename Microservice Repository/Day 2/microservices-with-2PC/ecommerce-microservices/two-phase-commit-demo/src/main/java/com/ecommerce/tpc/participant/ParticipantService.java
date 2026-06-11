package com.ecommerce.tpc.participant;

import com.ecommerce.tpc.entity.ParticipantLock;
import com.ecommerce.tpc.repository.ParticipantLockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;

/**
 * Simulates two participants: "inventory" and "payment".
 *
 * In a real system each participant would be a separate microservice with
 * its own database, but keeping them as beans in a single Spring Boot app
 * makes the 2PC state-machine easy to follow without Docker overhead.
 *
 * The {@code forceFailParticipant} flag lets the demo trigger an abort so
 * students can see the rollback path.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ParticipantService {

    private final ParticipantLockRepository lockRepo;
    private final Random rng = new Random();

    // ──────────────────────────────── PHASE 1 ─────────────────────────────────

    /**
     * Phase 1 – PREPARE: participant checks whether it can commit and writes a
     * durable "prepared" record (the lock).  Returns true = PREPARED, false = ABORT.
     *
     * @param forceFailInventory set to true to simulate inventory running out of stock
     * @param forceFailPayment   set to true to simulate a payment gateway rejection
     */
    public String prepareInventory(String txId, String productId, int qty,
                                   boolean forceFailInventory) {
        log.info("[2PC][{}] Inventory PREPARE: reserving {} x {}", txId, qty, productId);

        if (forceFailInventory) {
            log.warn("[2PC][{}] Inventory ABORT – not enough stock (forced)", txId);
            saveLock(txId, "inventory",
                     "reserve " + qty + " x " + productId, "ABORTED");
            return "ABORTED";
        }

        // Simulate a brief check…
        saveLock(txId, "inventory",
                 "reserve " + qty + " x " + productId, "PREPARED");
        log.info("[2PC][{}] Inventory PREPARED", txId);
        return "PREPARED";
    }

    public String preparePayment(String txId, String userId, java.math.BigDecimal amount,
                                 boolean forceFailPayment) {
        log.info("[2PC][{}] Payment PREPARE: charging {} for user {}", txId, amount, userId);

        if (forceFailPayment) {
            log.warn("[2PC][{}] Payment ABORT – insufficient funds (forced)", txId);
            saveLock(txId, "payment",
                     "charge " + amount + " from " + userId, "ABORTED");
            return "ABORTED";
        }

        saveLock(txId, "payment",
                 "charge " + amount + " from " + userId, "PREPARED");
        log.info("[2PC][{}] Payment PREPARED", txId);
        return "PREPARED";
    }

    // ──────────────────────────────── PHASE 2 ─────────────────────────────────

    public void commitInventory(String txId) {
        log.info("[2PC][{}] Inventory COMMIT – deducting stock", txId);
        lockRepo.deleteByTransactionId(txId);   // release lock
    }

    public void commitPayment(String txId) {
        log.info("[2PC][{}] Payment COMMIT – finalising charge", txId);
        lockRepo.deleteByTransactionId(txId);
    }

    public void abortInventory(String txId) {
        log.info("[2PC][{}] Inventory ABORT – releasing reservation", txId);
        lockRepo.deleteByTransactionId(txId);
    }

    public void abortPayment(String txId) {
        log.info("[2PC][{}] Payment ABORT – voiding authorisation", txId);
        lockRepo.deleteByTransactionId(txId);
    }

    // ─────────────────────────────── helpers ──────────────────────────────────

    private void saveLock(String txId, String participant, String detail, String vote) {
        lockRepo.save(ParticipantLock.builder()
                .transactionId(txId)
                .participantName(participant)
                .resourceDetail(detail)
                .vote(vote)
                .lockedAt(LocalDateTime.now())
                .build());
    }
}
