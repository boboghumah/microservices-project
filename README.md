# Microservices Project

Cloud-native distributed application for the 2026 Microservices Architecture assignment.

Repository: [https://github.com/boboghumah/microservices-project.git](https://github.com/boboghumah/microservices-project.git)

## Services

- `api-gateway`: single client entry point, JWT authentication, route forwarding
- `order-service`: Service A, owns customers and orders, calls `catalog-service`
- `catalog-service`: Service B, owns products, prices, and stock
- `discovery-server`: Eureka registry for dynamic service discovery
- `config-server`: central externalized configuration service

## Local Runtime Ports

- `config-server`: `8888`
- `discovery-server`: `8761`
- `catalog-service`: `8082`
- `order-service`: `8090`
- `api-gateway`: `8091`
- `zipkin`: `9411`

## Start Order

1. Start `config-server`
2. Start `discovery-server`
3. Start `catalog-service`
4. Start `order-service`
5. Start `api-gateway`
6. Start `zipkin`

## Key Demo Checks

- Config server health: `curl http://localhost:8888/actuator/health`
- Eureka registrations: `curl http://localhost:8761/eureka/apps`
- Gateway token: `POST http://localhost:8091/auth/token`
- Unauthorized check: `curl -i http://localhost:8091/api/customers`
- Product list: `GET http://localhost:8091/api/products`
- Happy-path order creation: `POST http://localhost:8091/api/customers/{id}/orders`
- Circuit breaker state: `GET http://localhost:8090/actuator/circuitbreakers`
- Zipkin services: `GET http://localhost:9411/api/v2/services`

## Docs

- [Assignment report](/Users/boboghumah/IdeaProjects/microservices-assignment-2/docs/Microservices_Assignment_2_Report.md)
- [Screencast runbook](/Users/boboghumah/IdeaProjects/microservices-assignment-2/docs/Screencast_Runbook.md)
- [Demo evidence](/Users/boboghumah/IdeaProjects/microservices-assignment-2/docs/Demo_Evidence.md)
