package com.astrix.orderflow.order.domain;
import jakarta.persistence.*;
import java.util.UUID;
/** Product UUID and quantity snapshot; product is an external service-owned identifier. */
@Entity @Table(name="order_items") public class OrderLine{
 @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
 @Column(name="order_id",nullable=false) private UUID orderId;
 @Column(name="product_id",nullable=false) private UUID productId;
 @Column(nullable=false) private int quantity;
 protected OrderLine(){} public OrderLine(UUID orderId,UUID productId,int quantity){this.orderId=orderId;this.productId=productId;this.quantity=quantity;}
}