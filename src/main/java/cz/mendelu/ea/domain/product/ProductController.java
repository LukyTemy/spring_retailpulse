package cz.mendelu.ea.domain.product;

import cz.mendelu.ea.utils.exceptions.NotFoundException;
import cz.mendelu.ea.utils.response.ArrayResponse;
import cz.mendelu.ea.utils.response.ObjectResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("products")
@Validated
public class ProductController {

  private final ProductService productService;
  private final ProductMapper productMapper;

  public ProductController(ProductService productService, ProductMapper productMapper) {
    this.productService = productService;
    this.productMapper = productMapper;
  }

  @GetMapping(value = "", produces = "application/json")
  public ArrayResponse<ProductResponse> getProducts() {
    return ArrayResponse.of(productService.getAllProducts(), productMapper::toResponse);
  }

  @GetMapping(value = "/{id}", produces = "application/json")
  public ObjectResponse<ProductResponse> getProduct(@PathVariable String id) {
    Product product = productService.getProduct(id).orElseThrow(NotFoundException::new);
    return ObjectResponse.of(product, productMapper::toResponse);
  }

  @PostMapping(value = "/{id}", produces = "application/json")
  @ResponseStatus(HttpStatus.CREATED)
  public ObjectResponse<ProductResponse> createProduct(
      @PathVariable String id, @RequestBody @Valid ProductRequest request) {
    Product product = productMapper.toEntity(request);
    product.setProductId(id);
    productService.createProduct(product);
    return ObjectResponse.of(product, productMapper::toResponse);
  }

  @PutMapping(value = "/{id}", produces = "application/json")
  @ResponseStatus(HttpStatus.ACCEPTED)
  public ObjectResponse<ProductResponse> updateProduct(
      @PathVariable String id, @RequestBody @Valid ProductRequest request) {
    Product product = productService.getProduct(id).orElseThrow(NotFoundException::new);
    productMapper.updateEntityFromRequest(request, product);
    productService.updateProduct(id, product);
    return ObjectResponse.of(product, productMapper::toResponse);
  }

  @DeleteMapping(value = "/{id}", produces = "application/json")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteProduct(@PathVariable String id) {
    productService.deleteProduct(id);
  }
}
