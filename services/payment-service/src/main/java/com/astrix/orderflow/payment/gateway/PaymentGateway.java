package com.astrix.orderflow.payment.gateway;

import java.math.BigDecimal;

/** Provider boundary; implementations must never receive raw card data. */
public interface PaymentGateway {
    GatewayResult authorize(BigDecimal amount, String currency);

    record GatewayResult(boolean approved, String providerReference, String reason) { }
}