# Demo Evidence

## Repository

- Git repository: [https://github.com/boboghumah/microservices-project.git](https://github.com/boboghumah/microservices-project.git)

## Runtime Health

```bash
curl http://localhost:8888/actuator/health
curl http://localhost:8761/actuator/health
curl http://localhost:8082/actuator/health
curl http://localhost:8090/actuator/health
curl http://localhost:8091/actuator/health
```

All returned `{"status":"UP"}` during verification.

## Eureka Discovery

Observed services registered as `UP`:

- `API-GATEWAY`
- `CATALOG-SERVICE`
- `ORDER-SERVICE`

Verification command:

```bash
curl http://localhost:8761/eureka/apps
```

## Security

Unauthorized request result:

```bash
curl -i http://localhost:8091/api/customers
```

Observed status:

```text
401
```

Token issuance:

```bash
curl -X POST http://localhost:8091/auth/token \
  -H "Content-Type: application/json" \
  -d '{"username":"demo","password":"password123"}'
```

## Happy-Path Service Interaction

Create customer through gateway:

```json
{"id":2,"name":"Trace Capture","email":"trace-capture@example.com","totalOrders":0}
```

Create order through gateway:

```json
{"id":2,"orderDate":"2026-04-11","productId":1,"quantity":2,"unitPrice":999.99,"totalAmount":1999.98}
```

## Resilience Failure Demo

When `catalog-service` was stopped, repeated order requests returned:

```http
HTTP/1.1 503
```

```json
{
  "message": "Catalog service is unavailable. Order validation could not be completed."
}
```

Circuit breaker state after repeated failure:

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

## Observability

Zipkin reported these services:

```json
["api-gateway","catalog-service","order-service"]
```

Useful trace IDs:

- Successful customer creation trace: `69d98dd3a1220c3e133e6adb77f3221f`
- Successful order trace: `69d98dd42430f80fc593b48e71fc4cd1`
- Failure trace with circuit-breaker fallback: `69d98deab3cbd56243ae77b40939d471`

Interpretation of the successful order trace:

- gateway accepted authenticated request
- gateway forwarded to `order-service`
- `order-service` executed circuit-breaker protected call
- `catalog-service` handled `/internal/products/{productId}`
- response returned as `201 Created`
