package cz.mendelu.ea.domain.order;

import cz.mendelu.ea.domain.customer.CustomerRepository;
import cz.mendelu.ea.domain.product.ProductRepository;
import cz.mendelu.ea.utils.exceptions.NotFoundException;
import cz.mendelu.ea.utils.response.ArrayResponse;
import cz.mendelu.ea.utils.response.ObjectResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("orders")
@Validated
@Tag(name = "Orders", description = "CRUD operations for orders")
public class OrderController {

  private final OrderService orderService;
  private final OrderMapper orderMapper;
  private final CustomerRepository customerRepository;
  private final ProductRepository productRepository;

  public OrderController(
      OrderService orderService,
      OrderMapper orderMapper,
      CustomerRepository customerRepository,
      ProductRepository productRepository) {
    this.orderService = orderService;
    this.orderMapper = orderMapper;
    this.customerRepository = customerRepository;
    this.productRepository = productRepository;
  }

  @GetMapping(value = "", produces = "application/json")
  @Operation(summary = "List orders")
  public ArrayResponse<OrderResponse> getOrders() {
    return ArrayResponse.of(orderService.getAllOrders(), orderMapper::toResponse);
  }

  @GetMapping(value = "/{id}", produces = "application/json")
  @Operation(summary = "Get order by id")
  public ObjectResponse<OrderResponse> getOrder(@PathVariable String id) {
    Order order = orderService.getOrder(id).orElseThrow(NotFoundException::new);
    return ObjectResponse.of(order, orderMapper::toResponse);
  }

  @PutMapping(value = "/{id}/return", produces = "application/json")
  @ResponseStatus(HttpStatus.ACCEPTED)
  @Operation(summary = "Mark order as returned")
  public ObjectResponse<OrderResponse> returnOrder(@PathVariable String id) {
    Order order = orderService.markAsReturned(id);
    return ObjectResponse.of(order, orderMapper::toResponse);
  }

  @PutMapping(value = "/{id}/cancel", produces = "application/json")
  @ResponseStatus(HttpStatus.ACCEPTED)
  @Operation(summary = "Cancel order")
  public ObjectResponse<OrderResponse> cancelOrder(@PathVariable String id) {
    Order order = orderService.cancelOrder(id);
    return ObjectResponse.of(order, orderMapper::toResponse);
  }

  @PostMapping(value = "/{id}", produces = "application/json")
  @ResponseStatus(HttpStatus.CREATED)
  @Operation(summary = "Create order")
  public ObjectResponse<OrderResponse> createOrder(
      @PathVariable String id, @RequestBody @Valid OrderRequest request) {
    Order order = orderMapper.toEntity(request, customerRepository, productRepository);
    order.setOrderId(id);
    orderService.createOrder(order);
    return ObjectResponse.of(order, orderMapper::toResponse);
  }

  @PutMapping(value = "/{id}", produces = "application/json")
  @ResponseStatus(HttpStatus.ACCEPTED)
  @Operation(summary = "Update order")
  public ObjectResponse<OrderResponse> updateOrder(
      @PathVariable String id, @RequestBody @Valid OrderRequest request) {
    Order order = orderService.getOrder(id).orElseThrow(NotFoundException::new);
    orderMapper.updateEntityFromRequest(request, order, customerRepository, productRepository);
    orderService.updateOrder(id, order);
    return ObjectResponse.of(order, orderMapper::toResponse);
  }

  @DeleteMapping(value = "/{id}", produces = "application/json")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(summary = "Delete order")
  public void deleteOrder(@PathVariable String id) {
    orderService.deleteOrder(id);
  }
}
