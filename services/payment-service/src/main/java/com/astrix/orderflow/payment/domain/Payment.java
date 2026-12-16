package com.astrix.orderflow.payment.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Payment aggregate; only token references and transaction metadata are persisted. */
@Entity
@Table(name = "payments", uniqueConstraints = {
        @UniqueConstraint(name = "uk_payment_idempotency", columnNames = "idempotency_key"),
        @UniqueConstraint(name = "uk_payment_order", columnNames = "order_id")
})
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(name = "order_id", nullable = false)
    private UUID orderId;
    @Column(name = "idempotency_key", nullable = false, length = 120)
    private String idempotencyKey;
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;
    @Column(nullable = false, length = 3)
    private String currency;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus status;
    @Column(name = "provider_reference", nullable = false, length = 80)
    private String providerReference;
    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected Payment() { }

    public Payment(UUID orderId, String key, BigDecimal amount, String currency,
                   PaymentStatus status, String providerReference) {
        this.orderId = orderId;
        this.idempotencyKey = key;
        this.amount = amount;
        this.currency = currency;
        this.status = status;
        this.providerReference = providerReference;
    }

    public UUID getId() { return id; }
    public UUID getOrderId() { return orderId; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public PaymentStatus getStatus() { return status; }
    public String getProviderReference() { return providerReference; }
    public Instant getCreatedAt() { return createdAt; }
}