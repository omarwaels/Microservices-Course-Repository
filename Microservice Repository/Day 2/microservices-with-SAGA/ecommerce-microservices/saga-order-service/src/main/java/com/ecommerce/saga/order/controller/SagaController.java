package com.ecommerce.saga.order.controller;

import com.ecommerce.saga.order.dto.OrderRequest;
import com.ecommerce.saga.order.dto.SagaResult;
import com.ecommerce.saga.order.service.SagaOrchestrator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST entry-point for the Saga demo.
 *
 *  POST /saga/order
 *
 * Pass failInventory / failPayment as JSON body flags to trigger
 * the compensation paths and observe the sagaLog.
 */
@RestController
@RequestMapping("/saga")
@RequiredArgsConstructor
public class SagaController {

    private final SagaOrchestrator orchestrator;

    @PostMapping("/order")
    public ResponseEntity<SagaResult> placeOrder(@RequestBody OrderRequest request) {
        SagaResult result = orchestrator.execute(request);
        return ResponseEntity.ok(result);
    }
}
