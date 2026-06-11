package com.ecommerce.cart.api;

import java.util.Optional;

public interface CartExternalAPI {
    Optional<CartDTO> getCartByUserId(String userId);
    void clearCart(String userId);
}
