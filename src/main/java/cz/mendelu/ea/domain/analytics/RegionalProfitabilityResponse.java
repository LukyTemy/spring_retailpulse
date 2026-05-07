package cz.mendelu.ea.domain.analytics;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RegionalProfitabilityResponse {
  private String region;
  private int orderCount;
  private double totalRevenue;
  private double totalShippingCost;
  private double returnedLoss;
  private double netProfitability;
}
