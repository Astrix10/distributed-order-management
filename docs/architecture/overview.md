# OrderFlow Architecture

## Implemented vertical slice

```text
Client --REST--> Order Service --PostgreSQL (orders + outbox)
                         |
                  Outbox publisher
                         |
                  Kafka: order.created
                         |
                         v
                  Inventory Service -- PostgreSQL (stock, reservations, inbox)
                         |
             +-----------+-----------+
             v                       v
      inventory.reserved      inventory.rejected
             +-----------+-----------+
                         v
                   Order Service
```

Product Service independently owns the catalog. Order intake currently accepts product IDs and quantities; price validation and immutable price snapshots are a next milestone.

## Data ownership

Each service owns a separate PostgreSQL database. Cross-service references are UUIDs, not cross-database foreign keys.

## Consistency

Order creation and outbox insertion share one local transaction. Inventory stock updates, reservation ledger rows, and inbox deduplication share one local transaction. Kafka is treated as at-least-once delivery.

## Scope boundary

Payment, shipping, authentication, API gateway, frontend, distributed tracing, and production deployment are not implemented in this milestone.
