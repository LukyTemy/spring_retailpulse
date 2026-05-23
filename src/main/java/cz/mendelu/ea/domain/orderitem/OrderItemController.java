package cz.mendelu.ea.domain.orderitem;

import cz.mendelu.ea.domain.order.OrderRepository;
import cz.mendelu.ea.domain.product.ProductRepository;
import cz.mendelu.ea.utils.exceptions.NotFoundException;
import cz.mendelu.ea.utils.response.ArrayResponse;
import cz.mendelu.ea.utils.response.ObjectResponse;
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
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("order-items")
@Validated
@Tag(name = "Order Items", description = "CRUD operations for order items")
@SecurityRequirement(name = "bearerAuth")
public class OrderItemController {

  private final OrderItemService orderItemService;
  private final OrderItemMapper orderItemMapper;
  private final OrderRepository orderRepository;
  private final ProductRepository productRepository;

  public OrderItemController(
      OrderItemService orderItemService,
      OrderItemMapper orderItemMapper,
      OrderRepository orderRepository,
      ProductRepository productRepository) {
    this.orderItemService = orderItemService;
    this.orderItemMapper = orderItemMapper;
    this.orderRepository = orderRepository;
    this.productRepository = productRepository;
  }

  @GetMapping(value = "", produces = "application/json")
  @Operation(summary = "List order items")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Order items listed",
        content =
            @Content(
                array = @ArraySchema(schema = @Schema(implementation = OrderItemResponse.class))))
  })
  public ArrayResponse<OrderItemResponse> getOrderItems(
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(required = false) String search,
      @RequestParam(defaultValue = "orderItemId") String sort,
      @RequestParam(defaultValue = "asc") String direction) {
    int normalizedPage = orderItemService.normalizePage(page);
    return ArrayResponse.of(
        orderItemService.getOrderItems(normalizedPage, search, sort, direction),
        orderItemMapper::toResponse,
        normalizedPage);
  }

  @GetMapping(value = "/{id}", produces = "application/json")
  @Operation(summary = "Get order item by id")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Order item found",
        content = @Content(schema = @Schema(implementation = OrderItemResponse.class))),
    @ApiResponse(
        responseCode = "404",
        description = "Order item not found",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class)))
  })
  public ObjectResponse<OrderItemResponse> getOrderItem(@PathVariable Long id) {
    OrderItem orderItem = orderItemService.getOrderItem(id).orElseThrow(NotFoundException::new);
    return ObjectResponse.of(orderItem, orderItemMapper::toResponse);
  }

  @PostMapping(value = "", produces = "application/json")
  @ResponseStatus(HttpStatus.CREATED)
  @Operation(summary = "Create order item")
  @ApiResponses({
    @ApiResponse(
        responseCode = "201",
        description = "Order item created",
        content = @Content(schema = @Schema(implementation = OrderItemResponse.class))),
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
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class)))
  })
  @io.swagger.v3.oas.annotations.parameters.RequestBody(
      description = "Order item create payload",
      required = true,
      content = @Content(schema = @Schema(implementation = OrderItemRequest.class)))
  public ObjectResponse<OrderItemResponse> createOrderItem(
      @RequestBody @Valid OrderItemRequest request) {
    OrderItem orderItem = orderItemMapper.toEntity(request, orderRepository, productRepository);
    orderItemService.createOrderItem(orderItem);
    return ObjectResponse.of(orderItem, orderItemMapper::toResponse);
  }

  @PutMapping(value = "/{id}", produces = "application/json")
  @ResponseStatus(HttpStatus.ACCEPTED)
  @Operation(summary = "Update order item")
  @ApiResponses({
    @ApiResponse(
        responseCode = "202",
        description = "Order item updated",
        content = @Content(schema = @Schema(implementation = OrderItemResponse.class))),
    @ApiResponse(
        responseCode = "400",
        description = "Validation error",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class))),
    @ApiResponse(
        responseCode = "404",
        description = "Order item or referenced entity not found",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class)))
  })
  @io.swagger.v3.oas.annotations.parameters.RequestBody(
      description = "Order item update payload",
      required = true,
      content = @Content(schema = @Schema(implementation = OrderItemRequest.class)))
  public ObjectResponse<OrderItemResponse> updateOrderItem(
      @PathVariable Long id, @RequestBody @Valid OrderItemRequest request) {
    OrderItem orderItem = orderItemService.getOrderItem(id).orElseThrow(NotFoundException::new);
    orderItemMapper.updateEntityFromRequest(request, orderItem, orderRepository, productRepository);
    orderItemService.updateOrderItem(id, orderItem);
    return ObjectResponse.of(orderItem, orderItemMapper::toResponse);
  }

  @DeleteMapping(value = "/{id}", produces = "application/json")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(summary = "Delete order item")
  @ApiResponses({
    @ApiResponse(responseCode = "204", description = "Order item deleted"),
    @ApiResponse(responseCode = "404", description = "Order item not found")
  })
  public void deleteOrderItem(@PathVariable Long id) {
    orderItemService.deleteOrderItem(id);
  }
}
