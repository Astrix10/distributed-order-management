package com.astrix.orderflow.order.messaging;
import com.astrix.orderflow.events.*;
import com.astrix.orderflow.order.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
/** Applies inventory outcomes to the local order lifecycle. */
@Component public class InventoryResultListener{
 private final ObjectMapper mapper;private final OrderService orders;
 public InventoryResultListener(ObjectMapper m,OrderService o){mapper=m;orders=o;}
 @KafkaListener(topics="inventory.reserved",groupId="order-service") public void reserved(String json)throws Exception{orders.inventoryReserved(mapper.readValue(json,InventoryReservedEvent.class).orderId());}
 @KafkaListener(topics="inventory.rejected",groupId="order-service") public void rejected(String json)throws Exception{orders.inventoryRejected(mapper.readValue(json,InventoryRejectedEvent.class).orderId());}
}