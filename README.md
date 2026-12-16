# OrderFlow — Distributed Order Management Platform

An event-driven order management platform built with Java 21, Spring Boot, PostgreSQL and Apache Kafka.

The first implementation milestone delivers:
- Product catalog REST API.
- Order intake with customer-scoped idempotency.
- Transactional outbox for order-created events.
- Kafka-driven inventory reservation.
- Atomic stock reservation, reservation ledger and consumer inbox deduplication.
- Order status updates from inventory outcomes.

Payment, shipping, authentication, API gateway, frontend and production deployment integrations are future milestones—not yet implemented.

## Architecture

- product-service: product catalog and pricing.
- order-service: order intake, lifecycle state and outbox publisher.
- inventory-service: stock management and Kafka-driven reservations.
- common-events: shared event contracts.
- Each service owns a separate PostgreSQL database.

## Requirements

- Java 21+
- Maven 3.9+
- Docker Compose v2

## Start infrastructure

~~~bash
docker compose up -d
~~~

The Compose stack starts PostgreSQL (three service databases), Kafka in single-node KRaft mode and Redis. Redis is reserved for a later cart/cache milestone.

## Build all modules

~~~bash
mvn --batch-mode clean install
~~~

## Run services

After the root install succeeds, start each service in a separate terminal:

~~~bash
mvn -pl services/product-service spring-boot:run
mvn -pl services/inventory-service spring-boot:run
mvn -pl services/order-service spring-boot:run
~~~

Default ports: Product 8081, Inventory 8082, Order 8083.

## Try the order flow

1. Create a product:

~~~bash
curl -X POST http://localhost:8081/api/v1/products \
  -H 'Content-Type: application/json' \
  -d '{"sku":"SKU-001","name":"Mechanical Keyboard","description":"Hot-swappable keyboard","price":89.99,"currency":"USD"}'
~~~

2. Use the returned product UUID to add stock:

~~~bash
curl -X PUT http://localhost:8082/api/v1/inventory/PRODUCT_UUID/stock \
  -H 'Content-Type: application/json' \
  -d '{"quantity":25}'
~~~

3. Place an order:

~~~bash
curl -X POST http://localhost:8083/api/v1/orders \
  -H 'Content-Type: application/json' \
  -H 'Idempotency-Key: demo-order-001' \
  -d '{"customerId":"11111111-1111-1111-1111-111111111111","items":[{"productId":"PRODUCT_UUID","quantity":2}]}'
~~~

The API returns 202 Accepted. The outbox publisher emits order.created; Inventory consumes it and publishes inventory.reserved or inventory.rejected; Order updates its local status. Query GET /api/v1/orders/{orderId} to observe the outcome.

## Configuration

Local defaults are defined in each service's application.yml. See .env.example. Never commit real credentials or provider tokens.

## Reliability notes and current limitations

- Order state and its outbox record are committed in one local transaction.
- Inventory updates use a conditional atomic SQL update; all lines are handled in one local transaction.
- Inventory records event IDs in an inbox to handle duplicate delivery.
- The outbox publisher is a simple polling implementation. Multi-replica leasing, retry backoff, DLQ handling and operational alerting are future hardening tasks.
- Database schema is currently created/updated by Hibernate for local development; versioned Flyway migrations are a next milestone.
- Authentication, payment-provider integration, shipping, API gateway, distributed tracing, security hardening and end-to-end tests remain future milestones.
