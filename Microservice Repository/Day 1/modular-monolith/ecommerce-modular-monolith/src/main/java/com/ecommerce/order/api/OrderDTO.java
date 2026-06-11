package com.ecommerce.order.api;

import com.ecommerce.shared.domain.Money;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Public view of an Order — the only type other modules may depend on.
 */
@Data
@Builder
public class OrderDTO {
    private Long id;
    private String userId;
    private LocalDateTime orderDate;
    private Money totalAmount;
    private String status;
    private List<OrderItemDTO> items;
}
