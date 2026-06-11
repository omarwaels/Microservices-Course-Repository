
package com.ecommerce.payment.repository;

import com.ecommerce.payment.entity.Account;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, String> {

    /**
     * Note: While this method uses PESSIMISTIC_WRITE, the PaymentService now
     * manages EntityManager and transactions manually to ensure locks are held
     * across 2PC phases (from PREPARE to COMMIT/ROLLBACK).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Account a where a.userId = :userId")
    Optional<Account> lockByUserId(@Param("userId") String userId);
}
