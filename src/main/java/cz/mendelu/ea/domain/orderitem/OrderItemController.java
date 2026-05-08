package cz.mendelu.ea.domain.orderitem;

import cz.mendelu.ea.domain.order.OrderRepository;
import cz.mendelu.ea.domain.product.ProductRepository;
import cz.mendelu.ea.utils.exceptions.NotFoundException;
import cz.mendelu.ea.utils.response.ArrayResponse;
import cz.mendelu.ea.utils.response.ObjectResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("order-items")
@Validated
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
  public ArrayResponse<OrderItemResponse> getOrderItems() {
    return ArrayResponse.of(orderItemService.getAllOrderItems(), orderItemMapper::toResponse);
  }

  @GetMapping(value = "/{id}", produces = "application/json")
  public ObjectResponse<OrderItemResponse> getOrderItem(@PathVariable Long id) {
    OrderItem orderItem = orderItemService.getOrderItem(id).orElseThrow(NotFoundException::new);
    return ObjectResponse.of(orderItem, orderItemMapper::toResponse);
  }

  @PostMapping(value = "", produces = "application/json")
  @ResponseStatus(HttpStatus.CREATED)
  public ObjectResponse<OrderItemResponse> createOrderItem(
      @RequestBody @Valid OrderItemRequest request) {
    OrderItem orderItem = orderItemMapper.toEntity(request, orderRepository, productRepository);
    orderItemService.createOrderItem(orderItem);
    return ObjectResponse.of(orderItem, orderItemMapper::toResponse);
  }

  @PutMapping(value = "/{id}", produces = "application/json")
  @ResponseStatus(HttpStatus.ACCEPTED)
  public ObjectResponse<OrderItemResponse> updateOrderItem(
      @PathVariable Long id, @RequestBody @Valid OrderItemRequest request) {
    OrderItem orderItem = orderItemService.getOrderItem(id).orElseThrow(NotFoundException::new);
    orderItemMapper.updateEntityFromRequest(request, orderItem, orderRepository, productRepository);
    orderItemService.updateOrderItem(id, orderItem);
    return ObjectResponse.of(orderItem, orderItemMapper::toResponse);
  }

  @DeleteMapping(value = "/{id}", produces = "application/json")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteOrderItem(@PathVariable Long id) {
    orderItemService.deleteOrderItem(id);
  }
}
