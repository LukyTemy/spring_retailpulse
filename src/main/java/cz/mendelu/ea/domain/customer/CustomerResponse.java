package cz.mendelu.ea.domain.customer;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CustomerResponse {

  @NotNull private String customerId;
  @NotNull private Integer age;
  @NotNull private String gender;
  @NotNull private String region;

  public CustomerResponse(Customer customer) {
    this.customerId = customer.getCustomerId();
    this.age = customer.getAge();
    this.gender = customer.getGender();
    this.region = customer.getRegion();
  }
}
