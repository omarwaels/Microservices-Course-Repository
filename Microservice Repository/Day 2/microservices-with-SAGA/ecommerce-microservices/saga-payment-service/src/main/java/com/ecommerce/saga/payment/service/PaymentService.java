package com.ecommerce.saga.payment.service;

import com.ecommerce.saga.payment.dto.ChargeRequest;
import com.ecommerce.saga.payment.entity.Account;
import com.ecommerce.saga.payment.entity.PaymentTransaction;
import com.ecommerce.saga.payment.repository.AccountRepository;
import com.ecommerce.saga.payment.repository.PaymentTransactionRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Implements the FORWARD step (charge) and COMPENSATION step (refund)
 * for the payment participant in the saga.
 *
 * Key design points:
 *  - Each step commits locally and immediately.
 *  - A PaymentTransaction record is saved so the compensation can refund exactly.
 *  - Idempotency: duplicate sagaId returns the existing status.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final AccountRepository accountRepo;
    private final PaymentTransactionRepository txRepo;

    @PostConstruct
    public void seed() {
        if (accountRepo.count() == 0) {
            accountRepo.save(Account.builder().userId("u1").balance(new BigDecimal("5000.00")).build());
            log.info("[Saga-Payment] Seeded account u1 with balance 5000");
        }
    }

    // ── Forward step ─────────────────────────────────────────────────────────

    @Transactional
    public boolean charge(ChargeRequest req) {
        log.info("[Saga-Payment][{}] CHARGE {} for user {}", req.getSagaId(), req.getAmount(), req.getUserId());

        // Idempotency guard
        var existing = txRepo.findBySagaId(req.getSagaId());
        if (existing.isPresent()) {
            log.info("[Saga-Payment][{}] Idempotent: returning existing status={}", req.getSagaId(), existing.get().getStatus());
            return "CHARGED".equals(existing.get().getStatus());
        }

        if (req.isFailPayment()) {
            log.warn("[Saga-Payment][{}] FAIL – simulated payment rejection", req.getSagaId());
            saveTx(req, "FAILED");
            return false;
        }

        Account account = accountRepo.findById(req.getUserId()).orElse(null);
        if (account == null || account.getBalance().compareTo(req.getAmount()) < 0) {
            log.warn("[Saga-Payment][{}] FAIL – insufficient balance", req.getSagaId());
            saveTx(req, "FAILED");
            return false;
        }

        account.setBalance(account.getBalance().subtract(req.getAmount()));
        accountRepo.save(account);
        saveTx(req, "CHARGED");
        log.info("[Saga-Payment][{}] CHARGED. Balance remaining: {}", req.getSagaId(), account.getBalance());
        return true;
    }

    // ── Compensation step ────────────────────────────────────────────────────

    /**
     * Compensation transaction: refund the charged amount back to the user.
     * Called by the orchestrator if a subsequent saga step fails.
     */
    @Transactional
    public void refund(String sagaId) {
        log.info("[Saga-Payment][{}] COMPENSATE – issuing refund", sagaId);

        PaymentTransaction tx = txRepo.findBySagaId(sagaId).orElse(null);
        if (tx == null || !"CHARGED".equals(tx.getStatus())) {
            log.warn("[Saga-Payment][{}] Nothing to refund (status={})",
                    sagaId, tx == null ? "NOT_FOUND" : tx.getStatus());
            return;
        }

        accountRepo.findById(tx.getUserId()).ifPresent(a -> {
            a.setBalance(a.getBalance().add(tx.getAmount()));
            accountRepo.save(a);
            log.info("[Saga-Payment][{}] Refunded {}. Balance now: {}", sagaId, tx.getAmount(), a.getBalance());
        });

        tx.setStatus("REFUNDED");
        tx.setUpdatedAt(LocalDateTime.now());
        txRepo.save(tx);
    }

    public BigDecimal getBalance(String userId) {
        return accountRepo.findById(userId).map(Account::getBalance).orElse(BigDecimal.ZERO);
    }

    private void saveTx(ChargeRequest req, String status) {
        txRepo.save(PaymentTransaction.builder()
                .sagaId(req.getSagaId())
                .userId(req.getUserId())
                .amount(req.getAmount())
                .status(status)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build());
    }
}
