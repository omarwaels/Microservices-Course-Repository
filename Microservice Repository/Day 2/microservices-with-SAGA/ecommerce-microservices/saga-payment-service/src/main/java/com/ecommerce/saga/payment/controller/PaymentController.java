package com.ecommerce.saga.payment.controller;

import com.ecommerce.saga.payment.dto.ChargeRequest;
import com.ecommerce.saga.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

/**
 * REST endpoints called by the saga orchestrator.
 *
 *  POST /saga/payment/charge   – forward step (debit account)
 *  POST /saga/payment/refund   – compensation step (credit account)
 *  GET  /saga/payment/{userId}/balance
 */
@RestController
@RequestMapping("/saga/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService service;

    @PostMapping("/charge")
    public Map<String, Object> charge(@RequestBody ChargeRequest request) {
        boolean ok = service.charge(request);
        return Map.of("sagaId", request.getSagaId(),
                      "status", ok ? "CHARGED" : "FAILED");
    }

    @PostMapping("/refund")
    public Map<String, Object> refund(@RequestBody Map<String, String> body) {
        service.refund(body.get("sagaId"));
        return Map.of("sagaId", body.get("sagaId"), "status", "REFUNDED");
    }

    @GetMapping("/{userId}/balance")
    public Map<String, Object> balance(@PathVariable String userId) {
        return Map.of("userId", userId, "balance", service.getBalance(userId));
    }
}
