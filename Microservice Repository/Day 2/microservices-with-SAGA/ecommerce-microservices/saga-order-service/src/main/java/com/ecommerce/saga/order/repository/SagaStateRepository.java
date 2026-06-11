package com.ecommerce.saga.order.repository;
import com.ecommerce.saga.order.entity.SagaState;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface SagaStateRepository extends JpaRepository<SagaState, Long> {
    Optional<SagaState> findBySagaId(String sagaId);
}
