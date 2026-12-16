package com.astrix.orderflow.inventory.repository;

import com.astrix.orderflow.inventory.domain.Inventory;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.UUID;

/** Persistence operations for inventory stock. */
public interface InventoryRepository extends JpaRepository<Inventory, UUID> {
    /**
     * Atomically reserves stock only when sufficient quantity is available.
     *
     * @return one when the reservation succeeded, otherwise zero
     */
    @Modifying
    @Query("""
        update Inventory i
           set i.availableQuantity = i.availableQuantity - :quantity,
               i.reservedQuantity = i.reservedQuantity + :quantity,
               i.version = i.version + 1,
               i.updatedAt = CURRENT_TIMESTAMP
         where i.productId = :productId
           and i.availableQuantity >= :quantity
        """)
    int reserve(@Param("productId") UUID productId, @Param("quantity") int quantity);
}
