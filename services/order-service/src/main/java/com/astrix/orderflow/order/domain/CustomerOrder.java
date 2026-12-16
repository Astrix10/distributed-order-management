package com.astrix.orderflow.order.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
/** Order aggregate root owned exclusively by Order Service. */
@Entity @Table(name="orders",uniqueConstraints=@UniqueConstraint(name="uk_order_customer_idempotency",columnNames={"customer_id","idempotency_key"}))
public class CustomerOrder{
 @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
 @Column(name="customer_id",nullable=false) private UUID customerId;
 @Column(name="idempotency_key",nullable=false,length=120) private String idempotencyKey;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=40) private OrderStatus status;
 @Column(nullable=false) private Instant createdAt=Instant.now(); @Version private long version;
 protected CustomerOrder(){}
 public CustomerOrder(UUID customerId,String key){this.customerId=customerId;this.idempotencyKey=key;this.status=OrderStatus.PENDING_INVENTORY;}
 public UUID getId(){return id;} public UUID getCustomerId(){return customerId;} public OrderStatus getStatus(){return status;} public Instant getCreatedAt(){return createdAt;} public void setStatus(OrderStatus s){status=s;}
}