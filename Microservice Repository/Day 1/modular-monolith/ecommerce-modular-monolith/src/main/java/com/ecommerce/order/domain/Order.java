package com.ecommerce.order.domain;

import com.ecommerce.shared.domain.Money;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Order aggregate root.
 * Status transitions are controlled by the aggregate itself.
 */
@Entity
@Table(name = "order_orders")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Order {

    public enum Status { PENDING, PLACED, CANCELLED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String userId;
    private LocalDateTime orderDate;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "total_amount")),
            @AttributeOverride(name = "currency", column = @Column(name = "total_currency"))
    })
    private Money totalAmount;

    @Enumerated(EnumType.STRING)
    private Status status;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "order_id")
    private List<OrderItem> items = new ArrayList<>();

    /**
     * Factory: creates a PENDING order from item snapshots.
     */
    public static Order create(String userId, List<OrderItem> orderItems) {
        if (orderItems == null || orderItems.isEmpty()) {
            throw new IllegalArgumentException("Order must have at least one item");
        }
        Order order = new Order();
        order.userId = userId;
        order.orderDate = LocalDateTime.now();
        order.status = Status.PENDING;
        order.items.addAll(orderItems);
        order.totalAmount = orderItems.stream()
                .map(OrderItem::subtotal)
                .reduce(Money.zero(), Money::add);
        return order;
    }

    public void markPlaced() {
        if (this.status != Status.PENDING) {
            throw new IllegalStateException("Only PENDING orders can be placed");
        }
        this.status = Status.PLACED;
    }

    public void cancel() {
        if (this.status == Status.CANCELLED) {
            throw new IllegalStateException("Order is already cancelled");
        }
        this.status = Status.CANCELLED;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }
}
