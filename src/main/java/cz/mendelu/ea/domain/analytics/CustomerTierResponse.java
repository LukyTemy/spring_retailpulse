package cz.mendelu.ea.domain.analytics;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Schema(description = "Top customer tier row")
public class CustomerTierResponse {
  private String customerId;
  private String tier;
  private int orderCount;
  private double totalSpent;
}
