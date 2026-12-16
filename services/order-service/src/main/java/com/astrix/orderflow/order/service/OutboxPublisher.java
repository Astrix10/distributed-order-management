package com.astrix.orderflow.order.service;
import com.astrix.orderflow.order.domain.OutboxEvent;
import com.astrix.orderflow.order.repository.OutboxRepository;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.concurrent.TimeUnit;
/** Publishes committed outbox rows; a crash after send can cause safe at-least-once redelivery. */
@Component public class OutboxPublisher{
 private final OutboxRepository repository;private final KafkaTemplate<String,String> kafka;
 public OutboxPublisher(OutboxRepository r,KafkaTemplate<String,String> k){repository=r;kafka=k;}
 @Scheduled(fixedDelayString="${OUTBOX_POLL_INTERVAL_MS:1000}") public void publish(){for(OutboxEvent e:repository.findTop50ByStatusOrderByCreatedAtAsc("PENDING")){
  try{kafka.send("order.created",e.getAggregateId().toString(),e.getPayload()).get(10,TimeUnit.SECONDS);e.markPublished();repository.save(e);}catch(Exception ignored){/* Leave pending; next poll retries. */}
 }}
}