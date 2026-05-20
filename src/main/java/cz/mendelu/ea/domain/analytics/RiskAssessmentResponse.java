package cz.mendelu.ea.domain.analytics;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Schema(description = "Return risk assessment row")
public class RiskAssessmentResponse {
  private String ageGroup;
  private String category;
  private int sampleCount;
  private int returnedCount;
  private double returnRate;
  private double riskScore;
}
