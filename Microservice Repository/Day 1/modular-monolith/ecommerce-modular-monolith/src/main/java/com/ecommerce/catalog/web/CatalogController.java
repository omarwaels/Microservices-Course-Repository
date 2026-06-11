package com.ecommerce.catalog.web;

import com.ecommerce.catalog.api.ProductDTO;
import com.ecommerce.catalog.internal.CatalogService;
import com.ecommerce.catalog.web.request.CreateProductRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/catalog")
@RequiredArgsConstructor
public class CatalogController {

    // CatalogController lives inside the catalog module — injecting CatalogService directly is fine.
    // External modules use CatalogExternalAPI.
    private final CatalogService catalogService;

    @GetMapping
    public List<ProductDTO> getAllProducts() {
        return catalogService.getAllProducts();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductDTO createProduct(@RequestBody CreateProductRequest request) {
        return catalogService.createProduct(
                request.getName(),
                request.getDescription(),
                request.getPrice(),
                request.getStock()
        );
    }
}
