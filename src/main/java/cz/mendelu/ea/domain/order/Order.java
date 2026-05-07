package cz.mendelu.ea.domain.order;

import cz.mendelu.ea.domain.customer.Customer;
import cz.mendelu.ea.domain.product.Product;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "ecommerce_order")
@Data
@NoArgsConstructor
public class Order {
  @Id private String orderId;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "customer_id")
  private Customer customer;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "product_id")
  private Product product;

  private double price;
  private double discount;
  private int quantity;
  private String paymentMethod;
  private java.time.LocalDate orderDate;
  private int deliveryTimeDays;
  private String returned;
  private double totalAmount;
  private double shippingCost;
  private double profitMargin;
}
