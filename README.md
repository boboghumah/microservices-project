# Microservices Project

Cloud-native distributed system for the 2026 Microservices Architecture assignment.

Repository: [https://github.com/boboghumah/microservices-project.git](https://github.com/boboghumah/microservices-project.git)

## System Overview

The project contains five runtime components:

- `api-gateway`: the single client entry point, JWT authentication, and route forwarding
- `order-service`: Service A, owns customers and orders, and calls `catalog-service` during order creation
- `catalog-service`: Service B, owns products, stock, and pricing
- `discovery-server`: Eureka service registry
- `config-server`: Spring Cloud Config server for externalized configuration

Externalized configuration is stored inside this repository under `config-repo/`.

## Local Runtime Ports

- `config-server`: `8888`
- `discovery-server`: `8761`
- `catalog-service`: `8082`
- `order-service`: `8090`
- `api-gateway`: `8091`
- `zipkin`: `9411`

## Startup Order

1. Start `zipkin`
2. Start `config-server`
3. Start `discovery-server`
4. Start `catalog-service`
5. Start `order-service`
6. Start `api-gateway`

For the most repeatable local run, use:

```bash
docker compose up -d --build
```

## Key Verification Checks

- Config server health: `curl http://localhost:8888/actuator/health`
- Discovery server health: `curl http://localhost:8761/actuator/health`
- Eureka registrations: `curl http://localhost:8761/eureka/apps`
- Gateway token: `POST http://localhost:8091/auth/token`
- Unauthorized check: `curl -i http://localhost:8091/api/customers`
- Product list through gateway: `GET http://localhost:8091/api/products`
- Happy-path order creation: `POST http://localhost:8091/api/customers/{id}/orders`
- Circuit breaker state: `GET http://localhost:8090/actuator/circuitbreakers`
- Zipkin services: `GET http://localhost:9411/api/v2/services`
