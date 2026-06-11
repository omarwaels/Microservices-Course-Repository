package com.example.ecommerce.controller;

import com.example.ecommerce.entity.Cart;
import com.example.ecommerce.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;

    @GetMapping("/{userId}")
    public Cart getCart(@PathVariable String userId) { return cartService.getCart(userId); }

    @PostMapping("/{userId}/add/{productId}")
    public void add(@PathVariable String userId, @PathVariable Long productId) {
        cartService.addToCart(userId, productId);
    }
}
