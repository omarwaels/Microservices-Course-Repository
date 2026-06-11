# Distributed Transaction Patterns

This repository now includes two stand-alone demo modules that illustrate
the most important distributed transaction patterns taught in the course.

---

## 1. Two-Phase Commit (2PC)  ·  `two-phase-commit-demo`  ·  port 8090

### Concept

```
  Coordinator
      │
      ├─── Phase 1: PREPARE ──►  Participant A (Inventory)
      │                      ──►  Participant B (Payment)
      │
      │    wait for votes …
      │
      ├─ All PREPARED? ── Phase 2: COMMIT ──► A, B  → committed atomically
      └─ Any ABORTED?  ── Phase 2: ABORT  ──► A, B  → rolled back atomically
```

**Key property**: every participant either commits or aborts together.
No participant commits unless the coordinator gives the green light.

### Trying it

Start the service:
```bash
cd two-phase-commit-demo
mvn spring-boot:run
```

Happy path – both participants succeed:
```bash
curl -s -X POST http://localhost:8090/2pc/order \
     -H 'Content-Type: application/json' \
     -d '{"userId":"u1","productId":"p42","quantity":2,"amount":59.99}' | jq .
```

Abort path – force inventory failure:
```bash
curl -s -X POST "http://localhost:8090/2pc/order?failInventory=true" \
     -H 'Content-Type: application/json' \
     -d '{"userId":"u1","productId":"p42","quantity":2,"amount":59.99}' | jq .
```

Abort path – force payment failure:
```bash
curl -s -X POST "http://localhost:8090/2pc/order?failPayment=true" \
     -H 'Content-Type: application/json' \
     -d '{"userId":"u1","productId":"p42","quantity":2,"amount":59.99}' | jq .
```

### What to observe

The JSON response includes a `phaseLog` array.  Each element is one
message the coordinator or a participant would write.  Read it top-to-bottom
to walk through the protocol step by step.

### Trade-offs

| Pro | Con |
|-----|-----|
| True atomicity | Coordinator is a single point of failure |
| Simple to reason about | Participants hold locks until Phase 2 |
| Widely supported (XA) | Blocking – poor latency under failure |

---

## 2. Saga Pattern (Orchestrator variant)  ·  ports 8091 / 8092 / 8093

### Three services

| Service | Port | Role |
|---------|------|------|
| `saga-order-service`     | 8091 | Orchestrator |
| `saga-inventory-service` | 8092 | Participant – stock reservations |
| `saga-payment-service`   | 8093 | Participant – payment charges |

### Concept

```
  Orchestrator (saga-order-service)
      │
      Step 1 ──► Inventory: reserve stock
      │              success → proceed
      │              fail    → (nothing to compensate yet) → COMPENSATED
      │
      Step 2 ──► Payment: charge user
                     success → COMPLETED
                     fail    → COMPENSATE Step 1
                                  │
                                  └──► Inventory: release reservation
                               → COMPENSATED
```

Unlike 2PC, each step commits locally and immediately.
If a later step fails, earlier steps are **compensated** (undone) by
dedicated compensation transactions.

### Trying it

Start all three services (each in a separate terminal):
```bash
cd saga-inventory-service && mvn spring-boot:run   # port 8092
cd saga-payment-service   && mvn spring-boot:run   # port 8093
cd saga-order-service     && mvn spring-boot:run   # port 8091
```

Happy path:
```bash
curl -s -X POST http://localhost:8091/saga/order \
     -H 'Content-Type: application/json' \
     -d '{"userId":"u1","productId":"p42","quantity":2,"amount":59.99,
          "failInventory":false,"failPayment":false}' | jq .
```

Inventory fails (no compensation needed):
```bash
curl -s -X POST http://localhost:8091/saga/order \
     -H 'Content-Type: application/json' \
     -d '{"userId":"u1","productId":"p42","quantity":2,"amount":59.99,
          "failInventory":true,"failPayment":false}' | jq .
```

Payment fails (compensation releases the inventory reservation):
```bash
curl -s -X POST http://localhost:8091/saga/order \
     -H 'Content-Type: application/json' \
     -d '{"userId":"u1","productId":"p42","quantity":2,"amount":59.99,
          "failInventory":false,"failPayment":true}' | jq .
```

### What to observe

The JSON response includes a `sagaLog` array.  Follow it to see:
- each forward step being executed
- the failure point
- compensation transactions executing in reverse order

### Trade-offs

| Pro | Con |
|-----|-----|
| No distributed locks | Only eventual consistency |
| Services stay autonomous | Must code compensation for every step |
| Resilient to coordinator restart | Harder to reason about concurrent sagas |
| Works across heterogeneous systems | |

---

## Pattern Comparison

```
                  2PC                         SAGA
 ─────────────────────────────────────────────────────────────────
 Consistency  Strong (ACID across nodes)   Eventual consistency
 Locking      Global locks in Phase 1      No cross-service locks
 Latency      High (waits for all votes)   Low (local commits)
 Failure      Coordinator crash = stuck    Can always compensate
 Complexity   Simple protocol              Compensation code needed
 Best for     Short, critical transactions Long, business workflows
```

---

## H2 Console (for inspection)

All four demo services use an in-memory H2 database.
While a service is running browse to its console:

| Service | URL |
|---------|-----|
| 2PC demo         | http://localhost:8090/h2-console  (JDBC: `jdbc:h2:mem:tpcdb`)   |
| Saga order       | http://localhost:8091/h2-console  (JDBC: `jdbc:h2:mem:sagadb`)  |
| Saga inventory   | http://localhost:8092/h2-console  (JDBC: `jdbc:h2:mem:invdb`)   |
| Saga payment     | http://localhost:8093/h2-console  (JDBC: `jdbc:h2:mem:paydb`)   |

Use the H2 console to inspect `TRANSACTION_LOG`, `PARTICIPANT_LOCK`,
`SAGA_STATE`, `STOCK_RESERVATION`, and `PAYMENT_TRANSACTION` tables
in real time as you fire requests.
