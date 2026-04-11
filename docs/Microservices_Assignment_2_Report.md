# Microservices Architecture Assignment 2026

**Student:** Oghumah Theopee Bob  
**Repository:** [https://github.com/boboghumah/microservices-project.git](https://github.com/boboghumah/microservices-project.git)

## 1. Introduction & System Context

The project addresses a distributed order-processing scenario in which client requests should not depend on fixed service locations or tightly coupled application configuration. A monolithic implementation would bundle product validation, order creation, authentication, routing, and resilience concerns into one deployable unit. In contrast, the submitted solution separates product ownership from order ownership and introduces cloud-native infrastructure so the system can discover services dynamically, centralize configuration, protect entry points, and handle runtime failure more gracefully.

The resulting system contains `order-service` as Service A and `catalog-service` as Service B, fronted by an API gateway and supported by a discovery server and configuration server. The design emphasizes runtime system behavior rather than isolated REST correctness: how services find each other, how requests are routed and authenticated, how failures are mitigated, and how end-to-end execution can be traced across service boundaries (Spring, 2025a; Spring, 2025b).

## 2. Architecture Overview

### 2.1 Service Responsibilities

- `order-service` owns customers and orders, persists them in its own database, and calls `catalog-service` before accepting an order.
- `catalog-service` owns product data including price and stock.
- `api-gateway` is the only client entry point and enforces JWT-based authentication for protected routes.
- `discovery-server` provides Eureka-based runtime registration and lookup.
- `config-server` externalizes environment configuration from service code.

### 2.2 High-Level Architecture

```mermaid
flowchart TD
    Client["REST Client / Postman"] --> Gateway["API Gateway\nJWT + Routing"]
    Gateway --> Order["order-service\nCustomers + Orders"]
    Order --> Catalog["catalog-service\nProducts + Stock + Price"]

    Gateway -. discovers .-> Eureka["discovery-server\nEureka"]
    Order -. discovers .-> Eureka
    Catalog -. discovers .-> Eureka

    Gateway -. config .-> Config["config-server"]
    Order -. config .-> Config
    Catalog -. config .-> Config
    Eureka -. config .-> Config
    Config -. reads .-> ConfigRepo["external config repo"]

    Gateway -. traces .-> Zipkin["Zipkin"]
    Order -. traces .-> Zipkin
    Catalog -. traces .-> Zipkin
```

### 2.3 Interaction Pattern

```mermaid
sequenceDiagram
    participant C as Client
    participant G as API Gateway
    participant O as order-service
    participant D as discovery-server
    participant P as catalog-service

    C->>G: POST /auth/token
    C->>G: POST /api/customers/{id}/orders
    G->>D: Resolve order-service
    G->>O: Forward authenticated request
    O->>D: Resolve catalog-service
    O->>P: GET /internal/products/{id}
    P-->>O: price + stock
    O-->>G: created order
    G-->>C: 201 Created
```

The architecture uses the gateway only for client-to-system traffic. Internal service-to-service communication occurs directly from `order-service` to `catalog-service` through discovery rather than by routing through the gateway. This avoids making the gateway an internal dependency hop and aligns with the assignment requirement for direct service interaction.

## 3. Service Discovery & Interaction

Both business services and the API gateway register dynamically with Eureka at startup. At runtime, Eureka reports `API-GATEWAY`, `CATALOG-SERVICE`, and `ORDER-SERVICE` as `UP`, which demonstrates that service locations are not hardcoded into client routing. The gateway routes using `lb://order-service` and `lb://catalog-service`, while `order-service` resolves `catalog-service` through a load-balanced `RestClient` instead of a fixed host and port (Spring, 2025b; Spring, 2025f).

The business interaction is meaningful rather than artificial. When a client submits an order request, `order-service` does not trust a client-supplied price. Instead, it calls `catalog-service` to retrieve the product, validate stock, and use the current price to compute `unitPrice` and `totalAmount`. This creates a genuine dependency between the services that can be observed and tested at runtime.

Verified happy-path output:

```json
{"id":2,"orderDate":"2026-04-11","productId":1,"quantity":2,"unitPrice":999.99,"totalAmount":1999.98}
```

## 4. Configuration Management

All services use Spring Cloud Config and load configuration from a central config server at startup. Service code contains only the application name and the `spring.config.import` instruction, while operational settings such as ports, Eureka URLs, JWT secrets, retry settings, tracing endpoints, and gateway routes are stored in the external repository at `/Users/boboghumah/IdeaProjects/microservices-config-repo` (Spring, 2025a).

This separation improves operational flexibility. For example, `order-service` and `api-gateway` were moved away from ports `8080` and `8081` without changing service code, and the same config repository also includes `docker` profile files for container-based execution. The external config commit history gives a clear audit trail of operational changes independent of application logic.

## 5. Resilience & Fault Handling

`order-service` protects its call to `catalog-service` with retries and a Resilience4j-backed circuit breaker. The implementation retries transient failures through `@Retryable` in `CatalogClient`, then wraps the supplier in a named circuit breaker inside `OrderService`. If the product service remains unavailable, the order request fails in a controlled way with a business-safe `503 Service Unavailable` response instead of an unhandled transport exception (Spring, 2025c).

The failure scenario was tested by stopping `catalog-service` and repeating the order request through the gateway. After repeated failures, the circuit breaker moved to `OPEN`, confirming that the system stopped making unnecessary downstream calls and instead returned the fallback response immediately.

Observed failure response:

```http
HTTP/1.1 503
```

```json
{
  "status": 503,
  "error": "Service Unavailable",
  "message": "Catalog service is unavailable. Order validation could not be completed."
}
```

Observed circuit breaker state:

```json
{
  "circuitBreakers": {
    "catalogService": {
      "bufferedCalls": 4,
      "failedCalls": 2,
      "notPermittedCalls": 1,
      "state": "OPEN"
    }
  }
}
```

This strategy is appropriate because the failure is external to `order-service`. Retrying a small number of times covers short interruptions, while the circuit breaker prevents repeated slow failures from degrading the whole request path.

## 6. Observability

Tracing is enabled across the gateway, `order-service`, and `catalog-service`, and the current Zipkin collector reports all three services:

```json
["api-gateway","catalog-service","order-service"]
```

The observability result is more useful than a screenshot alone because individual traces can be interpreted. A successful business trace with ID `69d98dd42430f80fc593b48e71fc4cd1` shows:

- a gateway server span for `POST /api/customers/**`
- a gateway client span calling `order-service`
- an `order-service` server span for `POST /api/customers/{customerId}/orders`
- a circuit-breaker supplier span
- a `catalog-service` server span for `GET /internal/products/{productId}`

This proves that one user request can be followed end-to-end across service boundaries. The failure trace `69d98deab3cbd56243ae77b40939d471` is equally valuable because it records the gateway request, the `order-service` server span, and a `circuit-breaker fallback` span, which shows exactly where the degraded behavior was triggered. In operational terms, this makes fault diagnosis much faster because the trace identifies whether latency or failure happened at the gateway, the order service, or the downstream product call (Spring, 2025d; Zipkin, 2025).

## 7. Security Considerations

Security is enforced centrally at the API gateway. Clients first request a JWT token from `/auth/token`, and protected endpoints such as `/api/customers/**` and `/api/products/**` require a valid bearer token. An unauthenticated call to `/api/customers` returns `401`, which confirms that direct unauthenticated access is rejected before traffic reaches business services (Spring, 2025e).

This creates a clear trust boundary. External clients authenticate at the gateway, while internal services are treated as trusted participants on the discovered service network. The approach is suitable for a local assignment environment because it keeps token parsing and access control in one place, although a production system would likely add stronger service-to-service identity and secret management.

## 8. Evaluation & Reflection

The strongest aspect of the system is that the main cloud-native behaviors are implemented and demonstrable as a running whole rather than as isolated features. Discovery is dynamic, configuration is externalized, the gateway enforces authentication, `order-service` depends on `catalog-service` for business logic, failures are mitigated with retries and a circuit breaker, and requests can be followed through Zipkin traces.

The main limitation is scaling of Service A. The validated local demonstration currently runs one active `order-service` instance in the main workflow, even though the architecture and discovery approach are designed for horizontal scale. The next production-oriented improvement would be to replace the in-memory order database with a shared external store such as PostgreSQL and then run multiple `order-service` instances behind the gateway with consistent shared state. A second improvement would be to automate the full local stack through container orchestration once Docker performance on the host is stable enough for repeatable builds.

## References

- Spring (2025a) *Spring Cloud Config Reference Documentation*. Available at: [https://docs.spring.io/spring-cloud-config/reference/server.html](https://docs.spring.io/spring-cloud-config/reference/server.html) (Accessed: 11 April 2026).
- Spring (2025b) *Spring Cloud Netflix Reference Documentation*. Available at: [https://docs.spring.io/spring-cloud-netflix/reference/](https://docs.spring.io/spring-cloud-netflix/reference/) (Accessed: 11 April 2026).
- Spring (2025c) *Spring Cloud CircuitBreaker Resilience4j Reference Documentation*. Available at: [https://docs.spring.io/spring-cloud-circuitbreaker/reference/spring-cloud-circuitbreaker-resilience4j.html](https://docs.spring.io/spring-cloud-circuitbreaker/reference/spring-cloud-circuitbreaker-resilience4j.html) (Accessed: 11 April 2026).
- Spring (2025d) *Spring Boot Observability and Tracing Reference Documentation*. Available at: [https://docs.spring.io/spring-boot/reference/actuator/tracing.html](https://docs.spring.io/spring-boot/reference/actuator/tracing.html) (Accessed: 11 April 2026).
- Spring (2025e) *Spring Security Resource Server JWT Reference Documentation*. Available at: [https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html) (Accessed: 11 April 2026).
- Spring (2025f) *Spring Cloud Gateway Reference Documentation*. Available at: [https://docs.spring.io/spring-cloud-gateway/reference/](https://docs.spring.io/spring-cloud-gateway/reference/) (Accessed: 11 April 2026).
- Zipkin (2025) *Zipkin Quickstart*. Available at: [https://zipkin.io/pages/quickstart](https://zipkin.io/pages/quickstart) (Accessed: 11 April 2026).
