package cz.mendelu.ea.domain.shippingdetail;

import cz.mendelu.ea.domain.order.Order;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "shipping_details")
@Data
@NoArgsConstructor
public class ShippingDetail {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "shipping_detail_id")
  private Long shippingDetailId;

  @NotNull
  @OneToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "order_id", nullable = false, unique = true)
  @ToString.Exclude
  @EqualsAndHashCode.Exclude
  private Order order;

  @NotNull
  @Column(name = "shipping_cost", nullable = false)
  private Double shippingCost;

  @NotNull
  @Column(name = "delivery_time_days", nullable = false)
  private Integer deliveryTimeDays;

  @NotNull
  @Column(nullable = false)
  private String returned;
}
