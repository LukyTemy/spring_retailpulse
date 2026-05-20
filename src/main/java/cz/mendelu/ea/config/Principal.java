package cz.mendelu.ea.config;

import java.util.ArrayList;
import java.util.List;

public class Principal {

  private final String username;

  private final String name;

  private final String email;

  private final List<String> roles;

  private final PricingPlan pricingPlan;

  public Principal(
      String username, String name, String email, List<String> roles, PricingPlan pricingPlan) {
    this.username = username;
    this.name = name;
    this.email = email;
    this.roles = roles == null ? new ArrayList<>() : roles;
    this.pricingPlan = pricingPlan;
  }

  public String getUsername() {
    return username;
  }

  public String getName() {
    return name;
  }

  public String getEmail() {
    return email;
  }

  public List<String> getRoles() {
    return roles;
  }

  public PricingPlan getPricingPlan() {
    return pricingPlan;
  }
}
