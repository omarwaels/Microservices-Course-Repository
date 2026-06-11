package com.ecommerce.payment.controller;

import com.ecommerce.payment.dto.PaymentRequest;
import com.ecommerce.payment.dto.PaymentResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @PostMapping("/process")
    public PaymentResponse processPayment(@RequestBody PaymentRequest request) {
        // Mock success/failure. For now, let's just return success.
        // If amount is negative, fail.
        if (request.getAmount().doubleValue() < 0) {
            return new PaymentResponse(null, "FAILED");
        }
        return new PaymentResponse(UUID.randomUUID().toString(), "SUCCESS");
    }
}
