package cz.mendelu.ea.config;

import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class Principal {

  String username;

  String name;

  String email;

  List<String> roles = new ArrayList<>();

  PricingPlan pricingPlan;
}
