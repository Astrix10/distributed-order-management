package com.astrix.orderflow.payment.api;

import com.astrix.orderflow.payment.domain.Payment;
import com.astrix.orderflow.payment.service.PaymentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Payment authorization endpoint; card data is intentionally not accepted. */
@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {
    private final PaymentService service;

    public PaymentController(PaymentService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public PaymentView authorize(@RequestHeader("Idempotency-Key") @NotBlank @Size(max = 120) String key,
                                 @Valid @RequestBody AuthorizePayment request) {
        try {
            return PaymentView.from(service.authorize(request.orderId(), key, request.amount(), request.currency()));
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, exception.getMessage(), exception);
        }
    }

    public record AuthorizePayment(@NotNull UUID orderId,
                                   @NotNull @DecimalMin("0.01") @Digits(integer = 17, fraction = 2) BigDecimal amount,
                                   @NotBlank @Pattern(regexp = "(?i)USD|INR") String currency) { }

    public record PaymentView(UUID id, UUID orderId, BigDecimal amount, String currency,
                              String status, String providerReference, Instant createdAt) {
        static PaymentView from(Payment payment) {
            return new PaymentView(payment.getId(), payment.getOrderId(), payment.getAmount(),
                    payment.getCurrency(), payment.getStatus().name(),
                    payment.getProviderReference(), payment.getCreatedAt());
        }
    }
}