package com.astrix.orderflow.events;

import java.util.UUID;

/** Published when the configured payment provider declines authorization. */
public record PaymentDeclinedEvent(UUID eventId, UUID orderId, UUID paymentId, String reason) { }