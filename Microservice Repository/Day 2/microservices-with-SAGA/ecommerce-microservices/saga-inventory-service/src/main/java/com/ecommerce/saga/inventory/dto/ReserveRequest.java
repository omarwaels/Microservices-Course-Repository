package com.ecommerce.saga.inventory.dto;
import lombok.Data;
@Data
public class ReserveRequest {
    private String sagaId;
    private String productId;
    private int    quantity;
    private boolean failInventory;
}
