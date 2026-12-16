package com.astrix.orderflow.inventory.repository;
import com.astrix.orderflow.inventory.domain.InventoryReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface ReservationRepository extends JpaRepository<InventoryReservation,UUID>{}