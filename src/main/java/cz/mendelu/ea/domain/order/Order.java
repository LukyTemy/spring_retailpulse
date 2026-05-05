package cz.mendelu.ea.domain.order;

import cz.mendelu.ea.domain.customer.Customer;
import cz.mendelu.ea.domain.product.Product;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "ecommerce_order")
@Data
@NoArgsConstructor
public class Order {
    @Id
    private String orderId;
    @ManyToOne
    private Customer customer;
    @ManyToOne private Product product;
    private double price;
    private double discount;
    private int quantity;
    private String paymentMethod;
    private java.time.LocalDate orderDate;
    private int deliveryTimeDays;
    private String region;
    private String returned;
    private double totalAmount;
    private double shippingCost;
    private double profitMargin;
}