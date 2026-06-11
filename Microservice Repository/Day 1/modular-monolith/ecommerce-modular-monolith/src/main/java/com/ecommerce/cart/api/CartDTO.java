package com.ecommerce.cart.api;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class CartDTO {
    private Long id;
    private String userId;
    private List<CartItemDTO> items;
}
