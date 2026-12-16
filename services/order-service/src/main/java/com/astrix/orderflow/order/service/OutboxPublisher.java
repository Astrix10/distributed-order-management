package com.astrix.orderflow.order.service;

import com.astrix.orderflow.order.domain.OutboxEvent;
import com.astrix.orderflow.order.repository.OutboxRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.concurrent.TimeUnit;

/**
 * Publishes committed outbox rows. A crash after Kafka acknowledgement but
 * before the database status update can cause safe at-least-once redelivery.
 */
@Component
public class OutboxPublisher {
    private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);
    private final OutboxRepository repository;
    private final KafkaTemplate<String, String> kafka;

    public OutboxPublisher(OutboxRepository repository, KafkaTemplate<String, String> kafka) {
        this.repository = repository;
        this.kafka = kafka;
    }

    @Scheduled(fixedDelayString = "${OUTBOX_POLL_INTERVAL_MS:1000}")
    public void publish() {
        for (OutboxEvent event : repository.findTop50ByStatusOrderByCreatedAtAsc("PENDING")) {
            try {
                kafka.send("order.created", event.getAggregateId().toString(), event.getPayload())
                        .get(10, TimeUnit.SECONDS);
                event.markPublished();
                repository.save(event);
            } catch (Exception exception) {
                log.warn("Outbox publication failed for event {}; it will be retried", event.getAggregateId(), exception);
            }
        }
    }
}
