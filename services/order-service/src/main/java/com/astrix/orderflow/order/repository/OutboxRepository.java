package com.astrix.orderflow.order.repository;
import com.astrix.orderflow.order.domain.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface OutboxRepository extends JpaRepository<OutboxEvent,UUID>{List<OutboxEvent> findTop50ByStatusOrderByCreatedAtAsc(String status);}