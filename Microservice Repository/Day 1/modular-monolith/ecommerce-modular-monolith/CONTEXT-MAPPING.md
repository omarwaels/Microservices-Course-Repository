# Context Mapping — Ecommerce Modular Monolith

This document describes the **Bounded Contexts** and their **Context Mapping** relationships in this project, following Domain-Driven Design (DDD) patterns by Evans.

---

## Bounded Contexts

| Context | Package | Responsibility |
|---------|---------|----------------|
| **Catalog** | `com.ecommerce.catalog` | Product catalog management — creation, retrieval, stock |
| **Cart** | `com.ecommerce.cart` | User shopping cart — add items, view, clear |
| **Order** | `com.ecommerce.order` | Order lifecycle — creation from cart, status transitions |
| **Payment** | `com.ecommerce.payment` | Payment processing — record success/failure |
| **Recommendation** | `com.ecommerce.recommendation` | Product recommendations based on user interactions |

---

## Context Mapping Types

### 1. Shared Kernel — `Money`

```
┌──────────────┐
│  Shared Kernel │
│  Money (VO)    │
└──────┬───────┘
       │ used by
  ┌────┼────┬────┬──────────┐
  ▼    ▼    ▼    ▼          ▼
Catalog Cart Order Payment Recommendation
```

**Type:** `Shared Kernel`

**Description:** The `Money` value object (`com.ecommerce.shared.domain.Money`) is shared across all bounded contexts. It encapsulates amount + currency with invariants (non-null, currency consistency on arithmetic).

**Why Shared Kernel:** `Money` is a domain primitive used everywhere — product prices, order totals, payment amounts. Duplicating it per context would cause inconsistency; extracting it to a shared kernel avoids coupling any single context to another.

**Risk Mitigation:** The `Money` class is immutable, well-tested, and changes are rare. Any modification must be reviewed for impact on all consuming contexts.

---

### 2. Order → Cart

```
┌─────────┐     depends on      ┌─────────┐
│  Order   │ ──────────────────► │   Cart   │
│ (Customer)│  CartExternalAPI   │ (Supplier)│
└─────────┘                      └─────────┘
```

**Type:** `Customer-Supplier`

**Direction:** Order (downstream/customer) depends on Cart (upstream/supplier)

**Interface:** `CartExternalAPI`
- `getCartByUserId(userId)` — retrieves cart items for order creation
- `clearCart(userId)` — clears cart after successful order placement

**Evidence:** `OrderService.java:35` calls `cartExternalAPI.getCartByUserId()` and `cartExternalAPI.clearCart()`

**Protocol:** Order consumes Cart's public API. Cart has no knowledge of Order.

---

### 3. Order → Catalog

```
┌─────────┐     depends on      ┌─────────┐
│  Order   │ ──────────────────► │ Catalog  │
│ (Customer)│ CatalogExternalAPI │ (Supplier)│
└─────────┘                      └─────────┘
```

**Type:** `Customer-Supplier`

**Direction:** Order (downstream/customer) depends on Catalog (upstream/supplier)

**Interface:** `CatalogExternalAPI`
- `getProduct(productId)` — retrieves product price for order item snapshots
- `exists(productId)` — (available but not used by Order directly)

**Evidence:** `OrderService.java:44` calls `catalogExternalAPI.getProduct()` to get product price when building `OrderItem`

**Protocol:** Order reads product data from Catalog to create immutable order item snapshots. Catalog has no knowledge of Order.

---

### 4. Order → Payment

```
┌─────────┐     depends on      ┌─────────┐
│  Order   │ ──────────────────► │ Payment  │
│ (Customer)│ PaymentExternalAPI │ (Supplier)│
└─────────┘                      └─────────┘
```

**Type:** `Customer-Supplier`

**Direction:** Order (downstream/customer) depends on Payment (upstream/supplier)

**Interface:** `PaymentExternalAPI`
- `processPayment(userId, amount)` — processes payment for the order total

**Evidence:** `OrderService.java:53` calls `paymentExternalAPI.processPayment()` after creating the order

**Protocol:** Order delegates payment processing to Payment. Payment has no knowledge of Order.

---

### 5. Cart → Catalog

```
┌─────────┐     depends on      ┌─────────┐
│   Cart   │ ──────────────────► │ Catalog  │
│ (Customer)│ CatalogExternalAPI │ (Supplier)│
└─────────┘                      └─────────┘
```

**Type:** `Customer-Supplier`

**Direction:** Cart (downstream/customer) depends on Catalog (upstream/supplier)

**Interface:** `CatalogExternalAPI`
- `exists(productId)` — validates product exists before adding to cart

**Evidence:** `CartService.java:25` calls `catalogExternalAPI.exists()` before adding an item

**Protocol:** Cart validates against Catalog before mutating its own aggregate. Catalog has no knowledge of Cart.

---

### 6. Recommendation → Catalog

```
┌──────────────┐     depends on      ┌─────────┐
│ Recommendation│ ──────────────────► │ Catalog  │
│  (Customer)   │ CatalogExternalAPI │ (Supplier)│
└──────────────┘                      └─────────┘
```

**Type:** `Customer-Supplier` with `Anti-Corruption Layer`

**Direction:** Recommendation (downstream/customer) depends on Catalog (upstream/supplier)

**Interface:** `CatalogExternalAPI`
- `getProduct(productId)` — retrieves product data for recommendations

**Anti-Corruption Layer:** Recommendation does **not** leak Catalog's `ProductDTO` into its own public API. Instead, it translates `ProductDTO` → `RecommendedProductDTO` internally.

**Evidence:** `RecommendationService.java:26-30` maps `ProductDTO` fields into its own `RecommendedProductDTO`

**Protocol:** Recommendation consumes Catalog data but maintains its own model. Catalog has no knowledge of Recommendation.

---

## Dependency Graph

```
                    ┌─────────┐
                    │ Catalog  │
                    │ (no deps)│
                    └────┬────┘
                         │
            ┌────────────┼────────────┐
            ▼            ▼            ▼
      ┌──────────┐ ┌──────────┐ ┌──────────────┐
      │   Cart    │ │Recommend.│ │   Order      │
      │(→Catalog) │ │(→Catalog)│ │(→Catalog,    │
      └─────┬────┘ └──────────┘ │  Cart,       │
            │                   │  Payment)    │
            │                   └──────┬───────┘
            ▼                          ▼
      ┌──────────┐              ┌──────────┐
      │  Order   │              │ Payment  │
      └──────────┘              │(no deps) │
                                └──────────┘

              Shared Kernel: Money (used by all)
```

---

## Integration Patterns Summary

| Upstream | Downstream | Pattern | Mechanism |
|----------|-----------|---------|-----------|
| Catalog | Cart | Customer-Supplier | `CatalogExternalAPI` |
| Catalog | Order | Customer-Supplier | `CatalogExternalAPI` |
| Catalog | Recommendation | Customer-Supplier + ACL | `CatalogExternalAPI` + DTO translation |
| Cart | Order | Customer-Supplier | `CartExternalAPI` |
| Payment | Order | Customer-Supplier | `PaymentExternalAPI` |

---

## External API Interfaces

Each bounded context exposes its capabilities through a public interface in the `api` package. Other contexts **must** depend on these interfaces, not on internal service implementations.

| Context | Public API Interface | Package |
|---------|---------------------|---------|
| Catalog | `CatalogExternalAPI` | `com.ecommerce.catalog.api` |
| Cart | `CartExternalAPI` | `com.ecommerce.cart.api` |
| Order | `OrderExternalAPI` | `com.ecommerce.order.api` |
| Payment | `PaymentExternalAPI` | `com.ecommerce.payment.api` |
| Recommendation | `RecommendationExternalAPI` | `com.ecommerce.recommendation.api` |

---

## Architectural Rules

1. **Internal classes** (in `internal` package) are private to the module
2. **External API interfaces** (in `api` package) are the only cross-module dependencies allowed
3. **Domain entities** (in `domain` package) are never exposed directly — always mapped to DTOs
4. **Shared Kernel** (`com.ecommerce.shared.domain`) contains only stable, cross-cutting primitives like `Money`
