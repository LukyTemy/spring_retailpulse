package cz.mendelu.ea.domain.analytics;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Schema(description = "Regional profitability metrics")
public class RegionalProfitabilityResponse {
  private String region;
  private int orderCount;
  private double totalRevenue;
  private double totalShippingCost;
  private double returnedLoss;
  private double netProfitability;
}
