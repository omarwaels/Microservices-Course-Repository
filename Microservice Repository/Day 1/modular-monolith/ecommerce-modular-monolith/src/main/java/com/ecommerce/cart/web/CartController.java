package com.ecommerce.cart.web;

import com.ecommerce.cart.api.CartDTO;
import com.ecommerce.cart.internal.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    // CartService is fine to inject directly here because CartController lives
    // inside the cart module itself. For addItemToCart (not on the public API),
    // we go through CartService. For cross-module calls, others use CartExternalAPI.
    private final CartService cartService;

    @PostMapping("/{userId}/items")
    public CartDTO addItem(
            @PathVariable String userId,
            @RequestParam Long productId,
            @RequestParam Integer quantity) {
        return cartService.addItemToCart(userId, productId, quantity);
    }

    @GetMapping("/{userId}")
    public CartDTO getCart(@PathVariable String userId) {
        return cartService.getCartByUserId(userId).orElseThrow();
    }
}
