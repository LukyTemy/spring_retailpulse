package cz.mendelu.ea.domain.customer;

import cz.mendelu.ea.domain.order.OrderResponse;
import jakarta.validation.constraints.NotNull;
import java.util.List;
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

  private List<OrderResponse> orders;
}
