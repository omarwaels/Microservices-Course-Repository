package com.ecommerce.saga.payment.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
@Entity @Table(name = "account")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class Account {
    @Id private String userId;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal balance;
}
