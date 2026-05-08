package cz.mendelu.ea.domain.user;

import cz.mendelu.ea.utils.exceptions.NotFoundException;
import cz.mendelu.ea.utils.response.ArrayResponse;
import cz.mendelu.ea.utils.response.ObjectResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("users")
@Validated
public class UserController {

  private final UserService userService;
  private final UserMapper userMapper;

  public UserController(UserService userService, UserMapper userMapper) {
    this.userService = userService;
    this.userMapper = userMapper;
  }

  @GetMapping(value = "", produces = "application/json")
  public ArrayResponse<UserResponse> getUsers() {
    return ArrayResponse.of(userService.getAllUsers(), userMapper::toResponse);
  }

  @GetMapping(value = "/{id}", produces = "application/json")
  public ObjectResponse<UserResponse> getUser(@PathVariable Long id) {
    User user = userService.getUser(id).orElseThrow(NotFoundException::new);
    return ObjectResponse.of(user, userMapper::toResponse);
  }

  @PostMapping(value = "", produces = "application/json")
  @ResponseStatus(HttpStatus.CREATED)
  public ObjectResponse<UserResponse> createUser(@RequestBody @Valid UserRequest request) {
    User user = userMapper.toEntity(request);
    userService.createUser(user);
    return ObjectResponse.of(user, userMapper::toResponse);
  }

  @PutMapping(value = "/{id}", produces = "application/json")
  @ResponseStatus(HttpStatus.ACCEPTED)
  public ObjectResponse<UserResponse> updateUser(
      @PathVariable Long id, @RequestBody @Valid UserRequest request) {
    User user = userService.getUser(id).orElseThrow(NotFoundException::new);
    userMapper.updateEntityFromRequest(request, user);
    userService.updateUser(id, user);
    return ObjectResponse.of(user, userMapper::toResponse);
  }

  @DeleteMapping(value = "/{id}", produces = "application/json")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteUser(@PathVariable Long id) {
    userService.deleteUser(id);
  }
}
