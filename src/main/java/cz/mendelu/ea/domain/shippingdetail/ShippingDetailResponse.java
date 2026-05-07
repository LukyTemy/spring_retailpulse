package cz.mendelu.ea.domain.shippingdetail;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ShippingDetailResponse {

  @NotNull private Long shippingDetailId;
  @NotNull private String orderId;
  @NotNull private Double shippingCost;
  @NotNull private Integer deliveryTimeDays;
  @NotNull private String returned;

  public ShippingDetailResponse(ShippingDetail shippingDetail) {
    this.shippingDetailId = shippingDetail.getShippingDetailId();
    this.orderId = shippingDetail.getOrder().getOrderId();
    this.shippingCost = shippingDetail.getShippingCost();
    this.deliveryTimeDays = shippingDetail.getDeliveryTimeDays();
    this.returned = shippingDetail.getReturned();
  }
}
