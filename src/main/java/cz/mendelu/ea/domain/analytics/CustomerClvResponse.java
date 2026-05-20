package cz.mendelu.ea.domain.analytics;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Schema(description = "Customer CLV response")
public class CustomerClvResponse {
  private String customerId;
  private int orderCount;
  private double totalSpent;
  private double averageOrderValue;
  private double frequencyWeight;
  private double recencyWeight;
  private double predictedClv;
}
