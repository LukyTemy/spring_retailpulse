package cz.mendelu.ea.domain.orderitem;

import cz.mendelu.ea.domain.order.Order;
import cz.mendelu.ea.domain.order.OrderRepository;
import cz.mendelu.ea.domain.product.Product;
import cz.mendelu.ea.domain.product.ProductRepository;
import cz.mendelu.ea.utils.exceptions.NotFoundException;
import java.util.List;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface OrderItemMapper {

  @Mapping(target = "orderItemId", ignore = true)
  @Mapping(target = "order", source = "orderId", qualifiedByName = "mapOrder")
  @Mapping(target = "product", source = "productId", qualifiedByName = "mapProductForOrderItem")
  OrderItem toEntity(
      OrderItemRequest request,
      @Context OrderRepository orderRepository,
      @Context ProductRepository productRepository);

  @Mapping(target = "orderItemId", ignore = true)
  @Mapping(target = "order", source = "orderId", qualifiedByName = "mapOrder")
  @Mapping(target = "product", source = "productId", qualifiedByName = "mapProductForOrderItem")
  void updateEntityFromRequest(
      OrderItemRequest request,
      @MappingTarget OrderItem orderItem,
      @Context OrderRepository orderRepository,
      @Context ProductRepository productRepository);

  @Mapping(target = "orderId", source = "order.orderId")
  @Mapping(target = "productId", source = "product.productId")
  OrderItemResponse toResponse(OrderItem orderItem);

  List<OrderItemResponse> toResponseList(List<OrderItem> orderItems);

  @Named("mapOrder")
  default Order mapOrder(String orderId, @Context OrderRepository orderRepository) {
    return orderRepository.findById(orderId).orElseThrow(NotFoundException::new);
  }

  @Named("mapProductForOrderItem")
  default Product mapProductForOrderItem(
      String productId, @Context ProductRepository productRepository) {
    return productRepository.findById(productId).orElseThrow(NotFoundException::new);
  }
}
