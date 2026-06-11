package com.ecommerce.tpc.dto;
import lombok.Data;
import java.math.BigDecimal;

/** Incoming request to place an order via 2PC. */
@Data
public class OrderRequest {
    private String userId;
    private String productId;
    private int quantity;
    private BigDecimal amount;
}
