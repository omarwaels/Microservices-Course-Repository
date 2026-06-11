
package com.ecommerce.inventory.controller;

import com.ecommerce.inventory.dto.InventoryRequest;
import com.ecommerce.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService service;

    @PostMapping("/prepare")
    public Map<String, Object> prepare(@RequestBody InventoryRequest request) {
        boolean prepared = service.prepare(request);
        return Map.of("status", prepared ? "PREPARED" : "ABORTED");
    }

    @PostMapping("/commit")
    public Map<String, Object> commit(@RequestBody InventoryRequest request) {
        service.commit(request);
        return Map.of("status", "COMMITTED");
    }

    @PostMapping("/rollback")
    public Map<String, Object> rollback(@RequestBody InventoryRequest request) {
        service.rollback(request);
        return Map.of("status", "ROLLED_BACK");
    }
}
