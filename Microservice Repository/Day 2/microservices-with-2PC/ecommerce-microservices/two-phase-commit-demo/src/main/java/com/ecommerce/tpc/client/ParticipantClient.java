
package com.ecommerce.tpc.client;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class ParticipantClient {

    private final RestTemplate restTemplate;

    public String prepareInventory(Map<String, Object> payload) {
        return call("http://inventory-service/inventory/prepare", payload);
    }

    public String commitInventory(Map<String, Object> payload) {
        return call("http://inventory-service/inventory/commit", payload);
    }

    public String rollbackInventory(Map<String, Object> payload) {
        return call("http://inventory-service/inventory/rollback", payload);
    }

    public String preparePayment(Map<String, Object> payload) {
        return call("http://payment-service/payments/prepare", payload);
    }

    public String commitPayment(Map<String, Object> payload) {
        return call("http://payment-service/payments/commit", payload);
    }

    public String rollbackPayment(Map<String, Object> payload) {
        return call("http://payment-service/payments/rollback", payload);
    }

    private String call(String url, Map<String, Object> payload) {
        Map response = restTemplate.postForObject(url, payload, Map.class);
        return response.get("status").toString();
    }
}
