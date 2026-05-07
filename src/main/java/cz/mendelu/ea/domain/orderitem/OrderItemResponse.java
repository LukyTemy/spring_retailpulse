package cz.mendelu.ea.domain.orderitem;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderItemResponse {

  @NotNull private Long orderItemId;
  @NotNull private String orderId;
  @NotNull private String productId;
  @NotNull private Integer quantity;
  private Double discountApplied;
  @NotNull private Double totalAmount;

  public OrderItemResponse(OrderItem orderItem) {
    this.orderItemId = orderItem.getOrderItemId();
    this.orderId = orderItem.getOrder().getOrderId();
    this.productId = orderItem.getProduct().getProductId();
    this.quantity = orderItem.getQuantity();
    this.discountApplied = orderItem.getDiscountApplied();
    this.totalAmount = orderItem.getTotalAmount();
  }
}
