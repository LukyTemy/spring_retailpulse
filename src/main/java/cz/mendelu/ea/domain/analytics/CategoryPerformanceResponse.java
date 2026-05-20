package cz.mendelu.ea.domain.analytics;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Schema(description = "Category performance metrics")
public class CategoryPerformanceResponse {
  private String category;
  private int itemCount;
  private double averageRevenueLoss;
  private double totalRevenueLoss;
}
