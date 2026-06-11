package com.ecommerce.order.api;

import java.util.List;
import java.util.Optional;

/**
 * Public contract for the Order bounded context.
 * Other modules must use only this interface — never OrderService directly.
 */
public interface OrderExternalAPI {
    OrderDTO placeOrder(String userId);
    List<OrderDTO> getUserOrders(String userId);
    Optional<OrderDTO> getOrder(Long orderId);
}
