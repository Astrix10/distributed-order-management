package com.astrix.orderflow.inventory.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
/** Inbox deduplication marker committed with the inventory reservation. */
@Entity @Table(name="inbox_events") public class InboxEvent {
 @Id private UUID eventId;
 @Column(nullable=false,length=100) private String consumerName;
 @Column(nullable=false) private Instant processedAt=Instant.now();
 protected InboxEvent(){}
 public InboxEvent(UUID eventId,String consumerName){this.eventId=eventId;this.consumerName=consumerName;}
}