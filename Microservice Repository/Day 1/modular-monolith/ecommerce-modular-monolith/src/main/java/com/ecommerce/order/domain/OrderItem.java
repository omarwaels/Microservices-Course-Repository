package com.ecommerce.order.domain;

import com.ecommerce.shared.domain.Money;
import jakarta.persistence.*;
import lombok.*;

/**
 * OrderItem — immutable snapshot of a product at time of purchase.
 */
@Entity
@Table(name = "order_items")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long productId;
    private Integer quantity;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "unit_price_amount")),
            @AttributeOverride(name = "currency", column = @Column(name = "unit_price_currency"))
    })
    private Money unitPrice;

    public OrderItem(Long productId, Integer quantity, Money unitPrice) {
        if (quantity == null || quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");
        if (unitPrice == null || !unitPrice.isPositive()) throw new IllegalArgumentException("Unit price must be positive");
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public Money subtotal() {
        return unitPrice.multiply(quantity);
    }
}
