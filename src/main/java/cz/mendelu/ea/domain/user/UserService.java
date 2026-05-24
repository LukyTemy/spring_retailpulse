package cz.mendelu.ea.domain.user;

import cz.mendelu.ea.utils.exceptions.NotFoundException;
import cz.mendelu.ea.utils.pagination.Pagination;
import cz.mendelu.ea.utils.pagination.QueryUtils;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class UserService {

  private static final String SORT_USERNAME = "username";
  private static final String SORT_EMAIL = "email";
  private static final String SORT_ROLE = "role";

  private final UserRepository repository;

  public UserService(UserRepository repository) {
    this.repository = repository;
  }

  public List<User> getAllUsers() {
    List<User> users = new ArrayList<>();
    repository.findAll().forEach(users::add);
    return users;
  }

  @Cacheable(value = "users", key = "{#page, #search, #sort, #direction}")
  public List<User> getUsers(int page, String search, String sort, String direction) {
    List<User> users =
        getAllUsers().stream()
            .filter(user -> matchesSearch(user, search))
            .sorted(userComparator(sort, direction))
            .toList();

    return Pagination.page(users, page);
  }

  @Cacheable(value = "user", key = "#id")
  public Optional<User> getUser(Long id) {
    return repository.findById(id);
  }

  @CacheEvict(
      value = {"users", "user"},
      allEntries = true)
  public User createUser(User user) {
    return repository.save(user);
  }

  @CacheEvict(
      value = {"users", "user"},
      allEntries = true)
  public User updateUser(Long id, User user) {
    user.setId(id);
    return repository.save(user);
  }

  @CacheEvict(
      value = {"users", "user"},
      allEntries = true)
  public void deleteUser(Long id) {
    if (!repository.existsById(id)) throw new NotFoundException();
    repository.deleteById(id);
  }

  public int normalizePage(int page) {
    return Pagination.normalizePage(page);
  }

  private boolean matchesSearch(User user, String search) {
    return QueryUtils.matchesSearch(
        search,
        user.getId(),
        user.getUsername(),
        user.getEmail(),
        user.getRole(),
        user.getKeycloakId());
  }

  private Comparator<User> userComparator(String sort, String direction) {
    Comparator<User> comparator;
    if (SORT_USERNAME.equalsIgnoreCase(sort)) {
      comparator =
          Comparator.comparing(User::getUsername, stringComparator())
              .thenComparing(User::getId, longComparator());
    } else if (SORT_EMAIL.equalsIgnoreCase(sort)) {
      comparator =
          Comparator.comparing(User::getEmail, stringComparator())
              .thenComparing(User::getId, longComparator());
    } else if (SORT_ROLE.equalsIgnoreCase(sort)) {
      comparator =
          Comparator.comparing(User::getRole, stringComparator())
              .thenComparing(User::getId, longComparator());
    } else {
      comparator = Comparator.comparing(User::getId, longComparator());
    }

    return QueryUtils.applyDirection(comparator, direction);
  }

  private Comparator<String> stringComparator() {
    return QueryUtils.stringComparator();
  }

  private Comparator<Long> longComparator() {
    return QueryUtils.longComparator();
  }
}
