package cz.mendelu.ea.domain.customer;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "Payload to create or update a customer")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomerRequest {

  @Schema(description = "Customer age", required = true)
  @NotNull
  private Integer age;

  @Schema(description = "Customer gender", required = true)
  @NotNull
  private String gender;

  @Schema(description = "Customer region", required = true)
  @NotNull
  private String region;
}
