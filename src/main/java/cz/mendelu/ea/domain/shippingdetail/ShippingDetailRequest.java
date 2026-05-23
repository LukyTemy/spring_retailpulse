package cz.mendelu.ea.domain.shippingdetail;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "Payload to create or update shipping details")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ShippingDetailRequest {

  @Schema(description = "Associated order id", required = true)
  @NotNull
  private String orderId;

  @Schema(description = "Shipping cost", required = true)
  @NotNull
  private Double shippingCost;

  @Schema(description = "Estimated delivery time in days", required = true)
  @NotNull
  private Integer deliveryTimeDays;

  @Schema(description = "Returned flag (yes/no)", required = true)
  @NotNull
  private String returned;
}
