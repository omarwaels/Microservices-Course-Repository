package com.ecommerce.saga.order.service;

import com.ecommerce.saga.order.client.SagaParticipantClient;
import com.ecommerce.saga.order.dto.OrderRequest;
import com.ecommerce.saga.order.dto.SagaResult;
import com.ecommerce.saga.order.entity.SagaState;
import com.ecommerce.saga.order.repository.SagaStateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Saga Orchestrator (Orchestration-based Saga pattern).
 *
 * Saga steps (forward):
 *   1. Reserve inventory  → commits locally in saga-inventory-service
 *   2. Charge payment     → commits locally in saga-payment-service
 *
 * Compensation steps (reverse order on failure):
 *   If step 2 fails  → compensate step 1: release inventory reservation
 *   If step 1 fails  → nothing to compensate
 *
 * Why no distributed locks?
 *   Each participant commits immediately. Failures are handled via
 *   dedicated compensating transactions, not by rolling back a global lock.
 *
 * State machine persisted to DB:
 *   STARTED → INVENTORY_RESERVED → PAYMENT_CHARGED → COMPLETED
 *                                └→ COMPENSATING    → COMPENSATED
 *   STARTED → COMPENSATED  (inventory failed at step 1)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SagaOrchestrator {

    private final SagaParticipantClient client;
    private final SagaStateRepository   sagaStateRepo;

    public SagaResult execute(OrderRequest request) {

        String sagaId = UUID.randomUUID().toString();
        List<String> sagaLog = new ArrayList<>();
        boolean inventoryReserved = false;

        // ── Persist initial saga state ────────────────────────────────────────
        SagaState state = SagaState.builder()
                .sagaId(sagaId)
                .status("STARTED")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        sagaStateRepo.save(state);

        sagaLog.add("SAGA STARTED  [id=" + sagaId + "]");
        log.info("[Saga][{}] STARTED", sagaId);

        // ══════════════════════════════════════════════════════════════════════
        // STEP 1 – Reserve inventory (forward transaction)
        // ══════════════════════════════════════════════════════════════════════
        sagaLog.add("STEP 1 → Inventory: reserve " + request.getQuantity() + " x " + request.getProductId());

        String invStatus = client.reserveInventory(
                sagaId,
                request.getProductId(),
                request.getQuantity(),
                request.isFailInventory()
        );

        sagaLog.add("  Inventory replied: " + invStatus);

        if (!"RESERVED".equals(invStatus)) {
            // Step 1 failed – no compensation needed (nothing was committed yet)
            sagaLog.add("STEP 1 FAILED – inventory could not be reserved");
            sagaLog.add("No compensation needed (no prior steps committed)");
            sagaLog.add("SAGA COMPENSATED");
            persist(state, "COMPENSATED", sagaLog);
            log.warn("[Saga][{}] COMPENSATED (inventory step failed)", sagaId);

            return SagaResult.builder()
                    .sagaId(sagaId)
                    .outcome("COMPENSATED")
                    .sagaLog(sagaLog)
                    .failureReason("Inventory reservation failed: " + invStatus)
                    .build();
        }

        inventoryReserved = true;
        persist(state, "INVENTORY_RESERVED", sagaLog);
        sagaLog.add("  ✔ Inventory reserved (local commit done)");

        // ══════════════════════════════════════════════════════════════════════
        // STEP 2 – Charge payment (forward transaction)
        // ══════════════════════════════════════════════════════════════════════
        sagaLog.add("STEP 2 → Payment: charge " + request.getAmount() + " from " + request.getUserId());

        String payStatus = client.chargePayment(
                sagaId,
                request.getUserId(),
                request.getAmount(),
                request.isFailPayment()
        );

        sagaLog.add("  Payment replied: " + payStatus);

        if (!"CHARGED".equals(payStatus)) {
            // Step 2 failed – compensate step 1
            sagaLog.add("STEP 2 FAILED – payment could not be charged");
            sagaLog.add("COMPENSATING: releasing inventory reservation …");
            persist(state, "COMPENSATING", sagaLog);

            String releaseStatus = client.releaseInventory(sagaId);
            sagaLog.add("  Inventory compensation replied: " + releaseStatus);
            sagaLog.add("SAGA COMPENSATED");
            persist(state, "COMPENSATED", sagaLog);
            log.warn("[Saga][{}] COMPENSATED (payment step failed, inventory released)", sagaId);

            return SagaResult.builder()
                    .sagaId(sagaId)
                    .outcome("COMPENSATED")
                    .sagaLog(sagaLog)
                    .failureReason("Payment charge failed: " + payStatus)
                    .build();
        }

        persist(state, "PAYMENT_CHARGED", sagaLog);
        sagaLog.add("  ✔ Payment charged (local commit done)");

        // ══════════════════════════════════════════════════════════════════════
        // All steps succeeded → COMPLETED
        // ══════════════════════════════════════════════════════════════════════
        sagaLog.add("SAGA COMPLETED ✔");
        persist(state, "COMPLETED", sagaLog);
        log.info("[Saga][{}] COMPLETED", sagaId);

        return SagaResult.builder()
                .sagaId(sagaId)
                .outcome("COMPLETED")
                .sagaLog(sagaLog)
                .build();
    }

    private void persist(SagaState state, String status, List<String> log) {
        state.setStatus(status);
        state.setStepLog(String.join("\n", log));
        state.setUpdatedAt(LocalDateTime.now());
        sagaStateRepo.save(state);
    }
}
