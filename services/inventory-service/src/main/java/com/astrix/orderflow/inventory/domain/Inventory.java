package com.astrix.orderflow.inventory.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
/** Stock aggregate keyed by the product UUID owned by Product Service. */
@Entity @Table(name="inventory") public class Inventory {
 @Id private UUID productId;
 @Column(nullable=false) private int availableQuantity;
 @Column(nullable=false) private int reservedQuantity;
 @Version private long version;
 @Column(nullable=false) private Instant updatedAt=Instant.now();
 protected Inventory(){}
 public Inventory(UUID productId,int quantity){this.productId=productId;this.availableQuantity=quantity;}
 public UUID getProductId(){return productId;} public int getAvailableQuantity(){return availableQuantity;} public int getReservedQuantity(){return reservedQuantity;}
 public void addStock(int quantity){if(quantity<=0)throw new IllegalArgumentException("Quantity must be positive");availableQuantity+=quantity;updatedAt=Instant.now();}
}