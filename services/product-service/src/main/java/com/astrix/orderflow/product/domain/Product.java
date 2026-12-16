package com.astrix.orderflow.product.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
/** Product catalog aggregate. Historical order prices will be stored as order-line snapshots. */
@Entity @Table(name="products", uniqueConstraints=@UniqueConstraint(name="uk_product_sku", columnNames="sku"))
public class Product {
 @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
 @Column(nullable=false,length=100) private String sku;
 @Column(nullable=false,length=255) private String name;
 @Column(length=2000) private String description;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal price;
 @Column(nullable=false,length=3) private String currency;
 @Column(nullable=false) private boolean active=true;
 @Column(nullable=false) private Instant createdAt=Instant.now();
 protected Product() { }
 public Product(String sku,String name,String description,BigDecimal price,String currency) { this.sku=sku;this.name=name;this.description=description;this.price=price;this.currency=currency.toUpperCase(); }
 public UUID getId(){return id;} public String getSku(){return sku;} public String getName(){return name;} public String getDescription(){return description;} public BigDecimal getPrice(){return price;} public String getCurrency(){return currency;} public boolean isActive(){return active;} public void deactivate(){active=false;}
}