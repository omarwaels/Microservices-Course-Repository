
package com.ecommerce.inventory.dto;

public record InventoryRequest(String transactionId, String productId, int quantity) {}
