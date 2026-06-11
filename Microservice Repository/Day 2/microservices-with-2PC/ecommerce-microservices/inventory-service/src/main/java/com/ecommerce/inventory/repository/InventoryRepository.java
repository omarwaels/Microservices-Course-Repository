
package com.ecommerce.inventory.repository;

import com.ecommerce.inventory.entity.InventoryItem;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface InventoryRepository extends JpaRepository<InventoryItem, String> {

    /**
     * Note: While this method uses PESSIMISTIC_WRITE, the InventoryService now
     * manages EntityManager and transactions manually to ensure locks are held
     * across 2PC phases (from PREPARE to COMMIT/ROLLBACK).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from InventoryItem i where i.productId = :productId")
    Optional<InventoryItem> lockByProductId(@Param("productId") String productId);
}
