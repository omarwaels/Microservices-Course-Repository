package com.example.ecommerce.service;

import org.springframework.stereotype.Service;

@Service
public class PaymentService {
    public boolean processPayment(String userId, Double amount) {
        System.out.println("Processing payment for user " + userId + " of amount " + amount);
        return true; // Mock success
    }
}
