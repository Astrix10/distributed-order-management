package com.astrix.orderflow.inventory.service;
import com.astrix.orderflow.events.OrderCreatedEvent;
import com.astrix.orderflow.inventory.domain.*;
import com.astrix.orderflow.inventory.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
/** Atomically reserves every order line; a shortage rolls back all stock changes. */
@Service public class InventoryReservationService {
 private final InventoryRepository inventory; private final ReservationRepository reservations; private final InboxEventRepository inbox;
 public InventoryReservationService(InventoryRepository i,ReservationRepository r,InboxEventRepository b){inventory=i;reservations=r;inbox=b;}
 @Transactional public void reserve(OrderCreatedEvent event){
  if(inbox.existsById(event.eventId()))return;
  for(var item:event.items()){
   if(item.quantity()<=0)throw new IllegalArgumentException("Quantity must be positive");
   if(inventory.reserve(item.productId(),item.quantity())!=1)throw new InsufficientInventoryException("Insufficient stock for product "+item.productId());
   reservations.save(new InventoryReservation(event.orderId(),item.productId(),item.quantity()));
  }
  inbox.save(new InboxEvent(event.eventId(),"inventory-order-created"));
 }
 public static class InsufficientInventoryException extends RuntimeException{public InsufficientInventoryException(String message){super(message);}}
}