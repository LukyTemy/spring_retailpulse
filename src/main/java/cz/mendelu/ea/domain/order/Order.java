package cz.mendelu.ea.domain.order;

import cz.mendelu.ea.domain.customer.Customer;
import cz.mendelu.ea.domain.orderitem.OrderItem;
import cz.mendelu.ea.domain.product.Product;
import cz.mendelu.ea.domain.shippingdetail.ShippingDetail;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "ecommerce_order")
@Data
@NoArgsConstructor
public class Order {
  @Id
  @Column(name = "order_id")
  private String orderId;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "customer_id")
  @ToString.Exclude
  @EqualsAndHashCode.Exclude
  private Customer customer;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "product_id")
  @ToString.Exclude
  @EqualsAndHashCode.Exclude
  private Product product;

  @OneToMany(
      mappedBy = "order",
      fetch = FetchType.LAZY,
      cascade = CascadeType.REMOVE,
      orphanRemoval = true)
  @ToString.Exclude
  @EqualsAndHashCode.Exclude
  private List<OrderItem> orderItems = new ArrayList<>();

  @OneToOne(mappedBy = "order", fetch = FetchType.LAZY)
  @ToString.Exclude
  @EqualsAndHashCode.Exclude
  private ShippingDetail shippingDetail;

  @Column(name = "price")
  private double price;

  @Column(name = "discount")
  private double discount;

  @Column(name = "quantity")
  private int quantity;

  @Column(name = "payment_method")
  private String paymentMethod;

  @Column(name = "order_date")
  private LocalDate orderDate;

  @Column(name = "delivery_time_days")
  private int deliveryTimeDays;

  @Column(name = "returned")
  private String returned;

  @Column(name = "total_amount")
  private double totalAmount;

  @Column(name = "shipping_cost")
  private double shippingCost;

  @Column(name = "profit_margin")
  private double profitMargin;
}
