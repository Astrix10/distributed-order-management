package com.astrix.orderflow.order.api;
import com.astrix.orderflow.order.domain.CustomerOrder;
import com.astrix.orderflow.order.service.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.*;
@RestController @RequestMapping("/api/v1/orders") public class OrderController{
 private final OrderService service;public OrderController(OrderService s){service=s;}
 @PostMapping @ResponseStatus(HttpStatus.ACCEPTED) public OrderView create(@RequestHeader("Idempotency-Key") @NotBlank @Size(max=120) String key,@Valid @RequestBody CreateOrder request){try{return OrderView.from(service.create(request.customerId(),key,request.items().stream().map(i->new OrderService.Item(i.productId(),i.quantity())).toList()));}catch(IllegalArgumentException ex){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,ex.getMessage(),ex);}}
 @GetMapping("/{id}") public OrderView get(@PathVariable UUID id){try{return OrderView.from(service.get(id));}catch(NoSuchElementException ex){throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Order not found");}}
 public record CreateOrder(@NotNull UUID customerId,@NotEmpty List<@Valid ItemRequest> items){}
 public record ItemRequest(@NotNull UUID productId,@Min(1) int quantity){}
 public record OrderView(UUID id,UUID customerId,String status,Instant createdAt){static OrderView from(CustomerOrder o){return new OrderView(o.getId(),o.getCustomerId(),o.getStatus().name(),o.getCreatedAt());}}
}