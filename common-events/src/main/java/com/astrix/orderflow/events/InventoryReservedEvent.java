package com.astrix.orderflow.events;
import java.time.Instant;
import java.util.UUID;
/** Inventory reservation succeeded for every order line. */
public record InventoryReservedEvent(UUID eventId, UUID orderId, Instant occurredAt) { }