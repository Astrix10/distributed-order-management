package com.astrix.orderflow.product.api;
import com.astrix.orderflow.product.domain.Product;
import com.astrix.orderflow.product.repository.ProductRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
/** Product catalog REST API. Administrative authorization is a planned security milestone. */
@RestController @RequestMapping("/api/v1/products")
public class ProductController {
 private final ProductRepository repository;
 public ProductController(ProductRepository repository){this.repository=repository;}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public ProductView create(@Valid @RequestBody CreateProduct request){if(repository.existsBySku(request.sku()))throw new ResponseStatusException(HttpStatus.CONFLICT,"SKU already exists");return ProductView.from(repository.save(new Product(request.sku(),request.name(),request.description(),request.price(),request.currency())));}
 @GetMapping public List<ProductView> list(){return repository.findAll().stream().filter(Product::isActive).map(ProductView::from).toList();}
 @GetMapping("/{id}") public ProductView get(@PathVariable UUID id){return repository.findById(id).filter(Product::isActive).map(ProductView::from).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Product not found"));}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deactivate(@PathVariable UUID id){Product p=repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));p.deactivate();repository.save(p);}
 public record CreateProduct(@NotBlank @Size(max=100) String sku,@NotBlank @Size(max=255) String name,@Size(max=2000) String description,@NotNull @DecimalMin("0.01") @Digits(integer=10,fraction=2) BigDecimal price,@NotBlank @Pattern(regexp="[A-Za-z]{3}") String currency){}
 public record ProductView(UUID id,String sku,String name,String description,BigDecimal price,String currency,boolean active){static ProductView from(Product p){return new ProductView(p.getId(),p.getSku(),p.getName(),p.getDescription(),p.getPrice(),p.getCurrency(),p.isActive());}}
}