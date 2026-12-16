package com.astrix.orderflow.events;

import java.math.BigDecimal;
import java.util.UUID;

/** Published after a payment authorization is committed. */
public record PaymentAuthorizedEvent(UUID eventId, UUID orderId, UUID paymentId,
                                     BigDecimal amount, String currency) { }