package com.astrix.orderflow.inventory.repository;
import com.astrix.orderflow.inventory.domain.InboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface InboxEventRepository extends JpaRepository<InboxEvent,UUID>{}