package com.ecommerce.saga.inventory.repository;
import com.ecommerce.saga.inventory.entity.StockReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface StockReservationRepository extends JpaRepository<StockReservation, Long> {
    Optional<StockReservation> findBySagaId(String sagaId);
}
