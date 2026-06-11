package com.ecommerce.saga.inventory.service;

import com.ecommerce.saga.inventory.dto.ReserveRequest;
import com.ecommerce.saga.inventory.entity.Product;
import com.ecommerce.saga.inventory.entity.StockReservation;
import com.ecommerce.saga.inventory.repository.ProductRepository;
import com.ecommerce.saga.inventory.repository.StockReservationRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

/**
 * Implements the FORWARD step (reserve) and COMPENSATION step (release)
 * for the inventory participant in the saga.
 *
 * Key design points:
 *  - Each step commits locally and immediately (no distributed locks).
 *  - A StockReservation record is saved so the compensation can undo it.
 *  - Idempotency: duplicate sagaId returns the existing status.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {

    private final ProductRepository productRepo;
    private final StockReservationRepository reservationRepo;

    @PostConstruct
    public void seed() {
        if (productRepo.count() == 0) {
            productRepo.save(Product.builder().productId("IPHONE-16").stock(10).build());
            productRepo.save(Product.builder().productId("p42").stock(20).build());
            log.info("[Saga-Inventory] Seeded product catalog");
        }
    }

    // ── Forward step ─────────────────────────────────────────────────────────

    @Transactional
    public boolean reserve(ReserveRequest req) {
        log.info("[Saga-Inventory][{}] RESERVE {} x {}", req.getSagaId(), req.getQuantity(), req.getProductId());

        // Idempotency guard
        var existing = reservationRepo.findBySagaId(req.getSagaId());
        if (existing.isPresent()) {
            log.info("[Saga-Inventory][{}] Idempotent: returning existing status={}", req.getSagaId(), existing.get().getStatus());
            return "RESERVED".equals(existing.get().getStatus());
        }

        if (req.isFailInventory()) {
            log.warn("[Saga-Inventory][{}] FAIL – simulated out-of-stock", req.getSagaId());
            saveReservation(req, "FAILED");
            return false;
        }

        Product product = productRepo.findById(req.getProductId()).orElse(null);
        if (product == null || product.getStock() < req.getQuantity()) {
            log.warn("[Saga-Inventory][{}] FAIL – insufficient stock", req.getSagaId());
            saveReservation(req, "FAILED");
            return false;
        }

        product.setStock(product.getStock() - req.getQuantity());
        productRepo.save(product);
        saveReservation(req, "RESERVED");
        log.info("[Saga-Inventory][{}] RESERVED. Stock remaining: {}", req.getSagaId(), product.getStock());
        return true;
    }

    // ── Compensation step ────────────────────────────────────────────────────

    /**
     * Compensation transaction: add the reserved quantity back to stock.
     * Called by the orchestrator when a later saga step fails.
     */
    @Transactional
    public void release(String sagaId) {
        log.info("[Saga-Inventory][{}] COMPENSATE – releasing stock reservation", sagaId);

        StockReservation reservation = reservationRepo.findBySagaId(sagaId).orElse(null);
        if (reservation == null || !"RESERVED".equals(reservation.getStatus())) {
            log.warn("[Saga-Inventory][{}] Nothing to compensate (status={})",
                    sagaId, reservation == null ? "NOT_FOUND" : reservation.getStatus());
            return;
        }

        productRepo.findById(reservation.getProductId()).ifPresent(p -> {
            p.setStock(p.getStock() + reservation.getQuantity());
            productRepo.save(p);
            log.info("[Saga-Inventory][{}] Stock returned. Now: {}", sagaId, p.getStock());
        });

        reservation.setStatus("RELEASED");
        reservation.setUpdatedAt(LocalDateTime.now());
        reservationRepo.save(reservation);
    }

    private void saveReservation(ReserveRequest req, String status) {
        reservationRepo.save(StockReservation.builder()
                .sagaId(req.getSagaId())
                .productId(req.getProductId())
                .quantity(req.getQuantity())
                .status(status)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build());
    }
}
