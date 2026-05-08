package cz.mendelu.ea.domain.user;

import java.util.Optional;
import org.springframework.data.repository.CrudRepository;

public interface UserRepository extends CrudRepository<User, Long> {

  Optional<User> findByUsername(String username);

  Optional<User> findByEmail(String email);

  Optional<User> findByKeycloakId(String keycloakId);

  Iterable<User> findByRole(String role);

  boolean existsByUsername(String username);

  boolean existsByEmail(String email);
}
