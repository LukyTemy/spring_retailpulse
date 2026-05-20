package cz.mendelu.ea.domain.analytics;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Schema(description = "Delivery latency report row")
public class DeliveryReportResponse {
  private String region;
  private int sampleCount;
  private int outliersIgnored;
  private double weightedAverageDeliveryDays;
}
