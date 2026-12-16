package com.astrix.orderflow.payment.gateway;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * Deterministic local-only provider simulator.
 * Replace with a PCI-compliant provider adapter before processing real payments.
 */
@Component
@Profile("!production")
public class MockPaymentGateway implements PaymentGateway {
    @Override
    public GatewayResult authorize(BigDecimal amount, String currency) {
        if (amount == null || amount.signum() <= 0) {
            return new GatewayResult(false, "mock-" + UUID.randomUUID(), "Amount must be positive");
        }
        if (!"USD".equals(currency) && !"INR".equals(currency)) {
            return new GatewayResult(false, "mock-" + UUID.randomUUID(), "Unsupported currency");
        }
        return new GatewayResult(true, "mock-" + UUID.randomUUID(), null);
    }
}