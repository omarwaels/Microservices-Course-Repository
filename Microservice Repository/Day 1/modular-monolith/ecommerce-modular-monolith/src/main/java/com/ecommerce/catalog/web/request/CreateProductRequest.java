package com.ecommerce.catalog.web.request;

import com.ecommerce.shared.domain.Money;
import lombok.Data;

/**
 * HTTP request body for product creation.
 * Keeps domain entity constructors protected.
 */
@Data
public class CreateProductRequest {
    private String name;
    private String description;
    private Money price;
    private Integer stock;
}
