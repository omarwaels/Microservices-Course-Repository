package com.example.ecommerce.service;

import com.example.ecommerce.entity.Cart;
import com.example.ecommerce.entity.Order;
import com.example.ecommerce.entity.OrderItem;
import com.example.ecommerce.entity.Product;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final PaymentService paymentService;
    private final ProductRepository productRepository;

    @Transactional
    public Order checkout(String userId) {
        Cart cart = cartService.getCart(userId);
        if (cart.getProducts().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        Double total = cart.getProducts().stream().mapToDouble(Product::getPrice).sum();

        if (paymentService.processPayment(userId, total)) {
            Order order = new Order();
            order.setUserId(userId);
            order.setTotalAmount(total);
            order.setStatus("PAID");
            
            order.setItems(cart.getProducts().stream().map(p -> {
                OrderItem item = new OrderItem();
                item.setProduct(p);
                item.setQuantity(1);
                // Directly updating product stock in order service - High Coupling!
                p.setStockQuantity(p.getStockQuantity() - 1);
                productRepository.save(p);
                return item;
            }).collect(Collectors.toList()));

            Order savedOrder = orderRepository.save(order);
            cartService.clearCart(userId);
            return savedOrder;
        } else {
            throw new RuntimeException("Payment failed");
        }
    }
}
