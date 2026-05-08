package cz.mendelu.ea.domain.user;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class UserMapperTest {

  private final UserMapper mapper = Mappers.getMapper(UserMapper.class);

  @Test
  void toEntityMapsRequestAndIgnoresId() {
    UserRequest request =
        new UserRequest("kc-1", "john", "john@example.com", "hash-123", "OFFICER");

    User user = mapper.toEntity(request);

    assertThat(user.getId()).isNull();
    assertThat(user.getKeycloakId()).isEqualTo("kc-1");
    assertThat(user.getUsername()).isEqualTo("john");
    assertThat(user.getEmail()).isEqualTo("john@example.com");
    assertThat(user.getPasswordHash()).isEqualTo("hash-123");
    assertThat(user.getRole()).isEqualTo("OFFICER");
  }

  @Test
  void updateEntityFromRequestPreservesId() {
    User user = new User("a", "a@a.com", "old", "OFFICER");
    user.setId(7L);

    UserRequest request =
        new UserRequest("kc-2", "anna", "anna@example.com", "new-hash", "SUPERADMIN");
    mapper.updateEntityFromRequest(request, user);

    assertThat(user.getId()).isEqualTo(7L);
    assertThat(user.getKeycloakId()).isEqualTo("kc-2");
    assertThat(user.getUsername()).isEqualTo("anna");
    assertThat(user.getEmail()).isEqualTo("anna@example.com");
    assertThat(user.getPasswordHash()).isEqualTo("new-hash");
    assertThat(user.getRole()).isEqualTo("SUPERADMIN");
  }

  @Test
  void toResponseMapsEntity() {
    User user = new User("lucy", "lucy@example.com", "hash", "OFFICER");
    user.setId(11L);
    user.setKeycloakId("kc-11");

    UserResponse response = mapper.toResponse(user);

    assertThat(response.getId()).isEqualTo(11L);
    assertThat(response.getKeycloakId()).isEqualTo("kc-11");
    assertThat(response.getUsername()).isEqualTo("lucy");
    assertThat(response.getEmail()).isEqualTo("lucy@example.com");
    assertThat(response.getRole()).isEqualTo("OFFICER");
  }
}
