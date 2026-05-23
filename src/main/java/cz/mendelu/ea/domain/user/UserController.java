package cz.mendelu.ea.domain.user;

import cz.mendelu.ea.config.RateLimitingService;
import cz.mendelu.ea.utils.exceptions.NotFoundException;
import cz.mendelu.ea.utils.exceptions.RateLimitException;
import cz.mendelu.ea.utils.response.ArrayResponse;
import cz.mendelu.ea.utils.response.ObjectResponse;
import io.github.bucket4j.Bucket;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("users")
@Validated
@Tag(name = "Users", description = "CRUD operations for users")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

  private final UserService userService;
  private final UserMapper userMapper;
  private final RateLimitingService rateLimitingService;

  public UserController(
      UserService userService, UserMapper userMapper, RateLimitingService rateLimitingService) {
    this.userService = userService;
    this.userMapper = userMapper;
    this.rateLimitingService = rateLimitingService;
  }

  @GetMapping(value = "", produces = "application/json")
  @Operation(summary = "List users")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Users listed",
        content =
            @Content(array = @ArraySchema(schema = @Schema(implementation = UserResponse.class))))
  })
  public ArrayResponse<UserResponse> getUsers(
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(required = false) String search,
      @RequestParam(defaultValue = "id") String sort,
      @RequestParam(defaultValue = "asc") String direction,
      @AuthenticationPrincipal Jwt jwt) {
    ensureAllowed(jwt);

    int normalizedPage = userService.normalizePage(page);
    return ArrayResponse.of(
        userService.getUsers(normalizedPage, search, sort, direction),
        userMapper::toResponse,
        normalizedPage);
  }

  @GetMapping(value = "/{id}", produces = "application/json")
  @Operation(summary = "Get user by id")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "User found",
        content = @Content(schema = @Schema(implementation = UserResponse.class))),
    @ApiResponse(
        responseCode = "404",
        description = "User not found",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class))),
    @ApiResponse(
        responseCode = "429",
        description = "Rate limit exceeded",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class)))
  })
  public ObjectResponse<UserResponse> getUser(
      @PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
    ensureAllowed(jwt);
    User user = userService.getUser(id).orElseThrow(NotFoundException::new);
    return ObjectResponse.of(user, userMapper::toResponse);
  }

  @PostMapping(value = "", produces = "application/json")
  @ResponseStatus(HttpStatus.CREATED)
  @Operation(summary = "Create user")
  @ApiResponses({
    @ApiResponse(
        responseCode = "201",
        description = "User created",
        content = @Content(schema = @Schema(implementation = UserResponse.class))),
    @ApiResponse(
        responseCode = "400",
        description = "Validation error",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class))),
    @ApiResponse(
        responseCode = "401",
        description = "Unauthorized",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class))),
    @ApiResponse(
        responseCode = "403",
        description = "Forbidden",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class))),
    @ApiResponse(
        responseCode = "429",
        description = "Rate limit exceeded",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class)))
  })
  @io.swagger.v3.oas.annotations.parameters.RequestBody(
      description = "User create payload",
      required = true,
      content = @Content(schema = @Schema(implementation = UserRequest.class)))
  public ObjectResponse<UserResponse> createUser(
      @RequestBody @Valid UserRequest request, @AuthenticationPrincipal Jwt jwt) {
    ensureAllowed(jwt);
    User user = userMapper.toEntity(request);
    userService.createUser(user);
    return ObjectResponse.of(user, userMapper::toResponse);
  }

  @PutMapping(value = "/{id}", produces = "application/json")
  @ResponseStatus(HttpStatus.ACCEPTED)
  @Operation(summary = "Update user")
  @ApiResponses({
    @ApiResponse(
        responseCode = "202",
        description = "User updated",
        content = @Content(schema = @Schema(implementation = UserResponse.class))),
    @ApiResponse(
        responseCode = "400",
        description = "Validation error",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class))),
    @ApiResponse(
        responseCode = "401",
        description = "Unauthorized",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class))),
    @ApiResponse(
        responseCode = "403",
        description = "Forbidden",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class))),
    @ApiResponse(
        responseCode = "404",
        description = "User not found",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class))),
    @ApiResponse(
        responseCode = "429",
        description = "Rate limit exceeded",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class)))
  })
  @io.swagger.v3.oas.annotations.parameters.RequestBody(
      description = "User update payload",
      required = true,
      content = @Content(schema = @Schema(implementation = UserRequest.class)))
  public ObjectResponse<UserResponse> updateUser(
      @PathVariable Long id,
      @RequestBody @Valid UserRequest request,
      @AuthenticationPrincipal Jwt jwt) {
    ensureAllowed(jwt);
    return performUpdate(id, request);
  }

  @DeleteMapping(value = "/{id}", produces = "application/json")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(summary = "Delete user")
  @ApiResponses({
    @ApiResponse(responseCode = "204", description = "User deleted"),
    @ApiResponse(
        responseCode = "401",
        description = "Unauthorized",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class))),
    @ApiResponse(
        responseCode = "403",
        description = "Forbidden",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class))),
    @ApiResponse(
        responseCode = "404",
        description = "User not found",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class))),
    @ApiResponse(
        responseCode = "429",
        description = "Rate limit exceeded",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class)))
  })
  public void deleteUser(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
    ensureAllowed(jwt);
    userService.deleteUser(id);
  }

  private ObjectResponse<UserResponse> performUpdate(Long id, UserRequest request) {
    User user = userService.getUser(id).orElseThrow(NotFoundException::new);
    userMapper.updateEntityFromRequest(request, user);
    userService.updateUser(id, user);
    return ObjectResponse.of(user, userMapper::toResponse);
  }

  private void ensureAllowed(Jwt jwt, String targetUsername) {
    if (jwt == null) throw new AccessDeniedException("Unauthorized");
    String username = jwt.getClaim("preferred_username");
    if (username != null && username.equals(targetUsername)) return;
    if (hasAdminRole(jwt)) return;
    throw new AccessDeniedException("Forbidden");
  }

  private boolean hasAdminRole(Jwt jwt) {
    @SuppressWarnings("unchecked")
    java.util.Map<String, Object> realmAccess = jwt.getClaim("realm_access");
    if (realmAccess == null || !realmAccess.containsKey("roles")) return false;
    @SuppressWarnings("unchecked")
    java.util.List<String> roles = (java.util.List<String>) realmAccess.get("roles");
    return roles.contains("SUPERADMIN") || roles.contains("ADMIN");
  }

  private void ensureAllowed(Jwt jwt) {
    Bucket bucket = rateLimitingService.resolveBucket(jwt);
    if (!bucket.tryConsume(1)) {
      throw new RateLimitException();
    }
  }
}
