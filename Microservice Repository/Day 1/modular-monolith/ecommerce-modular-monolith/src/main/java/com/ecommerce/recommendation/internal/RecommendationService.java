package com.ecommerce.recommendation.internal;

import com.ecommerce.catalog.api.CatalogExternalAPI;
import com.ecommerce.recommendation.api.RecommendationExternalAPI;
import com.ecommerce.recommendation.api.RecommendedProductDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.LongStream;

@Service
@RequiredArgsConstructor
public class RecommendationService implements RecommendationExternalAPI {

    private final CatalogExternalAPI catalogExternalAPI;

    @Override
    public List<RecommendedProductDTO> getRecommendations(String userId) {
        // Mock: suggest products 1-3 if they exist.
        // Translation happens here — Catalog's ProductDTO is mapped to our own type.
        return LongStream.rangeClosed(1, 3)
                .mapToObj(catalogExternalAPI::getProduct)
                .filter(java.util.Optional::isPresent)
                .map(java.util.Optional::get)
                .map(p -> RecommendedProductDTO.builder()
                        .productId(p.getId())
                        .name(p.getName())
                        .price(p.getPrice())
                        .build())
                .toList();
    }
}
