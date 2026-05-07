package cz.mendelu.ea.domain.analytics;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class DeliveryReportResponse {
  private String region;
  private int sampleCount;
  private int outliersIgnored;
  private double weightedAverageDeliveryDays;
}
