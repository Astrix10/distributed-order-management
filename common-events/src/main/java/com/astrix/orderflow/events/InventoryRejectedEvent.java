package com.astrix.orderflow.events;
import java.time.Instant;
import java.util.UUID;
/** Inventory could not satisfy the order reservation. */
public record InventoryRejectedEvent(UUID eventId, UUID orderId, String reason, Instant occurredAt) { }