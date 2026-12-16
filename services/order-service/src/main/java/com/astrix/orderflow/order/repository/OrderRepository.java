package com.astrix.orderflow.order.repository;
import com.astrix.orderflow.order.domain.CustomerOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface OrderRepository extends JpaRepository<CustomerOrder,UUID>{Optional<CustomerOrder> findByCustomerIdAndIdempotencyKey(UUID customerId,String key);}