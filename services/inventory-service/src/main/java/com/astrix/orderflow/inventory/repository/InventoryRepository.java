package com.astrix.orderflow.inventory.repository;
import com.astrix.orderflow.inventory.domain.Inventory;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.UUID;
public interface InventoryRepository extends JpaRepository<Inventory,UUID>{
 @Modifying @Query("update Inventory i set i.availableQuantity=i.availableQuantity-:quantity,i.reservedQuantity=i.reservedQuantity+:quantity,i.updatedAt=CURRENT_TIMESTAMP where i.productId=:productId and i.availableQuantity>=:quantity")
 int reserve(@Param("productId") UUID productId,@Param("quantity") int quantity);
}