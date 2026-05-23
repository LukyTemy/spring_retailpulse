package cz.mendelu.ea.domain.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "User response")
public class UserResponse {

  @Schema(description = "Internal user id", required = true)
  @NotNull
  private Long id;

  @Schema(description = "Keycloak id (optional)")
  private String keycloakId;

  @Schema(description = "Username", required = true)
  @NotNull
  private String username;

  @Schema(description = "User email", required = true)
  @NotNull
  private String email;

  @Schema(description = "User role", required = true)
  @NotNull
  private String role;
}
