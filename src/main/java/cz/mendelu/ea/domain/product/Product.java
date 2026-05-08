package cz.mendelu.ea.domain.product;

import cz.mendelu.ea.domain.order.Order;
import cz.mendelu.ea.domain.orderitem.OrderItem;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "product")
@Data
@NoArgsConstructor
public class Product {
  @Id
  @Column(name = "product_id")
  private String productId;

  @Column(name = "category")
  private String category;

  @OneToMany(mappedBy = "product", fetch = FetchType.LAZY)
  @ToString.Exclude
  @EqualsAndHashCode.Exclude
  private List<Order> orders = new ArrayList<>();

  @OneToMany(mappedBy = "product", fetch = FetchType.LAZY)
  @ToString.Exclude
  @EqualsAndHashCode.Exclude
  private List<OrderItem> orderItems = new ArrayList<>();
}
