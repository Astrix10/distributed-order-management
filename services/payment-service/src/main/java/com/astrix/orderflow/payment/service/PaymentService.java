package com.astrix.orderflow.payment.service;

import com.astrix.orderflow.events.PaymentAuthorizedEvent;
import com.astrix.orderflow.events.PaymentDeclinedEvent;
import com.astrix.orderflow.payment.domain.*;
import com.astrix.orderflow.payment.gateway.PaymentGateway;
import com.astrix.orderflow.payment.repository.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.UUID;

/** Coordinates idempotent payment authorization and atomically records its event. */
@Service
public class PaymentService {
    private final PaymentRepository payments;
    private final PaymentOutboxRepository outbox;
    private final PaymentGateway gateway;
    private final ObjectMapper mapper;

    public PaymentService(PaymentRepository payments, PaymentOutboxRepository outbox,
                          PaymentGateway gateway, ObjectMapper mapper) {
        this.payments = payments;
        this.outbox = outbox;
        this.gateway = gateway;
        this.mapper = mapper;
    }

    @Transactional
    public Payment authorize(UUID orderId, String key, BigDecimal amount, String currency) {
        if (orderId == null || key == null || key.isBlank() || key.length() > 120) {
            throw new IllegalArgumentException("Order ID and a valid idempotency key are required");
        }
        if (amount == null || amount.scale() > 2 || amount.signum() <= 0 || amount.precision() > 19) {
            throw new IllegalArgumentException("Amount must be positive with at most two decimal places");
        }
        String normalizedCurrency = currency == null ? "" : currency.toUpperCase();
        var existing = payments.findByIdempotencyKey(key);
        if (existing.isPresent()) {
            Payment payment = existing.get();
            if (!payment.getOrderId().equals(orderId) || payment.getAmount().compareTo(amount) != 0
                    || !payment.getCurrency().equals(normalizedCurrency)) {
                throw new IllegalArgumentException("Idempotency key was already used with different payment details");
            }
            return payment;
        }
        if (payments.findByOrderId(orderId).isPresent()) {
            throw new IllegalArgumentException("A payment already exists for this order");
        }

        PaymentGateway.GatewayResult result = gateway.authorize(amount, normalizedCurrency);
        PaymentStatus status = result.approved() ? PaymentStatus.AUTHORIZED : PaymentStatus.DECLINED;
        Payment payment = payments.save(new Payment(orderId, key, amount, normalizedCurrency,
                status, result.providerReference()));
        try {
            String topic;
            String payload;
            if (result.approved()) {
                topic = "payment.authorized";
                payload = mapper.writeValueAsString(new PaymentAuthorizedEvent(
                        UUID.randomUUID(), orderId, payment.getId(), amount, normalizedCurrency));
            } else {
                topic = "payment.declined";
                payload = mapper.writeValueAsString(new PaymentDeclinedEvent(
                        UUID.randomUUID(), orderId, payment.getId(), result.reason()));
            }
            outbox.save(new PaymentOutboxEvent(UUID.randomUUID(), topic, orderId, payload));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Unable to serialize payment result event", exception);
        }
        return payment;
    }
}