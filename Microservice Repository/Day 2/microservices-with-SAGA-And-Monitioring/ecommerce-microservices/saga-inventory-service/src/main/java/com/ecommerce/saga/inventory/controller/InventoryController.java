package com.ecommerce.saga.inventory.controller;

import com.ecommerce.saga.inventory.dto.ReserveRequest;
import com.ecommerce.saga.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

/**
 * REST endpoints called by the saga orchestrator.
 *
 *  POST /saga/inventory/reserve  – forward step (deduct stock)
 *  POST /saga/inventory/release  – compensation step (return stock)
 */
@RestController
@RequestMapping("/saga/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService service;

    @PostMapping("/reserve")
    public Map<String, Object> reserve(@RequestBody ReserveRequest request) {
        boolean ok = service.reserve(request);
        return Map.of("sagaId", request.getSagaId(),
                      "status", ok ? "RESERVED" : "FAILED");
    }

    @PostMapping("/release")
    public Map<String, Object> release(@RequestBody Map<String, String> body) {
        service.release(body.get("sagaId"));
        return Map.of("sagaId", body.get("sagaId"), "status", "RELEASED");
    }
}
