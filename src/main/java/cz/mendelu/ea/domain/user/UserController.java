package cz.mendelu.ea.domain.user;

import cz.mendelu.ea.config.Principal;
import cz.mendelu.ea.config.PrincipalFactory;
import cz.mendelu.ea.domain.account.AccountService;
import cz.mendelu.ea.utils.exceptions.NotFoundException;
import cz.mendelu.ea.utils.response.ArrayResponse;
import cz.mendelu.ea.utils.response.ObjectResponse;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("users")
@Validated
@Tag(
        name = "Users",
        description = "Management of account users. Only users with *superadmin* role can access this endpoint. " +
                "[Setup roles](http://localhost:8091/admin/master/console/#/EA/users) in Keycloak."
)
public class UserController {

    private final UserService userService;

    private AccountService accountService;

    private final PrincipalFactory principalFactory;

    @Autowired
    public UserController(UserService userService, AccountService accountService, PrincipalFactory principalFactory) {
        this.userService = userService;
        this.accountService = accountService;
        this.principalFactory = principalFactory;
    }

    @GetMapping(value = "", produces = "application/json")
    @Operation(
            summary = "Get all users",
            description = "Get all users in the system."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of users")
    })
    @Valid
    public ArrayResponse<UserResponse> getUsers() {
//        List<UserResponse> userResponses = userService
//                .getAllUsers()
//                .stream()
//                .map(UserResponse::new)
//                .toList();
//        return new ArrayResponse<>(userResponses);

        return ArrayResponse.of(
                userService.getAllUsers(),
                UserResponse::new
        );
    }

    @GetMapping(value = "/{id}", produces = "application/json")
    @Operation(
            summary = "Get user by ID",
            description = "Get user by ID."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User found"),
            @ApiResponse(responseCode = "404", description = "User not found", content = @Content(schema = @Schema(hidden = true)))
    })
    @Valid
    public ObjectResponse<UserResponse> getUserById(@PathVariable Long id) {
        User user = userService
                .getUserById(id)
                .orElseThrow(NotFoundException::new);
        return ObjectResponse.of(user, UserResponse::new);
    }

    @PostMapping(value = "", produces = "application/json")
    @Operation(
            summary = "Create user",
            description = "Create user."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User created"),
    })
    @ResponseStatus(HttpStatus.CREATED)
    @Valid
    public ObjectResponse<UserResponse> createUser(
            @RequestBody @Valid UserRequest userRequest,
            @AuthenticationPrincipal Jwt jwt
    ) {
        // Obtain the current logged-in user
        Principal principal = principalFactory.of(jwt);
        System.out.println("Current user: "
                        + principal.getUsername() + ", "
                        + principal.getName() + ", "
                        + principal.getEmail() + ", "
                        + "with roles: "
                        + principal.getRoles()
        );

        User user = new User();
        userRequest.toUser(user, accountService);

        userService.createUser(user);

        return ObjectResponse.of(user, UserResponse::new);
    }

    @DeleteMapping(value = "/{id}", produces = "application/json")
    @Operation(
            summary = "Delete user by ID",
            description = "Delete user by ID."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "User deleted"),
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
    }

}
