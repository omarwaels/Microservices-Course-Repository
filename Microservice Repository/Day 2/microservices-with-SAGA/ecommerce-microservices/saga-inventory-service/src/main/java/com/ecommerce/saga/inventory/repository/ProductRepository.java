package com.ecommerce.saga.inventory.repository;
import com.ecommerce.saga.inventory.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ProductRepository extends JpaRepository<Product, String> {}
