package cz.mendelu.ea.domain.user;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserResponse {

  @NotNull private Long id;
  private String keycloakId;
  @NotNull private String username;
  @NotNull private String email;
  @NotNull private String role;

  public UserResponse(User user) {
    this.id = user.getId();
    this.keycloakId = user.getKeycloakId();
    this.username = user.getUsername();
    this.email = user.getEmail();
    this.role = user.getRole();
  }
}
