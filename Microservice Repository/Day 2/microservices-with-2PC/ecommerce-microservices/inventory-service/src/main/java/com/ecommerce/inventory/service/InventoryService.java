package com.ecommerce.inventory.service;

import com.ecommerce.inventory.dto.InventoryRequest;
import com.ecommerce.inventory.entity.InventoryItem;
import com.ecommerce.inventory.repository.InventoryRepository;
import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository repository;
    private final EntityManagerFactory entityManagerFactory;

    private final Map<String, TransactionContext> preparedTransactions = new ConcurrentHashMap<>();

    private record TransactionContext(EntityManager em, String productId) {}

    @PostConstruct
    public void init() {
        if (repository.count() == 0) {
            repository.save(
                    InventoryItem.builder()
                            .productId("IPHONE-16")
                            .stock(10)
                            .build()
            );
        }
    }

    public boolean prepare(InventoryRequest request) {
        EntityManager em = entityManagerFactory.createEntityManager();
        em.getTransaction().begin();

        try {
            InventoryItem item = em.find(InventoryItem.class, request.productId(), LockModeType.PESSIMISTIC_WRITE);

            if (item == null || item.getStock() < request.quantity()) {
                em.getTransaction().rollback();
                em.close();
                return false;
            }

            preparedTransactions.put(request.transactionId(), new TransactionContext(em, request.productId()));
            return true;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
            return false;
        }
    }

    public void commit(InventoryRequest request) {
        TransactionContext ctx = preparedTransactions.remove(request.transactionId());
        if (ctx != null) {
            EntityManager em = ctx.em();
            try {
                InventoryItem item = em.find(InventoryItem.class, ctx.productId());
                item.setStock(item.getStock() - request.quantity());
                em.getTransaction().commit();
            } finally {
                em.close();
            }
        }
    }

    public void rollback(InventoryRequest request) {
        TransactionContext ctx = preparedTransactions.remove(request.transactionId());
        if (ctx != null) {
            EntityManager em = ctx.em();
            try {
                em.getTransaction().rollback();
            } finally {
                em.close();
            }
        }
    }
}
