# Distributed Transaction Patterns

This repository demonstrates two stand-alone patterns for managing distributed
transactions across microservices, taught side by side so students can compare
them directly.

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
Participants hold **pessimistic locks** from Phase 1 until Phase 2.

### Trying it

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

### Trade-offs

| Pro | Con |
|-----|-----|
| True atomicity (ACID) | Coordinator is a single point of failure |
| Simple to reason about | Participants hold locks until Phase 2 |
| Widely supported (XA) | Blocking – poor latency under failure |

---

## 2. Saga Pattern (Orchestrator-based)  ·  ports 8091 / 8092 / 8093

### Three services

| Service | Port | Role |
|---------|------|------|
| `saga-order-service`     | 8091 | **Orchestrator** – drives the saga steps |
| `saga-inventory-service` | 8092 | Participant – stock reservation + compensation |
| `saga-payment-service`   | 8093 | Participant – payment charge + compensation |

### Concept

```
  Orchestrator (saga-order-service)
      │
      STEP 1 ──► saga-inventory-service: reserve stock
      │              ✔ success → local commit → proceed to step 2
      │              ✗ fail    → nothing committed → COMPENSATED (done)
      │
      STEP 2 ──► saga-payment-service: charge user
                     ✔ success → local commit → COMPLETED
                     ✗ fail    → COMPENSATE step 1:
                                   └──► saga-inventory-service: release reservation
                                 → COMPENSATED
```

Unlike 2PC, **each step commits locally and immediately** (no global lock).
If a later step fails, earlier steps are undone by **compensating transactions**
— dedicated API calls that reverse the effect.

### Trying it

Happy path – both steps succeed:
```bash
curl -s -X POST http://localhost:8091/saga/order \
     -H 'Content-Type: application/json' \
     -d '{
           "userId":"u1",
           "productId":"p42",
           "quantity":2,
           "amount":59.99,
           "failInventory":false,
           "failPayment":false
         }' | jq .
```

Inventory fails – step 1 fails, nothing to compensate:
```bash
curl -s -X POST http://localhost:8091/saga/order \
     -H 'Content-Type: application/json' \
     -d '{
           "userId":"u1",
           "productId":"p42",
           "quantity":2,
           "amount":59.99,
           "failInventory":true,
           "failPayment":false
         }' | jq .
```

Payment fails – step 2 fails, orchestrator compensates step 1:
```bash
curl -s -X POST http://localhost:8091/saga/order \
     -H 'Content-Type: application/json' \
     -d '{
           "userId":"u1",
           "productId":"p42",
           "quantity":2,
           "amount":59.99,
           "failInventory":false,
           "failPayment":true
         }' | jq .
```

### What to observe

The JSON response contains a `sagaLog` array. Read it top-to-bottom to follow:
- each forward step being executed (with local commits)
- the failure point
- compensation transactions executing in reverse order

### Trade-offs

| Pro | Con |
|-----|-----|
| No distributed locks | Only eventual consistency (briefly inconsistent) |
| Services stay autonomous | Must code a compensation for every forward step |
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

## H2 Console (for live inspection)

All demo services use an in-memory H2 database.
While a service is running, browse to its console:

| Service | URL | JDBC URL |
|---------|-----|----------|
| 2PC demo              | http://localhost:8090/h2-console | `jdbc:h2:mem:tpcdb`  |
| Saga orchestrator     | http://localhost:8091/h2-console | `jdbc:h2:mem:sagadb` |
| Saga inventory        | http://localhost:8092/h2-console | `jdbc:h2:mem:invdb`  |
| Saga payment          | http://localhost:8093/h2-console | `jdbc:h2:mem:paydb`  |

Tables to inspect:
- **2PC**: `TRANSACTION_LOG`, `PARTICIPANT_LOCK`
- **Saga orchestrator**: `SAGA_STATE`
- **Saga inventory**: `STOCK_RESERVATION`, `PRODUCT`
- **Saga payment**: `PAYMENT_TRANSACTION`, `ACCOUNT`

---

## Running with Docker Compose

```bash
# Start everything
docker compose up --build

# Tear down
docker compose down
```

## Running locally (each in its own terminal)

```bash
# Infrastructure
cd discovery-server && mvn spring-boot:run        # port 8761

# 2PC demo
cd inventory-service && mvn spring-boot:run       # port 8086
cd payment-service   && mvn spring-boot:run       # port 8084
cd two-phase-commit-demo && mvn spring-boot:run   # port 8090

# Saga demo
cd saga-inventory-service && mvn spring-boot:run  # port 8092
cd saga-payment-service   && mvn spring-boot:run  # port 8093
cd saga-order-service     && mvn spring-boot:run  # port 8091
```
