package com.ecommerce.tpc.dto;
import lombok.Builder;
import lombok.Data;
import java.util.List;

/** What the coordinator returns after running the full 2PC protocol. */
@Data @Builder
public class TransactionResult {
    private String transactionId;
    private String globalOutcome;       // COMMITTED | ABORTED
    private List<String> phaseLog;      // step-by-step explanation for the student
    private String failureReason;       // non-null only when ABORTED
}
