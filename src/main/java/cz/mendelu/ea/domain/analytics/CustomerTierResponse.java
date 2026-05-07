package cz.mendelu.ea.domain.analytics;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CustomerTierResponse {
  private String customerId;
  private String tier;
  private int orderCount;
  private double totalSpent;
}
