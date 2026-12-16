package com.astrix.orderflow.events;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
/** Published after the order and its outbox record commit. */
public record OrderCreatedEvent(UUID eventId, UUID orderId, List<Item> items, Instant occurredAt) {
    public record Item(UUID productId, int quantity) { }
}