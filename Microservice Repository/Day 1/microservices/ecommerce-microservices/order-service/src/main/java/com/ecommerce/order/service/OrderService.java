package com.ecommerce.order.service;

import com.ecommerce.order.client.CartClient;
import com.ecommerce.order.client.PaymentClient;
import com.ecommerce.order.dto.CartItem;
import com.ecommerce.order.dto.PaymentRequest;
import com.ecommerce.order.dto.PaymentResponse;
import com.ecommerce.order.entity.Order;
import com.ecommerce.order.entity.OrderItem;
import com.ecommerce.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final CartClient cartClient;
    private final PaymentClient paymentClient;

    public Order placeOrder(String userId) {
        // 1. Get cart items
        List<CartItem> cartItems = cartClient.getCart(userId);
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        // 2. Calculate total
        BigDecimal totalAmount = cartItems.stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 3. Process payment
        PaymentResponse paymentResponse = paymentClient.processPayment(new PaymentRequest("TEMP_ORDER_ID", totalAmount));
        if (!"SUCCESS".equals(paymentResponse.getStatus())) {
            throw new RuntimeException("Payment failed");
        }

        // 4. Save order
        List<OrderItem> orderItems = cartItems.stream()
                .map(item -> OrderItem.builder()
                        .productId(item.getProductId())
                        .productName(item.getProductName())
                        .quantity(item.getQuantity())
                        .price(item.getPrice())
                        .build())
                .collect(Collectors.toList());

        Order order = Order.builder()
                .userId(userId)
                .totalAmount(totalAmount)
                .orderDate(LocalDateTime.now())
                .status("PLACED")
                .transactionId(paymentResponse.getTransactionId())
                .items(orderItems)
                .build();

        Order savedOrder = orderRepository.save(order);

        // 5. Clear cart
        cartClient.clearCart(userId);

        return savedOrder;
    }
}
