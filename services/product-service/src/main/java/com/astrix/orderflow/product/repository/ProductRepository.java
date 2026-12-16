package com.astrix.orderflow.product.repository;
import com.astrix.orderflow.product.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface ProductRepository extends JpaRepository<Product,UUID> { boolean existsBySku(String sku); }