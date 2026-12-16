# ADR-001: Database per service

- Status: Accepted
- Decision: Product, Order, and Inventory services own separate PostgreSQL databases.
- Rationale: Independent schema evolution and clear service ownership; avoid cross-service joins and distributed database transactions.
- Consequences: Cross-service references are UUID identifiers. Data is exchanged through REST or Kafka events.
