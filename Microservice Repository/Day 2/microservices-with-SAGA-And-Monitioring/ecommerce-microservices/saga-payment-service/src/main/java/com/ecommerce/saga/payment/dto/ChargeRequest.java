package com.ecommerce.saga.payment.dto;
import lombok.Data;
import java.math.BigDecimal;
@Data
public class ChargeRequest {
    private String sagaId;
    private String userId;
    private BigDecimal amount;
    private boolean failPayment;
}
