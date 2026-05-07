package cz.mendelu.ea.domain.order;

import cz.mendelu.ea.domain.customer.Customer;
import cz.mendelu.ea.domain.customer.CustomerRepository;
import cz.mendelu.ea.domain.product.Product;
import cz.mendelu.ea.domain.product.ProductRepository;
import cz.mendelu.ea.utils.exceptions.NotFoundException;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderRequest {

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

  public void toOrder(
      Order order, CustomerRepository customerRepository, ProductRepository productRepository) {
    Customer customer = customerRepository.findById(customerId).orElseThrow(NotFoundException::new);
    Product product = productRepository.findById(productId).orElseThrow(NotFoundException::new);

    order.setCustomer(customer);
    order.setProduct(product);
    order.setPrice(price);
    order.setDiscount(discount);
    order.setQuantity(quantity);
    order.setPaymentMethod(paymentMethod);
    order.setOrderDate(orderDate);
    order.setDeliveryTimeDays(deliveryTimeDays);
    order.setReturned(returned);
    order.setTotalAmount(totalAmount);
    order.setShippingCost(shippingCost);
    order.setProfitMargin(profitMargin);
  }
}
