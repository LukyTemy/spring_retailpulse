package cz.mendelu.ea.domain.user;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserRequest {

  private String keycloakId;
  @NotNull private String username;
  @NotNull private String email;
  @NotNull private String passwordHash;
  @NotNull private String role;

  public void toUser(User user) {
    user.setKeycloakId(keycloakId);
    user.setUsername(username);
    user.setEmail(email);
    user.setPasswordHash(passwordHash);
    user.setRole(role);
  }
}
