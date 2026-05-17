package cz.mendelu.ea.config;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
enum PricingPlan {
  BASIC(10),
  PRO(100);

  private final int rateLimit;

  static PricingPlan forRoles(List<String> roles) {
    if (roles.contains("SUPERADMIN")) {
      return PRO;
    }
    return BASIC;
  }
}
