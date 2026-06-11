# E-commerce Monolith

This repository demonstrates a traditional monolithic architecture for an e-commerce platform.

## Architecture Characteristics
- **Single Project Structure**: All subdomains (Cart, Order, Payment, Catalog, Recommendation) reside in the same codebase.
- **Mixed Domains**: Code for different business functions is mixed within the same packages (`entity`, `service`, `controller`).
- **Shared Database**: All subdomains share the same H2 database and the same database entities (e.g., `Order` directly uses `Product`).
- **High Coupling**: Services call each other directly. For example, `OrderService` directly updates product stock and clears the cart.
- **No Bounded Contexts**: There are no clear boundaries between different parts of the system.

## Problems with this Architecture (from Slides)
1. **Hard to Scale**: You cannot scale the 'Recommendation' service independently if it consumes too many resources. You must scale the entire monolith.
2. **Slow Deployment**: Even a small change in the 'Payment' logic requires rebuilding and redeploying the entire application.
3. **High Risk**: A bug in the 'Recommendation' logic could potentially crash the entire system, including the checkout process.
4. **Maintenance Nightmare**: Changes in the `Product` entity might break multiple services (Cart, Order, Catalog) simultaneously due to high coupling.
5. **Team Friction**: Multiple teams working on the same codebase lead to merge conflicts and coordination overhead.

## How to Run
1. Ensure you have Java 17 and Maven installed.
2. Run the application:
   ```bash
   mvn spring-boot:run
   ```
3. The application will be available at `http://localhost:8080`.
4. H2 Console is available at `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:testdb`).

## API Endpoints
- **Catalog**: `GET /api/products`, `POST /api/products`
- **Cart**: `GET /api/cart/{userId}`, `POST /api/cart/{userId}/add/{productId}`
- **Order**: `POST /api/orders/checkout/{userId}`
- **Recommendation**: `GET /api/recommendations/{userId}`
