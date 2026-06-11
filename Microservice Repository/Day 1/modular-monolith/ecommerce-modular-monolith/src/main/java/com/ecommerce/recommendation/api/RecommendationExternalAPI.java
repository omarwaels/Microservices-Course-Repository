package com.ecommerce.recommendation.api;

import java.util.List;

public interface RecommendationExternalAPI {
    /**
     * Returns product recommendations for the given user.
     * Uses Recommendation's own DTO — not Catalog's ProductDTO.
     */
    List<RecommendedProductDTO> getRecommendations(String userId);
}
