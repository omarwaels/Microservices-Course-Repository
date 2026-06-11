package com.ecommerce.payment.service;

import com.ecommerce.payment.entity.Account;
import com.ecommerce.payment.repository.AccountRepository;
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
public class PaymentService {

    private final AccountRepository repository;
    private final EntityManagerFactory entityManagerFactory;

    private final Map<String, TransactionContext> preparedTransactions = new ConcurrentHashMap<>();

    private record TransactionContext(EntityManager em, String userId) {}

    @PostConstruct
    public void init() {
        if (repository.count() == 0) {
            repository.save(
                    Account.builder()
                            .userId("u1")
                            .balance(5000)
                            .build()
            );
        }
    }

    public boolean prepare(String txId,
                           String userId,
                           Integer amount,
                           boolean fail) {

        if (fail) {
            return false;
        }

        EntityManager em = entityManagerFactory.createEntityManager();
        em.getTransaction().begin();

        try {
            Account account = em.find(Account.class, userId, LockModeType.PESSIMISTIC_WRITE);

            if (account == null || account.getBalance() < amount) {
                em.getTransaction().rollback();
                em.close();
                return false;
            }
            account.setBalance(account.getBalance() - amount);

            preparedTransactions.put(txId, new TransactionContext(em, userId));
            return true;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
            return false;
        }
    }

    public void commit(String txId, Integer amount) {
        TransactionContext ctx = preparedTransactions.remove(txId);
        if (ctx != null) {
            EntityManager em = ctx.em();
            try {
                Account account = em.find(Account.class, ctx.userId());

                em.getTransaction().commit();
            } finally {
                em.close();
            }
        }
    }

    public void rollback(String txId) {
        TransactionContext ctx = preparedTransactions.remove(txId);
        if (ctx != null) {
            EntityManager em = ctx.em();
            try {
                em.getTransaction().rollback();
            } finally {
                em.close();
            }
        }
    }

    public Integer getBalance(String userId) {
        return repository.findById(userId)
                .map(Account::getBalance)
                .orElse(0);
    }
}
