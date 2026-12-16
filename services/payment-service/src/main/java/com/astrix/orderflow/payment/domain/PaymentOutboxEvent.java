package com.astrix.orderflow.payment.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/** Durable message waiting to be published to Kafka. */
@Entity
@Table(name = "payment_outbox")
public class PaymentOutboxEvent {
    @Id
    private UUID id;
    @Column(nullable = false, length = 80)
    private String topic;
    @Column(name = "aggregate_id", nullable = false)
    private UUID aggregateId;
    @Column(nullable = false, columnDefinition = "text")
    private String payload;
    @Column(nullable = false, length = 20)
    private String status = "PENDING";
    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected PaymentOutboxEvent() { }

    public PaymentOutboxEvent(UUID id, String topic, UUID aggregateId, String payload) {
        this.id = id;
        this.topic = topic;
        this.aggregateId = aggregateId;
        this.payload = payload;
    }

    public UUID getId() { return id; }
    public String getTopic() { return topic; }
    public UUID getAggregateId() { return aggregateId; }
    public String getPayload() { return payload; }
    public void markPublished() { this.status = "PUBLISHED"; }
}