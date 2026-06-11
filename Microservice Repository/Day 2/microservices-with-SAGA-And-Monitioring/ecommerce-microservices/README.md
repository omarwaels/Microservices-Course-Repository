# E-commerce Microservices

This project is a microservices-based e-commerce application built with Spring Boot and Spring Cloud.

## Services

1.  **Discovery Server**: Eureka server for service registration and discovery (Port: 8761).
2.  **API Gateway**: Central entry point for all requests (Port: 8080).
3.  **Catalog Service**: Manages product catalog (Port: 8081).
4.  **Cart Service**: Manages user shopping carts (Port: 8082).
5.  **Order Service**: Orchestrates the checkout process (Port: 8083).
    - Fetches cart items from Cart Service.
    - Processes payment via Payment Service.
    - Saves order and clears cart.
6.  **Payment Service**: Handles payment processing (Port: 8084).
7.  **Recommendation Service**: Suggests products to users (Port: 8085).
    - Fetches products from Catalog Service and returns a random subset.

## Technologies Used

- Spring Boot
- Spring Cloud Netflix Eureka
- Spring Cloud OpenFeign
- Spring Data JPA
- H2 Database
- Lombok

## How to Run

1.  Start the **Discovery Server**.
2.  Start the other services: **Catalog**, **Cart**, **Payment**, **Order**, **Recommendation**.
3.  Start the **API Gateway**.

## API Endpoints

- **Catalog**: `GET /api/catalog`
- **Cart**: `GET /api/cart/{userId}`, `POST /api/cart`, `DELETE /api/cart/{userId}`
- **Order**: `POST /api/orders/{userId}`
- **Payment**: `POST /api/payments/process`
- **Recommendation**: `GET /api/recommendations`
