package com.ecommerce.cart.domain;

import jakarta.persistence.*;
import lombok.*;

/**
 * CartItem value-object owned by Cart.
 * Quantity must always be positive.
 */
@Entity
@Table(name = "cart_items")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long productId;
    private Integer quantity;

    CartItem(Long productId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Cart item quantity must be positive");
        }
        this.productId = productId;
        this.quantity = quantity;
    }

    void increaseQuantity(int delta) {
        if (delta <= 0) throw new IllegalArgumentException("Delta must be positive");
        this.quantity += delta;
    }
}
