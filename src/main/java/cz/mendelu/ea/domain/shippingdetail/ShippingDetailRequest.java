package cz.mendelu.ea.domain.shippingdetail;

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
}
