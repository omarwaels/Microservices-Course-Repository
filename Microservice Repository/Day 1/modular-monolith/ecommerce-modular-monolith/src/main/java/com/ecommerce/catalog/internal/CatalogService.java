package com.ecommerce.catalog.internal;

import com.ecommerce.catalog.api.CatalogExternalAPI;
import com.ecommerce.catalog.api.ProductDTO;
import com.ecommerce.catalog.domain.Product;
import com.ecommerce.catalog.domain.ProductRepository;
import com.ecommerce.shared.domain.Money;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CatalogService implements CatalogExternalAPI {

    private final ProductRepository productRepository;

    public List<ProductDTO> getAllProducts() {
        return productRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public ProductDTO createProduct(String name, String description, Money price, Integer stock) {
        Product product = Product.create(name, description, price, stock);
        return toDTO(productRepository.save(product));
    }

    @Override
    public Optional<ProductDTO> getProduct(Long productId) {
        return productRepository.findById(productId).map(this::toDTO);
    }

    @Override
    public boolean exists(Long productId) {
        return productRepository.existsById(productId);
    }

    // ── Private mapping ───────────────────────────────────────────────────────

    private ProductDTO toDTO(Product p) {
        return ProductDTO.builder()
                .id(p.getId())
                .name(p.getName())
                .price(p.getPrice())
                .build();
    }
}
