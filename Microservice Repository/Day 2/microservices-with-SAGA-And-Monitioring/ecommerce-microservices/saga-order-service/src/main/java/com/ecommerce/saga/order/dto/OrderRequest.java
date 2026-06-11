package com.ecommerce.saga.order.dto;
import lombok.Data;
import java.math.BigDecimal;
/** Incoming request to place an order via the saga orchestrator. */
@Data
public class OrderRequest {
    private String userId;
    private String productId;
    private int    quantity;
    private BigDecimal amount;
    /** Demo flag: force inventory step to fail */
    private boolean failInventory;
    /** Demo flag: force payment step to fail */
    private boolean failPayment;
}
