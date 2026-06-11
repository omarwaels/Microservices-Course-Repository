package com.ecommerce.payment.api;

import com.ecommerce.shared.domain.Money;

public interface PaymentExternalAPI {
    /**
     * Attempts to process a payment. Returns the transaction ID on success.
     * Throws PaymentFailedException if payment cannot be processed.
     */
    String processPayment(String userId, Money amount);
}
