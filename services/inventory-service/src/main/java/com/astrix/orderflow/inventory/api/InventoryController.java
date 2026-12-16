package com.astrix.orderflow.inventory.api;
import com.astrix.orderflow.inventory.domain.Inventory;
import com.astrix.orderflow.inventory.repository.InventoryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.UUID;
/** Stock read and replenishment endpoints; authentication is a planned milestone. */
@RestController @RequestMapping("/api/v1/inventory") public class InventoryController{
 private final InventoryRepository repository; public InventoryController(InventoryRepository r){repository=r;}
 @PutMapping("/{productId}/stock") public StockView add(@PathVariable UUID productId,@RequestBody StockRequest request){if(request.quantity()<=0)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Quantity must be positive");Inventory i=repository.findById(productId).orElseGet(()->new Inventory(productId,0));i.addStock(request.quantity());return StockView.from(repository.save(i));}
 @GetMapping("/{productId}") public StockView get(@PathVariable UUID productId){return repository.findById(productId).map(StockView::from).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Inventory not found"));}
 public record StockRequest(int quantity){}
 public record StockView(UUID productId,int availableQuantity,int reservedQuantity){static StockView from(Inventory i){return new StockView(i.getProductId(),i.getAvailableQuantity(),i.getReservedQuantity());}}
}