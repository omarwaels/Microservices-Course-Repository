package com.example.ecommerce.service;

import com.example.ecommerce.entity.Order;
import com.example.ecommerce.entity.OrderItem;
import com.example.ecommerce.entity.Product;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecommendationService {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public List<Product> recommendProducts(String userId) {
        // Simple logic: recommend products from previous orders
        List<Order> orders = orderRepository.findByUserId(userId);
        List<Long> boughtProductIds = orders.stream()
                .flatMap(o -> o.getItems().stream())
                .map(i -> i.getProduct().getId())
                .collect(Collectors.toList());

        return productRepository.findAll().stream()
                .filter(p -> !boughtProductIds.contains(p.getId()))
                .limit(5)
                .collect(Collectors.toList());
    }
}
