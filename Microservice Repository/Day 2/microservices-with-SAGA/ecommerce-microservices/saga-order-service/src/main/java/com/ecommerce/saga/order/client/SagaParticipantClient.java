package com.ecommerce.saga.order.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Map;

/**
 * HTTP client that the orchestrator uses to call the saga participant services.
 *
 * URLs are resolved via Eureka (LoadBalanced RestTemplate), so
 * service names match spring.application.name in each participant.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class SagaParticipantClient {

    private final RestTemplate restTemplate;

    @Value("${saga.inventory.url:http://saga-inventory-service}")
    private String inventoryUrl;

    @Value("${saga.payment.url:http://saga-payment-service}")
    private String paymentUrl;

    // ── Inventory steps ──────────────────────────────────────────────────────

    /** Forward: reserve stock */
    public String reserveInventory(String sagaId, String productId, int quantity, boolean fail) {
        Map<String, Object> body = Map.of(
                "sagaId",         sagaId,
                "productId",      productId,
                "quantity",       quantity,
                "failInventory",  fail
        );
        return callParticipant(inventoryUrl + "/saga/inventory/reserve", body);
    }

    /** Compensation: release stock reservation */
    public String releaseInventory(String sagaId) {
        return callParticipant(inventoryUrl + "/saga/inventory/release",
                Map.of("sagaId", sagaId));
    }

    // ── Payment steps ────────────────────────────────────────────────────────

    /** Forward: charge user */
    public String chargePayment(String sagaId, String userId, BigDecimal amount, boolean fail) {
        Map<String, Object> body = Map.of(
                "sagaId",       sagaId,
                "userId",       userId,
                "amount",       amount,
                "failPayment",  fail
        );
        return callParticipant(paymentUrl + "/saga/payment/charge", body);
    }

    /** Compensation: refund user */
    public String refundPayment(String sagaId) {
        return callParticipant(paymentUrl + "/saga/payment/refund",
                Map.of("sagaId", sagaId));
    }

    // ── Internal helper ──────────────────────────────────────────────────────

    private String callParticipant(String url, Map<String, Object> body) {
        try {
            Map<?, ?> response = restTemplate.postForObject(url, body, Map.class);
            return response != null ? response.get("status").toString() : "ERROR";
        } catch (Exception e) {
            log.error("Call to {} failed: {}", url, e.getMessage());
            return "ERROR";
        }
    }
}
