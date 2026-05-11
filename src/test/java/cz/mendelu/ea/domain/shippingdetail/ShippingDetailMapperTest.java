package cz.mendelu.ea.domain.shippingdetail;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import cz.mendelu.ea.domain.order.Order;
import cz.mendelu.ea.domain.order.OrderRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.Mockito;

class ShippingDetailMapperTest {

  private final ShippingDetailMapper mapper = Mappers.getMapper(ShippingDetailMapper.class);

  @Test
  void toEntityMapsRequestAndResolvesOrder() {
    OrderRepository orderRepository = Mockito.mock(OrderRepository.class);
    Order order = new Order();
    order.setOrderId("O-100");
    when(orderRepository.findById("O-100")).thenReturn(Optional.of(order));

    ShippingDetailRequest request = new ShippingDetailRequest("O-100", 15.5, 4, "No");

    ShippingDetail detail = mapper.toEntity(request, orderRepository);

    assertThat(detail.getShippingDetailId()).isNull();
    assertThat(detail.getOrder()).isSameAs(order);
    assertThat(detail.getShippingCost()).isEqualTo(15.5);
    assertThat(detail.getDeliveryTimeDays()).isEqualTo(4);
    assertThat(detail.getReturned()).isEqualTo("No");
  }

  @Test
  void toResponseMapsEntity() {
    Order order = new Order();
    order.setOrderId("O-321");
    ShippingDetail detail = new ShippingDetail();
    detail.setShippingDetailId(3L);
    detail.setOrder(order);
    detail.setShippingCost(8.0);
    detail.setDeliveryTimeDays(2);
    detail.setReturned("Yes");

    ShippingDetailResponse response = mapper.toResponse(detail);

    assertThat(response.getShippingDetailId()).isEqualTo(3L);
    assertThat(response.getOrderId()).isEqualTo("O-321");
    assertThat(response.getShippingCost()).isEqualTo(8.0);
    assertThat(response.getDeliveryTimeDays()).isEqualTo(2);
    assertThat(response.getReturned()).isEqualTo("Yes");
  }
}
