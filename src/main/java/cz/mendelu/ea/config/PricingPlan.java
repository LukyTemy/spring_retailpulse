package cz.mendelu.ea.config;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
enum PricingPlan {
  FREE(10),
  BASIC(1000),
  PRO(10000);

  private final int rateLimit;

  static PricingPlan forRoles(List<String> roles) {
    if (roles.contains("SUPERADMIN")) {
      return PRO;
    } else if (roles.contains("OFFICER")) {
      return BASIC;
    } else {
      return FREE;
    }
  }
}
