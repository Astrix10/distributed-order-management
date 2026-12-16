# ADR-002: Transactional outbox and inbox

- Status: Accepted
- Decision: Order persists business state and an outbox record in one transaction. Inventory records consumed event IDs in its local inbox in the same transaction as stock reservation.
- Rationale: Avoid the database/Kafka dual-write gap and tolerate at-least-once delivery.
- Consequences: The publisher may resend after a crash between Kafka acknowledgement and marking the outbox row published. Consumers deduplicate by event ID. Multi-replica publisher leasing and stronger operational recovery remain hardening work.
