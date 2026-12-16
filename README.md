# OrderFlow — Distributed Order Management Platform

An event-driven order management platform built with Java, Spring Boot, PostgreSQL and Apache Kafka. The first implementation milestone delivers a runnable product catalog, order intake with a transactional outbox, and inventory reservation consumer. Payment, shipping, authentication, frontend, and production deployment integrations are planned milestones—not yet implemented.

## Architecture

- `product-service`: product catalog and pricing API.
- `order-service`: order intake, persistent order state, and transactional outbox publisher.
- `inventory-service`: stock management and idempotent Kafka-driven reservations.
- `common-events`: versioned event contracts shared by the initial services.
- PostgreSQL databases are isolated per service; Kafka transports business events.

## Requirements

- Java 21+
- Maven 3.9+
- Docker Compose v2

## Run infrastructure

```bash
docker compose up -d
```

## Build

```bash
mvn clean verify
```

## Run services

In separate terminals:

```bash
mvn -pl services/product-service spring-boot:run
mvn -pl services/inventory-service spring-boot:run
mvn -pl services/order-service spring-boot:run
```

Default local ports: product `8081`, inventory `8082`, order `8083`.

## Initial API examples

Create a product:

```bash
curl -X POST http://localhost:8081/api/v1/products -H 'Content-Type: application/json' -d '{"sku":"SKU-001","name":"Mechanical Keyboard","description":"Hot-swappable keyboard","price":89.99,"currency":"USD"}'
```

Add stock (use the returned product UUID):

```bash
curl -X PUT http://localhost:8082/api/v1/inventory/PRODUCT_UUID/stock -H 'Content-Type: application/json' -d '{"quantity":25}'
```

Place an order:

```bash
curl -X POST http://localhost:8083/api/v1/orders -H 'Content-Type: application/json' -H 'Idempotency-Key: demo-order-001' -d '{"customerId":"11111111-1111-1111-1111-111111111111","items":[{"productId":"PRODUCT_UUID","quantity":2}]}'
```

The order is accepted asynchronously. The order service publishes `order.created` through its outbox. Inventory consumes the event and emits `inventory.reserved` or `inventory.rejected`; order state is updated when the result arrives.

## Configuration

All services use environment variables with local defaults. See `.env.example`. Never commit real credentials or provider tokens.

## Engineering guarantees and current limits

- Order creation and its outbox event are written in one database transaction.
- Inventory reservations use a conditional atomic SQL update and an idempotency table.
- Consumers are designed for at-least-once delivery; duplicate event IDs are ignored.
- This is an evolving portfolio project. Authentication, payment-provider integration, shipment orchestration, distributed rate limiting, schema registry, production secrets, and comprehensive end-to-end tests remain future milestones.
