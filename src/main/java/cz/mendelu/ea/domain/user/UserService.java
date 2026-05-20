package cz.mendelu.ea.domain.user;

import cz.mendelu.ea.utils.exceptions.NotFoundException;
import cz.mendelu.ea.utils.pagination.Pagination;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class UserService {

  private static final String SORT_USERNAME = "username";
  private static final String SORT_EMAIL = "email";
  private static final String SORT_ROLE = "role";
  private static final String DIRECTION_DESC = "desc";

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
    if (search == null || search.isBlank()) {
      return true;
    }

    String normalizedSearch = search.trim().toLowerCase(Locale.ROOT);
    return contains(user.getId(), normalizedSearch)
        || contains(user.getUsername(), normalizedSearch)
        || contains(user.getEmail(), normalizedSearch)
        || contains(user.getRole(), normalizedSearch)
        || contains(user.getKeycloakId(), normalizedSearch);
  }

  private boolean contains(Object value, String search) {
    return value != null && value.toString().toLowerCase(Locale.ROOT).contains(search);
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

    return DIRECTION_DESC.equalsIgnoreCase(direction) ? comparator.reversed() : comparator;
  }

  private Comparator<String> stringComparator() {
    return Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER);
  }

  private Comparator<Long> longComparator() {
    return Comparator.nullsLast(Comparator.naturalOrder());
  }
}
