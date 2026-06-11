package com.ecommerce.recommendation.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Domain concept: a user has viewed or purchased a product.
 * Used by the recommendation engine to personalise suggestions.
 */
@Entity
@Table(name = "recommendation_interactions")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserProductInteraction {

    public enum Type { VIEW, PURCHASE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String userId;
    private Long productId;

    @Enumerated(EnumType.STRING)
    private Type type;

    private LocalDateTime occurredAt;

    public static UserProductInteraction record(String userId, Long productId, Type type) {
        UserProductInteraction i = new UserProductInteraction();
        i.userId = userId;
        i.productId = productId;
        i.type = type;
        i.occurredAt = LocalDateTime.now();
        return i;
    }
}
