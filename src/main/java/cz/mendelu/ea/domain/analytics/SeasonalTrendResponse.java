package cz.mendelu.ea.domain.analytics;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SeasonalTrendResponse {
  private String month;
  private double totalAmount;
  private double ema;
  private boolean anomaly;
}
