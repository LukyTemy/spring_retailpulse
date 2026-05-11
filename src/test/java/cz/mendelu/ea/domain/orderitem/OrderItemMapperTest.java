package cz.mendelu.ea.domain.orderitem;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import cz.mendelu.ea.domain.order.Order;
import cz.mendelu.ea.domain.order.OrderRepository;
import cz.mendelu.ea.domain.product.Product;
import cz.mendelu.ea.domain.product.ProductRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.Mockito;

class OrderItemMapperTest {

  private final OrderItemMapper mapper = Mappers.getMapper(OrderItemMapper.class);

  @Test
  void toEntityMapsRequestAndResolvesReferences() {
    OrderRepository orderRepository = Mockito.mock(OrderRepository.class);
    ProductRepository productRepository = Mockito.mock(ProductRepository.class);

    Order order = new Order();
    order.setOrderId("O-1");
    Product product = new Product();
    product.setProductId("P-1");

    when(orderRepository.findById("O-1")).thenReturn(Optional.of(order));
    when(productRepository.findById("P-1")).thenReturn(Optional.of(product));

    OrderItemRequest request = new OrderItemRequest("O-1", "P-1", 3, 10.0, 290.0);

    OrderItem orderItem = mapper.toEntity(request, orderRepository, productRepository);

    assertThat(orderItem.getOrderItemId()).isNull();
    assertThat(orderItem.getOrder()).isSameAs(order);
    assertThat(orderItem.getProduct()).isSameAs(product);
    assertThat(orderItem.getQuantity()).isEqualTo(3);
    assertThat(orderItem.getDiscountApplied()).isEqualTo(10.0);
    assertThat(orderItem.getTotalAmount()).isEqualTo(290.0);
  }

  @Test
  void toResponseMapsEntity() {
    Order order = new Order();
    order.setOrderId("O-2");
    Product product = new Product();
    product.setProductId("P-5");

    OrderItem orderItem = new OrderItem();
    orderItem.setOrderItemId(11L);
    orderItem.setOrder(order);
    orderItem.setProduct(product);
    orderItem.setQuantity(2);
    orderItem.setDiscountApplied(5.0);
    orderItem.setTotalAmount(99.0);

    OrderItemResponse response = mapper.toResponse(orderItem);

    assertThat(response.getOrderItemId()).isEqualTo(11L);
    assertThat(response.getOrderId()).isEqualTo("O-2");
    assertThat(response.getProductId()).isEqualTo("P-5");
    assertThat(response.getQuantity()).isEqualTo(2);
    assertThat(response.getDiscountApplied()).isEqualTo(5.0);
    assertThat(response.getTotalAmount()).isEqualTo(99.0);
  }
}
