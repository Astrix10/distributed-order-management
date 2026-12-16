package com.astrix.orderflow.inventory.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
/** Reservation ledger row; one reservation per order/product pair. */
@Entity @Table(name="inventory_reservations",uniqueConstraints=@UniqueConstraint(name="uk_reservation_order_product",columnNames={"order_id","product_id"}))
public class InventoryReservation {
 @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
 @Column(name="order_id",nullable=false) private UUID orderId;
 @Column(name="product_id",nullable=false) private UUID productId;
 @Column(nullable=false) private int quantity;
 @Column(nullable=false,length=20) private String status="RESERVED";
 @Column(nullable=false) private Instant createdAt=Instant.now();
 protected InventoryReservation(){}
 public InventoryReservation(UUID orderId,UUID productId,int quantity){this.orderId=orderId;this.productId=productId;this.quantity=quantity;}
}