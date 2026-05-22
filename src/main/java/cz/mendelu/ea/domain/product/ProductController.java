package cz.mendelu.ea.domain.product;

import cz.mendelu.ea.config.RateLimitingService;
import cz.mendelu.ea.utils.exceptions.NotFoundException;
import cz.mendelu.ea.utils.exceptions.RateLimitException;
import cz.mendelu.ea.utils.response.ArrayResponse;
import cz.mendelu.ea.utils.response.ObjectResponse;
import io.github.bucket4j.Bucket;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("products")
@Validated
@Tag(name = "Products", description = "CRUD operations for products")
@SecurityRequirement(name = "bearerAuth")
public class ProductController {

  private final ProductService productService;
  private final ProductMapper productMapper;
  private final RateLimitingService rateLimitingService;

  public ProductController(
      ProductService productService,
      ProductMapper productMapper,
      RateLimitingService rateLimitingService) {
    this.productService = productService;
    this.productMapper = productMapper;
    this.rateLimitingService = rateLimitingService;
  }

  @GetMapping(value = "", produces = "application/json")
  @Operation(summary = "List products")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Products listed",
        content =
            @Content(
                array = @ArraySchema(schema = @Schema(implementation = ProductResponse.class))))
  })
  public ArrayResponse<ProductResponse> getProducts(
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(required = false) String search,
      @RequestParam(defaultValue = "productId") String sort,
      @RequestParam(defaultValue = "asc") String direction,
      @AuthenticationPrincipal Jwt jwt) {
    Bucket bucket = rateLimitingService.resolveBucket(jwt);
    if (!bucket.tryConsume(1)) {
      throw new RateLimitException();
    }

    int normalizedPage = productService.normalizePage(page);
    var pagedResult = productService.getProducts(normalizedPage, search, sort, direction);
    return ArrayResponse.of(
        pagedResult.items, productMapper::toResponse, normalizedPage, pagedResult.totalElements);
  }

  @GetMapping(value = "/{id}", produces = "application/json")
  @Operation(summary = "Get product by id")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Product found",
        content = @Content(schema = @Schema(implementation = ProductResponse.class))),
    @ApiResponse(
        responseCode = "404",
        description = "Product not found",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class))),
    @ApiResponse(
        responseCode = "429",
        description = "Rate limit exceeded",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class)))
  })
  public ObjectResponse<ProductResponse> getProduct(
      @PathVariable @io.swagger.v3.oas.annotations.Parameter(description = "Product id") String id,
      @AuthenticationPrincipal Jwt jwt) {
    Bucket bucket = rateLimitingService.resolveBucket(jwt);
    if (!bucket.tryConsume(1)) {
      throw new RateLimitException();
    }

    Product product = productService.getProduct(id).orElseThrow(NotFoundException::new);
    return ObjectResponse.of(product, productMapper::toResponse);
  }

  @PostMapping(value = "", produces = "application/json")
  @ResponseStatus(HttpStatus.CREATED)
  @Operation(summary = "Create product")
  @ApiResponses({
    @ApiResponse(
        responseCode = "201",
        description = "Product created",
        content = @Content(schema = @Schema(implementation = ProductResponse.class))),
    @ApiResponse(
        responseCode = "400",
        description = "Validation error",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class))),
    @ApiResponse(
        responseCode = "429",
        description = "Rate limit exceeded",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class)))
  })
  @io.swagger.v3.oas.annotations.parameters.RequestBody(
      description = "Product create payload",
      required = true,
      content = @Content(schema = @Schema(implementation = ProductRequest.class)))
  public ObjectResponse<ProductResponse> createProduct(
      @RequestBody @Valid ProductRequest request, @AuthenticationPrincipal Jwt jwt) {
    Bucket bucket = rateLimitingService.resolveBucket(jwt);
    if (!bucket.tryConsume(1)) {
      throw new RateLimitException();
    }

    Product product = productMapper.toEntity(request);
    productService.createProduct(product);
    return ObjectResponse.of(product, productMapper::toResponse);
  }

  @PutMapping(value = "/{id}", produces = "application/json")
  @ResponseStatus(HttpStatus.ACCEPTED)
  @Operation(summary = "Update product")
  @ApiResponses({
    @ApiResponse(
        responseCode = "202",
        description = "Product updated",
        content = @Content(schema = @Schema(implementation = ProductResponse.class))),
    @ApiResponse(
        responseCode = "400",
        description = "Validation error",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class))),
    @ApiResponse(
        responseCode = "404",
        description = "Product not found",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class))),
    @ApiResponse(
        responseCode = "429",
        description = "Rate limit exceeded",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class)))
  })
  @io.swagger.v3.oas.annotations.parameters.RequestBody(
      description = "Product update payload",
      required = true,
      content = @Content(schema = @Schema(implementation = ProductRequest.class)))
  public ObjectResponse<ProductResponse> updateProduct(
      @PathVariable String id,
      @RequestBody @Valid ProductRequest request,
      @AuthenticationPrincipal Jwt jwt) {
    Bucket bucket = rateLimitingService.resolveBucket(jwt);
    if (!bucket.tryConsume(1)) {
      throw new RateLimitException();
    }

    Product product = productService.getProduct(id).orElseThrow(NotFoundException::new);
    productMapper.updateEntityFromRequest(request, product);
    productService.updateProduct(id, product);
    return ObjectResponse.of(product, productMapper::toResponse);
  }

  @DeleteMapping(value = "/{id}", produces = "application/json")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(summary = "Delete product")
  @ApiResponses({
    @ApiResponse(responseCode = "204", description = "Product deleted"),
    @ApiResponse(
        responseCode = "404",
        description = "Product not found",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class))),
    @ApiResponse(
        responseCode = "429",
        description = "Rate limit exceeded",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class)))
  })
  public void deleteProduct(@PathVariable String id, @AuthenticationPrincipal Jwt jwt) {
    Bucket bucket = rateLimitingService.resolveBucket(jwt);
    if (!bucket.tryConsume(1)) {
      throw new RateLimitException();
    }

    productService.deleteProduct(id);
  }
}
