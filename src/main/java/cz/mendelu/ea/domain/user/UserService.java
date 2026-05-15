package cz.mendelu.ea.domain.user;

import cz.mendelu.ea.utils.pagination.Pagination;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class UserService {

  private final UserRepository repository;

  public UserService(UserRepository repository) {
    this.repository = repository;
  }

  public List<User> getAllUsers() {
    List<User> users = new ArrayList<>();
    repository.findAll().forEach(users::add);
    return users;
  }

  public List<User> getUsers(int page) {
    return Pagination.page(getAllUsers(), page);
  }

  public int normalizePage(int page) {
    return Pagination.normalizePage(page);
  }

  public Optional<User> getUser(Long id) {
    return repository.findById(id);
  }

  public User createUser(User user) {
    return repository.save(user);
  }

  public User updateUser(Long id, User user) {
    user.setId(id);
    return repository.save(user);
  }

  public void deleteUser(Long id) {
    repository.deleteById(id);
  }
}
