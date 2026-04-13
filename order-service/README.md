# order-service

Service A in the distributed microservices solution.

## Responsibility

`order-service` owns customers and orders. During order creation it calls `catalog-service` to retrieve product data, validate stock, and use the current product price.

## Key Endpoints

- `POST /api/customers`
- `GET /api/customers`
- `GET /api/customers/{id}`
- `POST /api/customers/{customerId}/orders`
- `GET /api/customers/{customerId}/orders`
- `GET /api/customers/{customerId}/orders/{orderId}`

## Runtime Notes

- service name: `order-service`
- config source: Spring Cloud Config via `config-server`
- discovery: Eureka
- resilience: retry and circuit breaker on `catalog-service` calls
- tracing: Zipkin

## Local Run

```bash
./mvnw clean test
./mvnw spring-boot:run
```

The effective runtime port is provided by externalized config and defaults to `8090`.

