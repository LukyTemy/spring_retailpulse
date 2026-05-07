package cz.mendelu.ea.domain.orderitem;

import cz.mendelu.ea.domain.order.Order;
import cz.mendelu.ea.domain.order.OrderRepository;
import cz.mendelu.ea.domain.product.Product;
import cz.mendelu.ea.domain.product.ProductRepository;
import cz.mendelu.ea.utils.exceptions.NotFoundException;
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

  public void toOrderItem(
      OrderItem orderItem, OrderRepository orderRepository, ProductRepository productRepository) {
    Order order = orderRepository.findById(orderId).orElseThrow(NotFoundException::new);
    Product product = productRepository.findById(productId).orElseThrow(NotFoundException::new);

    orderItem.setOrder(order);
    orderItem.setProduct(product);
    orderItem.setQuantity(quantity);
    orderItem.setDiscountApplied(discountApplied);
    orderItem.setTotalAmount(totalAmount);
  }
}
