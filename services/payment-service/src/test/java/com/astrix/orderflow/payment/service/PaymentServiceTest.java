package com.astrix.orderflow.payment.service;

import com.astrix.orderflow.payment.domain.Payment;
import com.astrix.orderflow.payment.domain.PaymentOutboxEvent;
import com.astrix.orderflow.payment.gateway.PaymentGateway;
import com.astrix.orderflow.payment.repository.PaymentOutboxRepository;
import com.astrix.orderflow.payment.repository.PaymentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Verifies payment idempotency and transactional event creation. */
class PaymentServiceTest {
    private PaymentRepository payments;
    private PaymentOutboxRepository outbox;
    private PaymentGateway gateway;
    private PaymentService service;

    @BeforeEach
    void setUp() {
        payments = mock(PaymentRepository.class);
        outbox = mock(PaymentOutboxRepository.class);
        gateway = mock(PaymentGateway.class);
        service = new PaymentService(payments, outbox, gateway, new ObjectMapper());
    }

    @Test
    void authorizesAndWritesOutboxEvent() {
        UUID orderId = UUID.randomUUID();
        when(payments.findByIdempotencyKey("payment-1")).thenReturn(Optional.empty());
        when(payments.findByOrderId(orderId)).thenReturn(Optional.empty());
        when(gateway.authorize(new BigDecimal("25.00"), "USD"))
                .thenReturn(new PaymentGateway.GatewayResult(true, "provider-123", null));
        when(payments.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Payment result = service.authorize(orderId, "payment-1", new BigDecimal("25.00"), "USD");

        assertEquals("AUTHORIZED", result.getStatus().name());
        verify(outbox).save(any(PaymentOutboxEvent.class));
    }

    @Test
    void duplicateRequestReturnsExistingPaymentWithoutChargingAgain() {
        UUID orderId = UUID.randomUUID();
        Payment existing = new Payment(orderId, "payment-1", new BigDecimal("25.00"),
                "USD", com.astrix.orderflow.payment.domain.PaymentStatus.AUTHORIZED, "provider-123");
        when(payments.findByIdempotencyKey("payment-1")).thenReturn(Optional.of(existing));

        Payment result = service.authorize(orderId, "payment-1", new BigDecimal("25.00"), "USD");

        assertSame(existing, result);
        verifyNoInteractions(gateway);
        verify(outbox, never()).save(any());
    }

    @Test
    void rejectsReusingKeyWithDifferentAmount() {
        UUID orderId = UUID.randomUUID();
        Payment existing = new Payment(orderId, "payment-1", new BigDecimal("25.00"),
                "USD", com.astrix.orderflow.payment.domain.PaymentStatus.AUTHORIZED, "provider-123");
        when(payments.findByIdempotencyKey("payment-1")).thenReturn(Optional.of(existing));

        assertThrows(IllegalArgumentException.class,
                () -> service.authorize(orderId, "payment-1", new BigDecimal("30.00"), "USD"));
    }
}