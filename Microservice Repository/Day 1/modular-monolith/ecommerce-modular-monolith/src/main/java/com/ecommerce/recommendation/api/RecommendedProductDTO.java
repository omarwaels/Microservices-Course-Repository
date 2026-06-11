package com.ecommerce.recommendation.api;

import com.ecommerce.shared.domain.Money;
import lombok.Builder;
import lombok.Data;

/**
 * Recommendation's own view of a product.
 * Does NOT leak Catalog's ProductDTO across bounded context boundaries.
 */
@Data
@Builder
public class RecommendedProductDTO {
    private Long productId;
    private String name;
    private Money price;
}
