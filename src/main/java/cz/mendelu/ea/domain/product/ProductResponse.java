package cz.mendelu.ea.domain.product;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Product response")
public class ProductResponse {

  @Schema(description = "Product id", required = true)
  @NotNull
  private String productId;

  @Schema(description = "Product category", required = true)
  @NotNull
  private String category;
}
