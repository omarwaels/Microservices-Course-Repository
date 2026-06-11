package com.ecommerce.saga.inventory.entity;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name = "product")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class Product {
    @Id private String productId;
    private int stock;
}
