package com.astrix.orderflow.order.repository;
import com.astrix.orderflow.order.domain.OrderLine;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface OrderLineRepository extends JpaRepository<OrderLine,UUID>{}