package cz.mendelu.ea.domain.product;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "Payload to create or update a product")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductRequest {

  @Schema(description = "Product category", required = true)
  @NotNull
  private String category;
}
