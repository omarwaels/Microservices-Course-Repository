package com.ecommerce.catalog.api;

import java.util.Optional;

public interface CatalogExternalAPI {
    Optional<ProductDTO> getProduct(Long productId);
    boolean exists(Long productId);
}
