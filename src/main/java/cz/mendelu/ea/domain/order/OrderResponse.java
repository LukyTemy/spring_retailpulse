package cz.mendelu.ea.domain.order;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {

  @NotNull private String orderId;
  @NotNull private String customerId;
  @NotNull private String productId;
  @NotNull private Double price;
  @NotNull private Double discount;
  @NotNull private Integer quantity;
  @NotNull private String paymentMethod;
  @NotNull private LocalDate orderDate;
  @NotNull private Integer deliveryTimeDays;
  @NotNull private String returned;
  @NotNull private Double totalAmount;
  @NotNull private Double shippingCost;
  @NotNull private Double profitMargin;
}
