package com.ecommerce.recommendation.service;

import com.ecommerce.recommendation.client.CatalogClient;
import com.ecommerce.recommendation.dto.ProductDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecommendationService {
    private final CatalogClient catalogClient;

    public List<ProductDTO> getRecommendations() {
        List<ProductDTO> allProducts = catalogClient.getAllProducts();
        if (allProducts.isEmpty()) {
            return Collections.emptyList();
        }
        // Suggest a random subset (e.g., up to 3 products)
        Collections.shuffle(allProducts);
        return allProducts.stream().limit(3).collect(Collectors.toList());
    }
}
