package com.astrix.orderflow.payment.repository;

import com.astrix.orderflow.payment.domain.PaymentOutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

/** Retrieves pending payment events in creation order. */
public interface PaymentOutboxRepository extends JpaRepository<PaymentOutboxEvent, UUID> {
    List<PaymentOutboxEvent> findTop50ByStatusOrderByCreatedAtAsc(String status);
}