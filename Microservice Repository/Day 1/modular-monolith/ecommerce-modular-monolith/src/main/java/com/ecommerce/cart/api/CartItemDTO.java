package com.ecommerce.cart.api;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CartItemDTO {
    private Long productId;
    private Integer quantity;
}
