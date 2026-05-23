package cz.mendelu.ea.domain.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "Payload to create or update a user")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserRequest {

  @Schema(description = "Optional Keycloak id")
  private String keycloakId;

  @Schema(description = "Username", required = true)
  @NotNull
  private String username;

  @Schema(description = "User email", required = true)
  @NotNull
  private String email;

  @Schema(description = "Password hash", required = true)
  @NotNull
  private String passwordHash;

  @Schema(description = "Role assigned to user", required = true)
  @NotNull
  private String role;
}
