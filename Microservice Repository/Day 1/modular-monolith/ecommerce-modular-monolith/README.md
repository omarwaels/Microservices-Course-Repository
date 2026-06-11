# Ecommerce Modular Monolith

This repository demonstrates a **Modular Monolith** architecture for an e-commerce platform. It serves as a transitional step between a traditional Monolith and a Microservices architecture.

## Architecture Overview

In this architecture, the application is still a single deployment unit (one JAR file), but the code is strictly organized into **Bounded Contexts** (Modules) following Domain-Driven Design (DDD) principles.

### Key Characteristics:
- **Strict Boundaries:** Each module (`catalog`, `cart`, `order`, `payment`, `recommendation`) has its own package and internal logic.
- **Information Hiding:** Modules expose only what is necessary through a dedicated `api` package (interfaces). Internal entities and repositories are hidden from other modules.
- **Low Coupling:** Modules communicate via interfaces or events, not by directly accessing each other's data or internal state.
- **Single Database:** While sharing a single H2 database, tables are logically separated by domain prefix.

### Modules:
- **Catalog:** Manages products and inventory.
- **Cart:** Handles user shopping carts.
- **Order:** Manages the checkout process, interacting with Cart, Catalog, and Payment.
- **Payment:** Mock payment processing module.
- **AI Recommendation:** Provides product suggestions based on catalog data.

## Why Modular Monolith?

- **Improved Development Time:** Teams can work on different modules with minimal interference.
- **Comprehensibility:** Each module can be understood in isolation.
- **Flexibility:** Easier to refactor or even extract a module into a separate microservice later.
- **Reduced Risk:** Avoids the complexity of distributed systems (network latency, partial failures) while gaining modularity benefits.

## How to Run

1. Ensure you have Java 17+ installed.
2. Run the application using Maven:
   ```bash
   mvn spring-boot:run
   ```
3. Access the H2 console at `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:testdb`).

## API Endpoints

- `GET /api/products`: List all products.
- `POST /api/cart/{userId}/items`: Add item to cart.
- `POST /api/orders/{userId}`: Place an order.
- `GET /api/recommendations`: Get product recommendations.

---
*Part of the Microservices Course by Abdelrahman Hamed*
