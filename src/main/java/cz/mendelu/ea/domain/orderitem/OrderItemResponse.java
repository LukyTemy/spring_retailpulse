package cz.mendelu.ea.domain.orderitem;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Order item response")
public class OrderItemResponse {

  @Schema(description = "Order item id", required = true)
  @NotNull
  private Long orderItemId;

  @Schema(description = "Order id", required = true)
  @NotNull
  private String orderId;

  @Schema(description = "Product id", required = true)
  @NotNull
  private String productId;

  @Schema(description = "Quantity ordered", required = true)
  @NotNull
  private Integer quantity;

  @Schema(description = "Discount applied (absolute)")
  private Double discountApplied;

  @Schema(description = "Total amount for this item", required = true)
  @NotNull
  private Double totalAmount;
}
