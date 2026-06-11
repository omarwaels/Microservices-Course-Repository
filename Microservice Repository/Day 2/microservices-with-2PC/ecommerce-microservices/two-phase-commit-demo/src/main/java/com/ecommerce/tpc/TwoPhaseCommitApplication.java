package com.ecommerce.tpc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Two-Phase Commit demo service.
 *
 * Start this service then call:
 *   curl -s -X POST http://localhost:8090/2pc/order \
 *        -H 'Content-Type: application/json' \
 *        -d '{"userId":"u1","productId":"p42","quantity":2,"amount":59.99}'
 *
 * To see the ABORT path, add ?failInventory=true or ?failPayment=true
 */
@SpringBootApplication
public class TwoPhaseCommitApplication {
    public static void main(String[] args) {
        SpringApplication.run(TwoPhaseCommitApplication.class, args);
    }
}
