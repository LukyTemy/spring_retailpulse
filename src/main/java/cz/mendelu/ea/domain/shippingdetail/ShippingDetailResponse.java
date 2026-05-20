package cz.mendelu.ea.domain.shippingdetail;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Shipping detail response")
public class ShippingDetailResponse {

  @Schema(description = "Shipping detail id", required = true)
  @NotNull
  private Long shippingDetailId;

  @Schema(description = "Order id", required = true)
  @NotNull
  private String orderId;

  @Schema(description = "Shipping cost", required = true)
  @NotNull
  private Double shippingCost;

  @Schema(description = "Delivery time in days", required = true)
  @NotNull
  private Integer deliveryTimeDays;

  @Schema(description = "Returned flag (yes/no)", required = true)
  @NotNull
  private String returned;
}
