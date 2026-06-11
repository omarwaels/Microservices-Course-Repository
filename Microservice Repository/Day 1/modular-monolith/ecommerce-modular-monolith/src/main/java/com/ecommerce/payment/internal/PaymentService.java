package com.ecommerce.payment.internal;

import com.ecommerce.payment.api.PaymentExternalAPI;
import com.ecommerce.payment.api.PaymentFailedException;
import com.ecommerce.payment.domain.Payment;
import com.ecommerce.payment.domain.PaymentRepository;
import com.ecommerce.shared.domain.Money;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaymentService implements PaymentExternalAPI {

    private final PaymentRepository paymentRepository;

    @Override
    @Transactional
    public String processPayment(String userId, Money amount) {
        // Mock: always succeeds — replace with real gateway integration
        Payment payment = Payment.success(userId, amount);
        paymentRepository.save(payment);
        return payment.getTransactionId();
    }
}
