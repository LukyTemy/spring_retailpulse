package cz.mendelu.ea.domain.orderitem;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderItemRequest {

  @NotNull private String orderId;
  @NotNull private String productId;
  @NotNull private Integer quantity;
  private Double discountApplied;
  @NotNull private Double totalAmount;
}
