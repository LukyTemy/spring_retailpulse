package cz.mendelu.ea.domain.shippingdetail;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShippingDetailResponse {

  @NotNull private Long shippingDetailId;
  @NotNull private String orderId;
  @NotNull private Double shippingCost;
  @NotNull private Integer deliveryTimeDays;
  @NotNull private String returned;
}
