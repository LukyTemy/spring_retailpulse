package cz.mendelu.ea.domain.account;

import cz.mendelu.ea.config.RateLimitingService;
import cz.mendelu.ea.domain.user.UserService;
import cz.mendelu.ea.utils.exceptions.NotFoundException;
import cz.mendelu.ea.utils.exceptions.RateLimitException;
import cz.mendelu.ea.utils.response.ArrayResponse;
import cz.mendelu.ea.utils.response.ObjectResponse;
import io.github.bucket4j.Bucket;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("accounts")
@Validated
public class AccountController {

    private final AccountService accountService;

    private final UserService userService;

    private float performanceProblems = 0;

    private final RateLimitingService rateLimitingService;

    @Autowired
    public AccountController(AccountService accountService, UserService userService, RateLimitingService rateLimitingService) {
        this.accountService = accountService;
        this.userService = userService;
        this.rateLimitingService = rateLimitingService;
    }

    @GetMapping(value = "", produces = "application/json")
    @Valid
    @Cacheable("accounts")
    public ArrayResponse<AccountResponse> getAccounts() {
        // Simulating increasing performance problems
//        for (int i = 0; i < Math.pow(performanceProblems, 7); i++) new Object();
//        performanceProblems += 0.01f;

        // Simulating stable performance problems
//        for (int i = 0; i < 3000000; i++) new Object();

        return ArrayResponse.of(
                accountService.getAllAccounts(),
                AccountResponse::new
        );
    }

    @PostMapping(value = "", produces = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    @Valid
    @CacheEvict(value = "accounts", allEntries = true)
    public ObjectResponse<AccountResponse> createAccount(
            @RequestBody @Valid AccountRequest accountRequest,
            @AuthenticationPrincipal Jwt jwt
    ) {
        // Rate limiting
        Bucket bucket = rateLimitingService.resolveBucket(jwt);
        if (!bucket.tryConsume(1)) {
            throw new RateLimitException();
        }

        Account account = new Account();
        accountRequest.toAccount(account, userService);

        accountService.createAccount(account);

        return ObjectResponse.of(account, AccountResponse::new);
    }

    @GetMapping(value = "/{id}", produces = "application/json")
    @Valid
    public ObjectResponse<AccountResponse> getAccount(@PathVariable Long id) {
        Account account = accountService
                .getAccount(id)
                .orElseThrow(NotFoundException::new);
        return ObjectResponse.of(account, AccountResponse::new);
    }

    @PutMapping(value = "/{id}", produces = "application/json")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Valid
    @Transactional
    @CacheEvict(value = "accounts", allEntries = true)
    public ObjectResponse<AccountResponse> updateAccount(@PathVariable Long id, @RequestBody @Valid AccountRequest accountRequest) {
        Account account = accountService.getAccount(id)
                .orElseThrow(NotFoundException::new);
        accountRequest.toAccount(account, userService);

        accountService.updateAccount(id, account);

        return ObjectResponse.of(account, AccountResponse::new);
    }

    @DeleteMapping(value = "/{id}", produces = "application/json")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @CacheEvict(value = "accounts", allEntries = true)
    public void deleteAccount(@PathVariable Long id) {
        accountService
                .getAccount(id)
                .ifPresent(account -> {
                    // remove account from user before deleting
                    // we will refactor this in the future to use cascades
                    account.getOwner().getAccounts().remove(account);
                    userService.updateUser(account.getOwner().getId(), account.getOwner());

                    accountService.deleteAccount(id);
                });
    }

}
