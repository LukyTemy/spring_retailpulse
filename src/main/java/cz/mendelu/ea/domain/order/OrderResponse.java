package cz.mendelu.ea.domain.order;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Data;

@Data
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

  public OrderResponse(Order order) {
    this.orderId = order.getOrderId();
    this.customerId = order.getCustomer().getCustomerId();
    this.productId = order.getProduct().getProductId();
    this.price = order.getPrice();
    this.discount = order.getDiscount();
    this.quantity = order.getQuantity();
    this.paymentMethod = order.getPaymentMethod();
    this.orderDate = order.getOrderDate();
    this.deliveryTimeDays = order.getDeliveryTimeDays();
    this.returned = order.getReturned();
    this.totalAmount = order.getTotalAmount();
    this.shippingCost = order.getShippingCost();
    this.profitMargin = order.getProfitMargin();
  }
}
