package cz.mendelu.ea.domain.user;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

  @NotNull private Long id;
  private String keycloakId;
  @NotNull private String username;
  @NotNull private String email;
  @NotNull private String role;
}
