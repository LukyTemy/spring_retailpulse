package cz.mendelu.ea.domain.customer;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerResponse {

  @NotNull private String customerId;
  @NotNull private Integer age;
  @NotNull private String gender;
  @NotNull private String region;
}
