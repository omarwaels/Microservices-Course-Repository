package com.ecommerce.recommendation.client;

import com.ecommerce.recommendation.dto.ProductDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(name = "catalog-service")
public interface CatalogClient {
    @GetMapping("/api/catalog")
    List<ProductDTO> getAllProducts();
}
