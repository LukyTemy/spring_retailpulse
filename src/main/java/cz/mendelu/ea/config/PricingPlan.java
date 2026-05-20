package cz.mendelu.ea.config;

import java.util.List;

public enum PricingPlan {
  BASIC(10),
  PRO(100);

  private final int rateLimit;

  PricingPlan(int rateLimit) {
    this.rateLimit = rateLimit;
  }

  public int getRateLimit() {
    return rateLimit;
  }

  public static PricingPlan forRoles(List<String> roles) {
    if (roles != null && roles.contains("SUPERADMIN")) {
      return PRO;
    }
    return BASIC;
  }
}
