package com.ecommerce.catalog.domain;

import com.ecommerce.shared.domain.Money;
import jakarta.persistence.*;
import lombok.*;

/**
 * Catalog aggregate root.
 * Encapsulates invariants: price must be positive, stock cannot go negative.
 */
@Entity
@Table(name = "catalog_products")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "price_amount")),
            @AttributeOverride(name = "currency", column = @Column(name = "price_currency"))
    })
    private Money price;
    private Integer stock;

    public static Product create(String name, String description, Money price, Integer stock) {
        if (price == null || !price.isPositive()) {
            throw new IllegalArgumentException("Price must be positive");
        }
        if (stock == null || stock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative");
        }
        return new Product(null, name, description, price, stock);
    }

    public boolean isAvailable() {
        return stock != null && stock > 0;
    }

    public void reduceStock(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");
        if (this.stock < quantity) throw new IllegalStateException("Insufficient stock for product: " + id);
        this.stock -= quantity;
    }

    public void updateDetails(String name, String description, Money price) {
        if (price != null && !price.isPositive()) {
            throw new IllegalArgumentException("Price must be positive");
        }
        if (name != null) this.name = name;
        if (description != null) this.description = description;
        if (price != null) this.price = price;
    }
}
