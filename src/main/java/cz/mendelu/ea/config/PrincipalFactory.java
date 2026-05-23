package cz.mendelu.ea.config;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service
public class PrincipalFactory {

  @Value("${keycloak.client-id}")
  private String clientId;

  public Principal of(Jwt jwt) {
    if (jwt == null) {
      return null;
    }
    List<String> roles = extractRoles(jwt);

    return new Principal(
        jwt.getClaim("preferred_username"),
        jwt.getClaim("name"),
        jwt.getClaim("email"),
        roles,
        PricingPlan.forRoles(roles));
  }

  @SuppressWarnings("unchecked")
  private List<String> extractRoles(Jwt jwt) {
    List<String> roles = List.of();
    Map<String, Object> resourceAccess = jwt.getClaim("resource_access");
    if (resourceAccess != null && resourceAccess.containsKey(clientId)) {
      Map<String, Object> clientAccess = (Map<String, Object>) resourceAccess.get(clientId);
      if (clientAccess != null && clientAccess.containsKey("roles")) {
        roles = (List<String>) clientAccess.get("roles");
      }
    }
    return roles;
  }
}
