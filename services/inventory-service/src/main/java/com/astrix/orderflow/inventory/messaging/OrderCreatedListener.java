package com.astrix.orderflow.inventory.messaging;
import com.astrix.orderflow.events.*;
import com.astrix.orderflow.inventory.service.InventoryReservationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import java.time.Instant;
import java.util.UUID;
/** Processes order-created events and emits the inventory outcome. */
@Component public class OrderCreatedListener{
 private final ObjectMapper mapper; private final InventoryReservationService service; private final KafkaTemplate<String,String> kafka;
 public OrderCreatedListener(ObjectMapper m,InventoryReservationService s,KafkaTemplate<String,String> k){mapper=m;service=s;kafka=k;}
 @KafkaListener(topics="order.created",groupId="inventory-service") public void onOrderCreated(String payload)throws Exception{
  OrderCreatedEvent event=mapper.readValue(payload,OrderCreatedEvent.class);
  try{service.reserve(event);var result=new InventoryReservedEvent(UUID.randomUUID(),event.orderId(),Instant.now());kafka.send("inventory.reserved",event.orderId().toString(),mapper.writeValueAsString(result)).get();}
  catch(InventoryReservationService.InsufficientInventoryException|IllegalArgumentException ex){var result=new InventoryRejectedEvent(UUID.randomUUID(),event.orderId(),ex.getMessage(),Instant.now());kafka.send("inventory.rejected",event.orderId().toString(),mapper.writeValueAsString(result)).get();}
 }
}