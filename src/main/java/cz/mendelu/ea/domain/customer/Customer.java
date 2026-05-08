package cz.mendelu.ea.domain.customer;

import cz.mendelu.ea.domain.order.Order;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "customer")
@Data
@NoArgsConstructor
public class Customer {

  @Id
  @Column(name = "customer_id")
  private String customerId;

  @NotNull
  @Column(name = "age")
  private Integer age;

  @NotNull
  @Column(name = "gender")
  private String gender;

  @NotNull
  @Column(name = "region")
  private String region;

  @OneToMany(mappedBy = "customer", fetch = FetchType.LAZY)
  @ToString.Exclude
  @EqualsAndHashCode.Exclude
  private List<Order> orders = new ArrayList<>();

  public Customer(String customerId, Integer age, String gender, String region) {
    this.customerId = customerId;
    this.age = age;
    this.gender = gender;
    this.region = region;
  }
}
