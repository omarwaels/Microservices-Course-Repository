package com.ecommerce.order.internal;

import com.ecommerce.cart.api.CartDTO;
import com.ecommerce.cart.api.CartExternalAPI;
import com.ecommerce.catalog.api.CatalogExternalAPI;
import com.ecommerce.catalog.api.ProductDTO;
import com.ecommerce.order.api.OrderDTO;
import com.ecommerce.order.api.OrderExternalAPI;
import com.ecommerce.order.api.OrderItemDTO;
import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderItem;
import com.ecommerce.order.domain.OrderRepository;
import com.ecommerce.payment.api.PaymentExternalAPI;
import com.ecommerce.payment.api.PaymentFailedException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService implements OrderExternalAPI {

    private final OrderRepository orderRepository;
    private final CartExternalAPI cartExternalAPI;
    private final PaymentExternalAPI paymentExternalAPI;
    private final CatalogExternalAPI catalogExternalAPI;

    @Override
    @Transactional
    public OrderDTO placeOrder(String userId) {
        CartDTO cart = cartExternalAPI.getCartByUserId(userId)
                .orElseThrow(() -> new IllegalStateException("Cart not found for user: " + userId));

        if (cart.getItems().isEmpty()) {
            throw new IllegalStateException("Cannot place an order with an empty cart");
        }

        List<OrderItem> orderItems = cart.getItems().stream()
                .map(cartItem -> {
                    ProductDTO product = catalogExternalAPI.getProduct(cartItem.getProductId())
                            .orElseThrow(() -> new IllegalStateException("Product not found: " + cartItem.getProductId()));
                    return new OrderItem(cartItem.getProductId(), cartItem.getQuantity(), product.getPrice());
                })
                .collect(Collectors.toList());

        Order order = Order.create(userId, orderItems);

        // Process payment — throws PaymentFailedException on failure
        paymentExternalAPI.processPayment(userId, order.getTotalAmount());

        order.markPlaced();
        Order saved = orderRepository.save(order);

        cartExternalAPI.clearCart(userId);

        return toDTO(saved);
    }

    @Override
    public List<OrderDTO> getUserOrders(String userId) {
        return orderRepository.findByUserId(userId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<OrderDTO> getOrder(Long orderId) {
        return orderRepository.findById(orderId).map(this::toDTO);
    }

    // ── Private mapping ───────────────────────────────────────────────────────

    private OrderDTO toDTO(Order order) {
        return OrderDTO.builder()
                .id(order.getId())
                .userId(order.getUserId())
                .orderDate(order.getOrderDate())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus().name())
                .items(order.getItems().stream()
                        .map(i -> OrderItemDTO.builder()
                                .productId(i.getProductId())
                                .quantity(i.getQuantity())
                                .unitPrice(i.getUnitPrice())
                                .subtotal(i.subtotal())
                                .build())
                        .collect(Collectors.toList()))
                .build();
    }
}
