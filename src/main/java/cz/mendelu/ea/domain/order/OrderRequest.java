package cz.mendelu.ea.domain.order;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "Payload to create or update an order")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderRequest {

  @Schema(description = "Customer id", required = true)
  @NotNull
  private String customerId;

  @Schema(description = "Product id", required = true)
  @NotNull
  private String productId;

  @Schema(description = "Unit price", required = true)
  @NotNull
  private Double price;

  @Schema(description = "Discount applied", required = true)
  @NotNull
  private Double discount;

  @Schema(description = "Quantity ordered", required = true)
  @NotNull
  private Integer quantity;

  @Schema(description = "Payment method", required = true)
  @NotNull
  private String paymentMethod;

  @Schema(description = "Order date", required = true)
  @NotNull
  private LocalDate orderDate;

  @Schema(description = "Estimated delivery time in days", required = true)
  @NotNull
  private Integer deliveryTimeDays;

  @Schema(description = "Returned flag (yes/no)", required = true)
  @NotNull
  private String returned;

  @Schema(description = "Total amount", required = true)
  @NotNull
  private Double totalAmount;

  @Schema(description = "Shipping cost", required = true)
  @NotNull
  private Double shippingCost;

  @Schema(description = "Profit margin", required = true)
  @NotNull
  private Double profitMargin;
}
