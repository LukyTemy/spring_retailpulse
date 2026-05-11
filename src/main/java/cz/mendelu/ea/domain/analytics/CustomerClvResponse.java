package cz.mendelu.ea.domain.analytics;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CustomerClvResponse {
  private String customerId;
  private int orderCount;
  private double totalSpent;
  private double averageOrderValue;
  private double frequencyWeight;
  private double recencyWeight;
  private double predictedClv;
}
