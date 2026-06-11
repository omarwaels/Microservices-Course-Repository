package com.ecommerce.tpc.coordinator;

import com.ecommerce.tpc.dto.OrderRequest;
import com.ecommerce.tpc.dto.TransactionResult;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST endpoints to trigger 2PC demos.
 *
 *  POST /2pc/order               – happy path (both participants succeed)
 *  POST /2pc/order?failInventory – inventory participant aborts
 *  POST /2pc/order?failPayment   – payment participant aborts
 */
@RestController
@RequestMapping("/2pc")
@RequiredArgsConstructor
public class TwoPhaseCommitController {

    private final TwoPhaseCommitCoordinator coordinator;

    @PostMapping("/order")
    public ResponseEntity<TransactionResult> placeOrder(
            @RequestBody OrderRequest request,
            @RequestParam(defaultValue = "false") boolean failInventory,
            @RequestParam(defaultValue = "false") boolean failPayment) {

        TransactionResult result = coordinator.execute(request, failInventory, failPayment);
        return ResponseEntity.ok(result);
    }
}
