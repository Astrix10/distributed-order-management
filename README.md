# OrderFlow — Distributed Order Management Platform

An event-driven distributed order management platform built with Java 21, Spring Boot, PostgreSQL and Apache Kafka.

## Implemented services

- **Product Service** — product catalog API.
- **Order Service** — order intake, idempotency, lifecycle and transactional outbox.
- **Inventory Service** — atomic stock reservation, reservation ledger and inbox deduplication.
- **Payment Service** — idempotent payment authorization, provider adapter boundary and transactional outbox.
- **Common Events** — versionable cross-service event contracts.

Each service owns a separate PostgreSQL database. Kafka coordinates asynchronous service communication.

## Business flow

1. Client submits an order; Order Service commits the order and outbox event atomically.
2. Order Service publishes `order.created`.
3. Inventory Service reserves all order lines in one local transaction and publishes `inventory.reserved` or `inventory.rejected`.
4. Once inventory is reserved, the client submits a payment authorization request to Payment Service.
5. Payment Service authorizes through its configured provider adapter and commits the payment plus an outbox event.
6. Order Service consumes `payment.authorized` or `payment.declined` and moves the order to `PAID` or `PAYMENT_FAILED`.

This milestone deliberately keeps payment initiation explicit: product price snapshots and trusted server-side order totals are a separate next step. The payment API amount must not be treated as a trusted production checkout amount.

## Requirements

- Java 21+
- Maven 3.9+
- Docker Compose v2

## Start infrastructure

~~~bash
docker compose up -d
~~~

The Compose stack starts PostgreSQL, Kafka in single-node KRaft mode and Redis. PostgreSQL initialization creates separate product, inventory, order and payment databases.

## Build all modules

~~~bash
mvn --batch-mode clean install
~~~

## Run services

After the root build succeeds, start each service in a separate terminal:

~~~bash
mvn -pl services/product-service spring-boot:run
mvn -pl services/inventory-service spring-boot:run
mvn -pl services/order-service spring-boot:run
mvn -pl services/payment-service spring-boot:run
~~~

Default ports: Product 8081, Inventory 8082, Order 8083, Payment 8084.

## Authorize a payment

After the order reaches `INVENTORY_RESERVED`, submit:

~~~bash
curl -X POST http://localhost:8084/api/v1/payments \
  -H 'Content-Type: application/json' \
  -H 'Idempotency-Key: demo-payment-001' \
  -d '{"orderId":"ORDER_UUID","amount":179.98,"currency":"USD"}'
~~~

The local mock provider approves positive USD/INR amounts and emits `payment.authorized`. Unsupported currencies are declined. The event is published from the payment outbox and consumed by Order Service.

## Reliability and security boundaries

- Order and Payment each persist their outgoing event in the same database transaction as their aggregate update.
- Inventory uses a conditional atomic stock update and records consumed event IDs.
- Outbox publishers provide at-least-once delivery; consumers must remain idempotent.
- The included payment gateway is a deterministic local simulator, not a real payment integration.
- No card number, CVV or raw payment credentials are accepted or stored.
- The payment endpoint currently accepts an amount from its caller. Production checkout must derive price and currency from trusted product/order snapshots on the server.
- Payment initiation is explicit rather than an automated Saga step; compensation/refund and inventory release on payment decline are not implemented yet.
- Multi-replica outbox leasing, retry backoff, DLQ handling, Flyway migrations, authentication, API gateway, distributed tracing, deployment hardening and full end-to-end tests remain future work.
