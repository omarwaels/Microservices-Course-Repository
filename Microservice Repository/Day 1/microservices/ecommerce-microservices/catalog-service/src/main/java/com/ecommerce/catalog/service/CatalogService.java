package com.ecommerce.catalog.service;

import com.ecommerce.catalog.entity.Product;
import com.ecommerce.catalog.repository.ProductRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CatalogService {
    private final ProductRepository productRepository;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }

    @PostConstruct
    public void initData() {
        productRepository.save(new Product(null, "Laptop", "High-end gaming laptop", new BigDecimal("1200.00"), 10));
        productRepository.save(new Product(null, "Smartphone", "Latest model smartphone", new BigDecimal("800.00"), 20));
        productRepository.save(new Product(null, "Headphones", "Noise-cancelling headphones", new BigDecimal("200.00"), 50));
    }
}
