package cz.mendelu.ea.domain.analytics;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CategoryPerformanceResponse {
  private String category;
  private int itemCount;
  private double averageRevenueLoss;
  private double totalRevenueLoss;
}
