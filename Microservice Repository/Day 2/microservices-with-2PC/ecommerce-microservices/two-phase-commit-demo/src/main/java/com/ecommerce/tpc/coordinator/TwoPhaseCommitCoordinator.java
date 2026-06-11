
package com.ecommerce.tpc.coordinator;

import com.ecommerce.tpc.client.ParticipantClient;
import com.ecommerce.tpc.dto.OrderRequest;
import com.ecommerce.tpc.dto.TransactionResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@RequiredArgsConstructor
public class TwoPhaseCommitCoordinator {

    private final ParticipantClient client;

    public TransactionResult execute(OrderRequest request,
                                     boolean failInventory,
                                     boolean failPayment) {

        String txId = UUID.randomUUID().toString();
        List<String> logs = new ArrayList<>();

        Map<String, Object> inventoryPayload = Map.of(
                "transactionId", txId,
                "productId", request.getProductId(),
                "quantity", request.getQuantity()
        );

        Map<String, Object> paymentPayload = Map.of(
                "transactionId", txId,
                "userId", request.getUserId(),
                "amount", request.getAmount(),
                "fail", failPayment
        );

        logs.add("PHASE 1 - PREPARE");

        String inventoryVote = failInventory
                ? "ABORTED"
                : client.prepareInventory(inventoryPayload);

        logs.add("Inventory vote = " + inventoryVote);

        String paymentVote = client.preparePayment(paymentPayload);
        logs.add("Payment vote = " + paymentVote);

        boolean commit = "PREPARED".equals(inventoryVote)
                && "PREPARED".equals(paymentVote);

        logs.add("PHASE 2 - " + (commit ? "COMMIT" : "ROLLBACK"));

        if (commit) {
            client.commitInventory(inventoryPayload);
            client.commitPayment(paymentPayload);
        } else {
            client.rollbackInventory(inventoryPayload);
            client.rollbackPayment(paymentPayload);
        }

        return TransactionResult.builder()
                .transactionId(txId)
                .globalOutcome(commit ? "COMMITTED" : "ABORTED")
                .phaseLog(logs)
                .failureReason(commit ? null : "One or more participants failed to prepare")
                .build();
    }
}
