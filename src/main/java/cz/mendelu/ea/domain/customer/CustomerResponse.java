package cz.mendelu.ea.domain.customer;

import cz.mendelu.ea.domain.order.OrderResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Customer response")
public class CustomerResponse {

  @Schema(description = "Customer id", required = true)
  @NotNull
  private String customerId;

  @Schema(description = "Customer age", required = true)
  @NotNull
  private Integer age;

  @Schema(description = "Customer gender", required = true)
  @NotNull
  private String gender;

  @Schema(description = "Customer region", required = true)
  @NotNull
  private String region;

  private List<OrderResponse> orders;
}
