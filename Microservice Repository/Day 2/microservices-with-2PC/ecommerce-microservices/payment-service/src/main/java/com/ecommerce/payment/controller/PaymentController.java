
package com.ecommerce.payment.controller;

import com.ecommerce.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService service;

    @PostMapping("/prepare")
    public Map<String, Object> prepare(@RequestBody Map<String, Object> request) {

        boolean prepared = service.prepare(
                request.get("transactionId").toString(),
                request.get("userId").toString(),
                Integer.parseInt(request.get("amount").toString()),
                Boolean.TRUE.equals(request.get("fail"))
        );

        return Map.of(
                "status",
                prepared ? "PREPARED" : "ABORTED"
        );
    }

    @PostMapping("/commit")
    public Map<String, Object> commit(@RequestBody Map<String, Object> request) {

        service.commit(
                request.get("transactionId").toString(),
                Integer.parseInt(request.get("amount").toString())
        );

        return Map.of("status", "COMMITTED");
    }

    @PostMapping("/rollback")
    public Map<String, Object> rollback(@RequestBody Map<String, Object> request) {

        service.rollback(
                request.get("transactionId").toString()
        );

        return Map.of("status", "ROLLED_BACK");
    }

    @GetMapping("/{userId}/balance")
    public Map<String, Object> getBalance(@PathVariable String userId) {
        return Map.of(
                "userId", userId,
                "balance", service.getBalance(userId)
        );
    }
}
