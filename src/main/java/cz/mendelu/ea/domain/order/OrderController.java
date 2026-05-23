package cz.mendelu.ea.domain.order;

import cz.mendelu.ea.config.RateLimitingService;
import cz.mendelu.ea.domain.customer.CustomerRepository;
import cz.mendelu.ea.domain.product.ProductRepository;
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
@RequestMapping("orders")
@Validated
@Tag(name = "Orders", description = "CRUD operations for orders")
@SecurityRequirement(name = "bearerAuth")
public class OrderController {

  private final OrderService orderService;
  private final OrderMapper orderMapper;
  private final CustomerRepository customerRepository;
  private final ProductRepository productRepository;
  private final RateLimitingService rateLimitingService;

  public OrderController(
      OrderService orderService,
      OrderMapper orderMapper,
      CustomerRepository customerRepository,
      ProductRepository productRepository,
      RateLimitingService rateLimitingService) {
    this.orderService = orderService;
    this.orderMapper = orderMapper;
    this.customerRepository = customerRepository;
    this.productRepository = productRepository;
    this.rateLimitingService = rateLimitingService;
  }

  @GetMapping(value = "", produces = "application/json")
  @Operation(summary = "List orders")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Orders listed",
        content =
            @Content(array = @ArraySchema(schema = @Schema(implementation = OrderResponse.class))))
  })
  public ArrayResponse<OrderResponse> getOrders(
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(required = false) String search,
      @RequestParam(defaultValue = "orderId") String sort,
      @RequestParam(defaultValue = "asc") String direction,
      @AuthenticationPrincipal Jwt jwt) {
    Bucket bucket = rateLimitingService.resolveBucket(jwt);
    if (!bucket.tryConsume(1)) {
      throw new RateLimitException();
    }

    int normalizedPage = orderService.normalizePage(page);
    var pagedResult = orderService.getOrders(normalizedPage, search, sort, direction);
    return ArrayResponse.of(
        pagedResult.items, orderMapper::toResponse, normalizedPage, pagedResult.totalElements);
  }

  @GetMapping(value = "/{id}", produces = "application/json")
  @Operation(summary = "Get order by id")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Order found",
        content = @Content(schema = @Schema(implementation = OrderResponse.class))),
    @ApiResponse(
        responseCode = "404",
        description = "Order not found",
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
  public ObjectResponse<OrderResponse> getOrder(
      @PathVariable @io.swagger.v3.oas.annotations.Parameter(description = "Order id") String id,
      @AuthenticationPrincipal Jwt jwt) {
    Bucket bucket = rateLimitingService.resolveBucket(jwt);
    if (!bucket.tryConsume(1)) {
      throw new RateLimitException();
    }

    Order order = orderService.getOrder(id).orElseThrow(NotFoundException::new);
    return ObjectResponse.of(order, orderMapper::toResponse);
  }

  @PutMapping(value = "/{id}/return", produces = "application/json")
  @ResponseStatus(HttpStatus.ACCEPTED)
  @Operation(summary = "Mark order as returned")
  @ApiResponses({
    @ApiResponse(
        responseCode = "202",
        description = "Order marked as returned",
        content = @Content(schema = @Schema(implementation = OrderResponse.class))),
    @ApiResponse(
        responseCode = "404",
        description = "Order not found",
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
  public ObjectResponse<OrderResponse> returnOrder(
      @PathVariable String id, @AuthenticationPrincipal Jwt jwt) {
    Bucket bucket = rateLimitingService.resolveBucket(jwt);
    if (!bucket.tryConsume(1)) {
      throw new RateLimitException();
    }

    Order order = orderService.markAsReturned(id);
    return ObjectResponse.of(order, orderMapper::toResponse);
  }

  @PutMapping(value = "/{id}/cancel", produces = "application/json")
  @ResponseStatus(HttpStatus.ACCEPTED)
  @Operation(summary = "Cancel order")
  @ApiResponses({
    @ApiResponse(
        responseCode = "202",
        description = "Order cancelled",
        content = @Content(schema = @Schema(implementation = OrderResponse.class))),
    @ApiResponse(
        responseCode = "404",
        description = "Order not found",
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
  public ObjectResponse<OrderResponse> cancelOrder(
      @PathVariable String id, @AuthenticationPrincipal Jwt jwt) {
    Bucket bucket = rateLimitingService.resolveBucket(jwt);
    if (!bucket.tryConsume(1)) {
      throw new RateLimitException();
    }

    Order order = orderService.cancelOrder(id);
    return ObjectResponse.of(order, orderMapper::toResponse);
  }

  @PostMapping(value = "/{id}", produces = "application/json")
  @ResponseStatus(HttpStatus.CREATED)
  @Operation(summary = "Create order")
  @ApiResponses({
    @ApiResponse(
        responseCode = "201",
        description = "Order created",
        content = @Content(schema = @Schema(implementation = OrderResponse.class))),
    @ApiResponse(
        responseCode = "400",
        description = "Validation error",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class))),
    @ApiResponse(
        responseCode = "404",
        description = "Referenced entity not found",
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
      description = "Order create payload",
      required = true,
      content = @Content(schema = @Schema(implementation = OrderRequest.class)))
  public ObjectResponse<OrderResponse> createOrder(
      @PathVariable String id,
      @RequestBody @Valid OrderRequest request,
      @AuthenticationPrincipal Jwt jwt) {
    Bucket bucket = rateLimitingService.resolveBucket(jwt);
    if (!bucket.tryConsume(1)) {
      throw new RateLimitException();
    }

    Order order = orderMapper.toEntity(request, customerRepository, productRepository);
    order.setOrderId(id);
    orderService.createOrder(order);
    return ObjectResponse.of(order, orderMapper::toResponse);
  }

  @PutMapping(value = "/{id}", produces = "application/json")
  @ResponseStatus(HttpStatus.ACCEPTED)
  @Operation(summary = "Update order")
  @ApiResponses({
    @ApiResponse(
        responseCode = "202",
        description = "Order updated",
        content = @Content(schema = @Schema(implementation = OrderResponse.class))),
    @ApiResponse(
        responseCode = "400",
        description = "Validation error",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class))),
    @ApiResponse(
        responseCode = "404",
        description = "Order or referenced entity not found",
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
      description = "Order update payload",
      required = true,
      content = @Content(schema = @Schema(implementation = OrderRequest.class)))
  public ObjectResponse<OrderResponse> updateOrder(
      @PathVariable String id,
      @RequestBody @Valid OrderRequest request,
      @AuthenticationPrincipal Jwt jwt) {
    Bucket bucket = rateLimitingService.resolveBucket(jwt);
    if (!bucket.tryConsume(1)) {
      throw new RateLimitException();
    }

    Order order = orderService.getOrder(id).orElseThrow(NotFoundException::new);
    orderMapper.updateEntityFromRequest(request, order, customerRepository, productRepository);
    orderService.updateOrder(id, order);
    return ObjectResponse.of(order, orderMapper::toResponse);
  }

  @DeleteMapping(value = "/{id}", produces = "application/json")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(summary = "Delete order")
  @ApiResponses({
    @ApiResponse(responseCode = "204", description = "Order deleted"),
    @ApiResponse(
        responseCode = "404",
        description = "Order not found",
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
  public void deleteOrder(@PathVariable String id, @AuthenticationPrincipal Jwt jwt) {
    Bucket bucket = rateLimitingService.resolveBucket(jwt);
    if (!bucket.tryConsume(1)) {
      throw new RateLimitException();
    }

    orderService.deleteOrder(id);
  }
}
