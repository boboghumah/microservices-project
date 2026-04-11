# Screencast Runbook

Target length: `9 to 9.5 minutes`  
Camera: `on`

## Pre-Recording Setup

Open these windows before recording:

1. `api-gateway` terminal
2. `order-service` terminal
3. `catalog-service` terminal
4. browser tab for Eureka: `http://localhost:8761`
5. browser tab for Zipkin: `http://localhost:9411`
6. browser tab or terminal ready for:
   - `http://localhost:8888/order-service/default`
   - `http://localhost:8090/actuator/circuitbreakers`
7. Postman or terminal prepared for token, customer, and order requests

Keep this demo commit-free. The assignment brief asks for runtime cloud-native behaviour, not a code-change trigger.

## 0:00 - 0:45 System Context & Intent

### Say

“Hello, my name is Oghumah Theopee Bob. This demonstration shows a cloud-native distributed microservices system for order processing. The purpose of splitting the system is to separate order ownership from product ownership, and then show how service discovery, external configuration, resilience, tracing, and gateway-based security work together at runtime.”

### Show

- camera on
- the repository root or the architecture section of the report

## 0:45 - 1:45 Architecture Overview

### Say

“The system contains five main runtime parts. The API gateway is the single client entry point. The order service is Service A and owns customers and orders. The catalog service is Service B and owns products, prices, and stock. The discovery server allows services to register and find each other dynamically, and the config server externalizes configuration outside service code.”

### Show

- architecture diagram in [Microservices_Assignment_2_Report.md](/Users/boboghumah/IdeaProjects/microservices-assignment-2/docs/Microservices_Assignment_2_Report.md)

## 1:45 - 2:45 Gateway & Service Discovery

### Say

“Client traffic goes through the gateway only. The client does not call individual services directly, and the gateway routes by service ID rather than hardcoded hostnames. In Eureka, the gateway, catalog service, and order service are all registered dynamically at startup.”

### Show

- Eureka UI
- point to `API-GATEWAY`, `CATALOG-SERVICE`, and `ORDER-SERVICE`

## 2:45 - 3:45 Configuration Management

### Say

“Each service pulls its configuration from the central config server at startup. This keeps ports, Eureka URLs, retry settings, tracing endpoints, and security settings out of the application code. It also means environment-specific changes can be made in the external configuration repository without editing business logic.”

### Show

- `http://localhost:8888/order-service/default`
- briefly point to external config repo path

## 3:45 - 5:15 Service-to-Service Interaction

### Say

“Now I’ll show the happy path. First I request a JWT token from the gateway. Then I create a customer through the gateway, and finally I create an order. The important point is that order creation is not self-contained inside Service A. The order service must call the catalog service to validate the product, check stock, and use the current product price before it can save the order.”

### Show

1. `POST /auth/token`
2. `POST /api/customers`
3. `POST /api/customers/{id}/orders`
4. returned order response with `productId`, `quantity`, `unitPrice`, `totalAmount`

### Optional line while waiting

“Because discovery is already in place, the order service resolves the catalog service by name rather than a fixed URL.”

## 5:15 - 6:45 Resilience & Failure Handling

### Say

“Next I’ll show a controlled failure scenario. I stop the catalog service, which means the order service can no longer validate products. The order service first retries the dependency call, and then the circuit breaker opens and the system returns a controlled `503 Service Unavailable` response instead of failing unpredictably.”

### Show

1. stop `catalog-service`
2. repeat `POST /api/customers/{id}/orders`
3. show `503` response
4. open `http://localhost:8090/actuator/circuitbreakers`
5. point to `catalogService` in `OPEN` state

### Explain

“This reduces user impact because the system fails fast and clearly once the dependency is unavailable, instead of continuing to make expensive downstream calls.”

## 6:45 - 8:00 Observability & Tracing

### Say

“Zipkin shows that a single request can be followed across service boundaries. For the successful order path, the trace shows the gateway receiving the request, forwarding it to the order service, and the order service then calling the catalog service. For the failure path, the trace also shows the circuit-breaker fallback span, which helps explain exactly where degraded behaviour started.”

### Show

1. Zipkin services list
2. one successful trace
3. one failure trace
4. briefly point to the trace IDs recorded in [Demo_Evidence.md](/Users/boboghumah/IdeaProjects/microservices-assignment-2/docs/Demo_Evidence.md)

## 8:00 - 9:00 Security & Trust Boundaries

### Say

“Security is enforced at the gateway. Without a token, protected endpoints are rejected with `401 Unauthorized`. With a valid JWT, the request is allowed through to the backend services. This creates a clear trust boundary: external clients authenticate once at the gateway, while internal service-to-service traffic stays inside the discovered service network.”

### Show

1. unauthenticated call to `/api/customers`
2. `401` response
3. token request
4. authenticated request succeeding

## 9:00 - 10:00 Evaluation & Reflection

### Say

“One limitation of the current local implementation is scaling Service A with a shared persistent store. The validated runtime flow currently focuses on one active order-service instance, and a production-ready version would replace the in-memory store with a shared database such as PostgreSQL before scaling out horizontally. One improvement I would make next is to containerize and orchestrate the whole stack more consistently so multi-instance deployment and operational tracing are easier to reproduce. The main lesson learned is that cloud-native behavior is not about individual frameworks in isolation, but about how discovery, config, resilience, observability, and security work together as one system.”

## Do Not Forget To Say

- `service discovery`
- `externalized configuration`
- `Service A calls Service B as part of business logic`
- `retry`
- `circuit breaker`
- `fallback`
- `trace`
- `JWT`
- `trust boundary`
- `limitation`
- `improvement`
