package com.ecommerce.payment.domain;

import com.ecommerce.shared.domain.Money;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Payment aggregate root.
 * Records the outcome of a payment attempt.
 */
@Entity
@Table(name = "payment_payments")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Payment {

    public enum Status { SUCCESS, FAILED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String userId;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "payment_amount")),
            @AttributeOverride(name = "currency", column = @Column(name = "payment_currency"))
    })
    private Money amount;
    private String transactionId;

    @Enumerated(EnumType.STRING)
    private Status status;

    private LocalDateTime processedAt;

    public static Payment success(String userId, Money amount) {
        Payment p = new Payment();
        p.userId = userId;
        p.amount = amount;
        p.transactionId = UUID.randomUUID().toString();
        p.status = Status.SUCCESS;
        p.processedAt = LocalDateTime.now();
        return p;
    }

    public static Payment failed(String userId, Money amount) {
        Payment p = new Payment();
        p.userId = userId;
        p.amount = amount;
        p.transactionId = UUID.randomUUID().toString();
        p.status = Status.FAILED;
        p.processedAt = LocalDateTime.now();
        return p;
    }

    public boolean isSuccessful() {
        return status == Status.SUCCESS;
    }
}
