package com.ecommerce.saga.order.dto;
import lombok.Builder;
import lombok.Data;
import java.util.List;
/** Response returned by the orchestrator after running the full saga. */
@Data @Builder
public class SagaResult {
    private String sagaId;
    /** COMPLETED | COMPENSATED */
    private String outcome;
    /** Step-by-step log for students to follow */
    private List<String> sagaLog;
    private String failureReason;
}
