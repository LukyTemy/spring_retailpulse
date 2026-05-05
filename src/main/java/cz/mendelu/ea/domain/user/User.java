package cz.mendelu.ea.domain.user;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
public class User {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "user_id")
  private Long id;

  @Column(name = "keycloak_id", unique = true)
  private String keycloakId;

  @NotEmpty
  @Column(unique = true)
  private String username;

  @NotEmpty
  @Column(unique = true)
  private String email;

  @NotEmpty
  @Column(name = "password_hash")
  private String passwordHash;

  @NotEmpty private String role;

  public User(String username, String email, String passwordHash, String role) {
    this.username = username;
    this.email = email;
    this.passwordHash = passwordHash;
    this.role = role;
  }
}
