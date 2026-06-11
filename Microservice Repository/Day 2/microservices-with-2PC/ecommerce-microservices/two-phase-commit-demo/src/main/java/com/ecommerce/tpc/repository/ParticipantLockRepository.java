package com.ecommerce.tpc.repository;
import com.ecommerce.tpc.entity.ParticipantLock;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ParticipantLockRepository extends JpaRepository<ParticipantLock, Long> {
    List<ParticipantLock> findByTransactionId(String transactionId);
    void deleteByTransactionId(String transactionId);
}
