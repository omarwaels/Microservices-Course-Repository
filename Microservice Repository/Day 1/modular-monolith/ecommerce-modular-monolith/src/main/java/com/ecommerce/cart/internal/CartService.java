package com.ecommerce.cart.internal;

import com.ecommerce.cart.api.CartDTO;
import com.ecommerce.cart.api.CartExternalAPI;
import com.ecommerce.cart.api.CartItemDTO;
import com.ecommerce.cart.domain.Cart;
import com.ecommerce.cart.domain.CartRepository;
import com.ecommerce.catalog.api.CatalogExternalAPI;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService implements CartExternalAPI {

    private final CartRepository cartRepository;
    private final CatalogExternalAPI catalogExternalAPI;

    @Transactional
    public CartDTO addItemToCart(String userId, Long productId, Integer quantity) {
        if (!catalogExternalAPI.exists(productId)) {
            throw new IllegalArgumentException("Product not found in catalog: " + productId);
        }
        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> Cart.forUser(userId));

        // Behaviour lives in the aggregate, not here
        cart.addItem(productId, quantity);

        return toDTO(cartRepository.save(cart));
    }

    @Override
    public Optional<CartDTO> getCartByUserId(String userId) {
        return cartRepository.findByUserId(userId).map(this::toDTO);
    }

    @Override
    @Transactional
    public void clearCart(String userId) {
        cartRepository.findByUserId(userId).ifPresent(cart -> {
            cart.clear();
            cartRepository.save(cart);
        });
    }

    // ── Private mapping ───────────────────────────────────────────────────────

    private CartDTO toDTO(Cart cart) {
        return CartDTO.builder()
                .id(cart.getId())
                .userId(cart.getUserId())
                .items(cart.getItems().stream()
                        .map(i -> CartItemDTO.builder()
                                .productId(i.getProductId())
                                .quantity(i.getQuantity())
                                .build())
                        .collect(Collectors.toList()))
                .build();
    }
}
