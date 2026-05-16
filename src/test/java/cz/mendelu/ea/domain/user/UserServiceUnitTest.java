package cz.mendelu.ea.domain.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class UserServiceUnitTest {

  private final UserRepository repository = Mockito.mock(UserRepository.class);
  private final UserService service = new UserService(repository);

  @Test
  void getAllUsersReturnsCollectedIterable() {
    User u1 = new User("john", "john@example.com", "h1", "OFFICER");
    User u2 = new User("anna", "anna@example.com", "h2", "SUPERADMIN");
    when(repository.findAll()).thenReturn(List.of(u1, u2));

    List<User> result = service.getAllUsers();

    assertThat(result).containsExactly(u1, u2);
    verify(repository).findAll();
  }

  @Test
  void getUsersReturnsRequestedPage() {
    when(repository.findAll()).thenReturn(users(12));

    List<User> result = service.getUsers(2, null, "id", "asc");

    assertThat(result).extracting(User::getId).containsExactly(11L, 12L);
    assertThat(service.normalizePage(0)).isEqualTo(1);
    verify(repository).findAll();
  }

  @Test
  void getUsersSearchesByIdUsernameEmailRoleAndKeycloakId() {
    User u1 = user(1L, "john", "john@example.com", "OFFICER", "kc-1");
    User u2 = user(2L, "anna", "anna@example.com", "SUPERADMIN", "kc-2");
    when(repository.findAll()).thenReturn(List.of(u1, u2));

    List<User> usernameResult = service.getUsers(1, "john", "id", "asc");
    List<User> roleResult = service.getUsers(1, "super", "id", "asc");
    List<User> keycloakResult = service.getUsers(1, "kc-1", "id", "asc");

    assertThat(usernameResult).containsExactly(u1);
    assertThat(roleResult).containsExactly(u2);
    assertThat(keycloakResult).containsExactly(u1);
    verify(repository, Mockito.times(3)).findAll();
  }

  @Test
  void getUsersSortsByUsernameAscending() {
    User u1 = user(1L, "john", "john@example.com", "OFFICER", "kc-1");
    User u2 = user(2L, "anna", "anna@example.com", "SUPERADMIN", "kc-2");
    User u3 = user(3L, "zack", "zack@example.com", "OFFICER", "kc-3");
    when(repository.findAll()).thenReturn(List.of(u1, u2, u3));

    List<User> result = service.getUsers(1, null, "username", "asc");

    assertThat(result).extracting(User::getId).containsExactly(2L, 1L, 3L);
    verify(repository).findAll();
  }

  @Test
  void getUsersSortsByRoleDescending() {
    User u1 = user(1L, "john", "john@example.com", "OFFICER", "kc-1");
    User u2 = user(2L, "anna", "anna@example.com", "SUPERADMIN", "kc-2");
    when(repository.findAll()).thenReturn(List.of(u1, u2));

    List<User> result = service.getUsers(1, null, "role", "desc");

    assertThat(result).extracting(User::getId).containsExactly(2L, 1L);
    verify(repository).findAll();
  }

  @Test
  void getUserDelegatesToRepository() {
    User user = new User("john", "john@example.com", "h1", "OFFICER");
    user.setId(7L);
    when(repository.findById(7L)).thenReturn(Optional.of(user));

    Optional<User> result = service.getUser(7L);

    assertThat(result).contains(user);
    verify(repository).findById(7L);
  }

  @Test
  void createUserSavesEntity() {
    User user = new User("john", "john@example.com", "h1", "OFFICER");
    when(repository.save(user)).thenReturn(user);

    User result = service.createUser(user);

    assertThat(result).isSameAs(user);
    verify(repository).save(user);
  }

  @Test
  void updateUserSetsIdAndSavesEntity() {
    User user = new User("john", "john@example.com", "h1", "OFFICER");
    when(repository.save(user)).thenReturn(user);

    User result = service.updateUser(11L, user);

    assertThat(result.getId()).isEqualTo(11L);
    verify(repository).save(user);
  }

  @Test
  void deleteUserDelegatesToRepository() {
    when(repository.existsById(77L)).thenReturn(true);

    service.deleteUser(77L);

    verify(repository).deleteById(77L);
  }

  private List<User> users(int count) {
    return java.util.stream.IntStream.rangeClosed(1, count)
        .mapToObj(
            number -> {
              User user =
                  new User("user" + number, "user" + number + "@example.com", "h", "OFFICER");
              user.setId((long) number);
              return user;
            })
        .toList();
  }

  private User user(Long id, String username, String email, String role, String keycloakId) {
    User user = new User(username, email, "h", role);
    user.setId(id);
    user.setKeycloakId(keycloakId);
    return user;
  }
}
