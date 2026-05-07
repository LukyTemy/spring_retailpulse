package cz.mendelu.ea.domain.shippingdetail;

import cz.mendelu.ea.domain.order.Order;
import cz.mendelu.ea.domain.order.OrderRepository;
import cz.mendelu.ea.utils.exceptions.NotFoundException;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ShippingDetailRequest {

  @NotNull private String orderId;
  @NotNull private Double shippingCost;
  @NotNull private Integer deliveryTimeDays;
  @NotNull private String returned;

  public void toShippingDetail(ShippingDetail shippingDetail, OrderRepository orderRepository) {
    Order order = orderRepository.findById(orderId).orElseThrow(NotFoundException::new);
    shippingDetail.setOrder(order);
    shippingDetail.setShippingCost(shippingCost);
    shippingDetail.setDeliveryTimeDays(deliveryTimeDays);
    shippingDetail.setReturned(returned);
  }
}
