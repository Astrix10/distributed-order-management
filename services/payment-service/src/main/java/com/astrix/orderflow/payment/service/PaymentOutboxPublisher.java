package com.astrix.orderflow.payment.service;

import com.astrix.orderflow.payment.domain.PaymentOutboxEvent;
import com.astrix.orderflow.payment.repository.PaymentOutboxRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.concurrent.TimeUnit;

/** Publishes payment outcomes from the local transactional outbox. */
@Component
public class PaymentOutboxPublisher {
    private static final Logger log = LoggerFactory.getLogger(PaymentOutboxPublisher.class);
    private final PaymentOutboxRepository repository;
    private final KafkaTemplate<String, String> kafka;

    public PaymentOutboxPublisher(PaymentOutboxRepository repository, KafkaTemplate<String, String> kafka) {
        this.repository = repository;
        this.kafka = kafka;
    }

    @Scheduled(fixedDelayString = "${OUTBOX_POLL_INTERVAL_MS:1000}")
    public void publish() {
        for (PaymentOutboxEvent event : repository.findTop50ByStatusOrderByCreatedAtAsc("PENDING")) {
            try {
                kafka.send(event.getTopic(), event.getAggregateId().toString(), event.getPayload())
                        .get(10, TimeUnit.SECONDS);
                event.markPublished();
                repository.save(event);
            } catch (Exception exception) {
                log.warn("Payment outbox publication failed for event {}; it will be retried",
                        event.getId(), exception);
            }
        }
    }
}