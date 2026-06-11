package com.ecommerce.order.web;

import com.ecommerce.order.api.OrderDTO;
import com.ecommerce.order.api.OrderExternalAPI;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    // Inject through the public API interface, not the internal service class
    private final OrderExternalAPI orderExternalAPI;

    @PostMapping("/{userId}")
    public OrderDTO placeOrder(@PathVariable String userId) {
        return orderExternalAPI.placeOrder(userId);
    }

    @GetMapping("/{userId}")
    public List<OrderDTO> getUserOrders(@PathVariable String userId) {
        return orderExternalAPI.getUserOrders(userId);
    }
}
