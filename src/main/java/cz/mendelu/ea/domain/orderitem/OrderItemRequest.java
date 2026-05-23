package cz.mendelu.ea.domain.orderitem;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "Payload to create or update an order item")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderItemRequest {

  @Schema(description = "Associated order id", required = true)
  @NotNull
  private String orderId;

  @Schema(description = "Product id", required = true)
  @NotNull
  private String productId;

  @Schema(description = "Quantity of product", required = true)
  @NotNull
  private Integer quantity;

  @Schema(description = "Discount applied (absolute)")
  private Double discountApplied;

  @Schema(description = "Total amount for this item", required = true)
  @NotNull
  private Double totalAmount;
}
