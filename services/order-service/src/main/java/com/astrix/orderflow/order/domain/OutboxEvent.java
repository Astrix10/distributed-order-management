package com.astrix.orderflow.order.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
/** Outbox event persisted in the same transaction as the order. */
@Entity @Table(name="outbox_events",indexes=@Index(name="idx_outbox_status_created",columnList="status,created_at")) public class OutboxEvent{
 @Id private UUID id; @Column(name="aggregate_id",nullable=false) private UUID aggregateId;
 @Column(name="event_type",nullable=false,length=100) private String eventType;
 @Column(nullable=false,columnDefinition="text") private String payload;
 @Column(nullable=false,length=20) private String status="PENDING";
 @Column(name="created_at",nullable=false) private Instant createdAt=Instant.now(); @Column(name="published_at") private Instant publishedAt;
 protected OutboxEvent(){} public OutboxEvent(UUID id,UUID aggregateId,String type,String payload){this.id=id;this.aggregateId=aggregateId;this.eventType=type;this.payload=payload;}
 public UUID getAggregateId(){return aggregateId;} public String getEventType(){return eventType;} public String getPayload(){return payload;} public void markPublished(){status="PUBLISHED";publishedAt=Instant.now();}
}