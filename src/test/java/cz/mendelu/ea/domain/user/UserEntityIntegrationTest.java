package cz.mendelu.ea.domain.user;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

@ActiveProfiles("test")
@SpringBootTest
@Transactional
@Sql("/test-data/cleanup.sql")
@Sql("/test-data/base-data.sql")
class UserEntityIntegrationTest {

  @Autowired private EntityManager entityManager;

  @Test
  void testPersistAndLoadUserEntity() {
    User user = new User("api-user", "api-user@example.com", "hash123", "OFFICER");
    user.setKeycloakId("kc-123");

    entityManager.persist(user);
    entityManager.flush();
    entityManager.clear();

    List<User> users =
        entityManager
            .createQuery("select u from User u where u.username = :username", User.class)
            .setParameter("username", "api-user")
            .getResultList();

    assertThat(users).hasSize(1);
    assertThat(users.get(0).getEmail()).isEqualTo("api-user@example.com");
    assertThat(users.get(0).getRole()).isEqualTo("OFFICER");
    assertThat(users.get(0).getKeycloakId()).isEqualTo("kc-123");
  }
}
