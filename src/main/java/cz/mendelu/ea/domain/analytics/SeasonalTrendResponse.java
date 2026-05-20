package cz.mendelu.ea.domain.analytics;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Schema(description = "Monthly seasonal trend row")
public class SeasonalTrendResponse {
  private String month;
  private double totalAmount;
  private double ema;
  private boolean anomaly;
}
