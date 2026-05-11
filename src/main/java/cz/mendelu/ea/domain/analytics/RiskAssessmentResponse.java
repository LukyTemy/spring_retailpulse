package cz.mendelu.ea.domain.analytics;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RiskAssessmentResponse {
  private String ageGroup;
  private String category;
  private int sampleCount;
  private int returnedCount;
  private double returnRate;
  private double riskScore;
}
