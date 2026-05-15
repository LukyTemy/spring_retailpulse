package cz.mendelu.ea.domain.user;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

@ActiveProfiles("test")
@SpringBootTest
@Sql("/test-data/cleanup.sql")
@Sql("/test-data/base-data.sql")
class UserRepositoryIntegrationTest {

  @Autowired private UserRepository userRepository;

  @Test
  void testFindByUsername() {
    var result = userRepository.findByUsername("admin-test");

    assertThat(result).isPresent();
    assertThat(result.get().getRole()).isEqualTo("SUPERADMIN");
  }

  @Test
  void testFindByUsername_NotFound() {
    assertThat(userRepository.findByUsername("unknown")).isEmpty();
  }

  @Test
  void testFindByEmail() {
    var result = userRepository.findByEmail("admin-test@example.com");

    assertThat(result).isPresent();
    assertThat(result.get().getUsername()).isEqualTo("admin-test");
  }

  @Test
  void testFindByEmail_NotFound() {
    assertThat(userRepository.findByEmail("nobody@example.com")).isEmpty();
  }

  @Test
  void testFindByRole() {
    List<User> superAdmins = new ArrayList<>();
    userRepository.findByRole("SUPERADMIN").forEach(superAdmins::add);

    assertThat(superAdmins).hasSize(1);
    assertThat(superAdmins.get(0).getUsername()).isEqualTo("admin-test");
  }

  @Test
  void testFindByRole_Officers() {
    List<User> officers = new ArrayList<>();
    userRepository.findByRole("OFFICER").forEach(officers::add);

    assertThat(officers).hasSize(1);
    assertThat(officers.get(0).getUsername()).isEqualTo("officer-test");
  }

  @Test
  void testExistsByUsername() {
    assertThat(userRepository.existsByUsername("admin-test")).isTrue();
    assertThat(userRepository.existsByUsername("unknown")).isFalse();
  }

  @Test
  void testExistsByEmail() {
    assertThat(userRepository.existsByEmail("admin-test@example.com")).isTrue();
    assertThat(userRepository.existsByEmail("nobody@example.com")).isFalse();
  }

  @Test
  void testFindByKeycloakId_NotFound() {
    assertThat(userRepository.findByKeycloakId("nonexistent-kc-id")).isEmpty();
  }

  @Test
  void testCountUsers() {
    assertThat(userRepository.count()).isEqualTo(2);
  }
}
