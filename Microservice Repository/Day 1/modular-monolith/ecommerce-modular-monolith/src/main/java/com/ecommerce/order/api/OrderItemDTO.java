package com.ecommerce.order.api;

import com.ecommerce.shared.domain.Money;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OrderItemDTO {
    private Long productId;
    private Integer quantity;
    private Money unitPrice;
    private Money subtotal;
}
