package com.ecommerce.order.client;

import com.ecommerce.order.dto.CartItem;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "cart-service")
public interface CartClient {
    @GetMapping("/api/cart/{userId}")
    List<CartItem> getCart(@PathVariable("userId") String userId);

    @DeleteMapping("/api/cart/{userId}")
    void clearCart(@PathVariable("userId") String userId);
}
