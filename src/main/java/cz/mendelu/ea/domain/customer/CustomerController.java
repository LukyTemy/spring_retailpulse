package cz.mendelu.ea.domain.customer;

import cz.mendelu.ea.config.RateLimitingService;
import cz.mendelu.ea.utils.exceptions.NotFoundException;
import cz.mendelu.ea.utils.exceptions.RateLimitException;
import cz.mendelu.ea.utils.response.ArrayResponse;
import cz.mendelu.ea.utils.response.ObjectResponse;
import io.github.bucket4j.Bucket;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("customers")
@Validated
@Tag(name = "Customers", description = "CRUD operations for customers")
public class CustomerController {

  private final CustomerService customerService;
  private final CustomerMapper customerMapper;
  private final RateLimitingService rateLimitingService;

  public CustomerController(
      CustomerService customerService,
      CustomerMapper customerMapper,
      RateLimitingService rateLimitingService) {
    this.customerService = customerService;
    this.customerMapper = customerMapper;
    this.rateLimitingService = rateLimitingService;
  }

  @GetMapping(value = "", produces = "application/json")
  @Operation(summary = "List customers")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "Customers listed")})
  public ArrayResponse<CustomerResponse> getCustomers(
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(required = false) String search,
      @RequestParam(defaultValue = "customerId") String sort,
      @RequestParam(defaultValue = "asc") String direction,
      @AuthenticationPrincipal Jwt jwt) {
    Bucket bucket = rateLimitingService.resolveBucket(jwt);
    if (!bucket.tryConsume(1)) {
      throw new RateLimitException();
    }

    int normalizedPage = customerService.normalizePage(page);
    return ArrayResponse.of(
        customerService.getCustomers(normalizedPage, search, sort, direction),
        customerMapper::toResponse,
        normalizedPage);
  }

  @GetMapping(value = "/{id}", produces = "application/json")
  @Operation(summary = "Get customer by id")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Customer found"),
    @ApiResponse(responseCode = "404", description = "Customer not found")
  })
  public ObjectResponse<CustomerResponse> getCustomer(
      @PathVariable String id, @AuthenticationPrincipal Jwt jwt) {
    Bucket bucket = rateLimitingService.resolveBucket(jwt);
    if (!bucket.tryConsume(1)) {
      throw new RateLimitException();
    }

    Customer customer = customerService.getCustomer(id).orElseThrow(NotFoundException::new);
    return ObjectResponse.of(customer, customerMapper::toResponse);
  }

  @PostMapping(value = "/{id}", produces = "application/json")
  @ResponseStatus(HttpStatus.CREATED)
  @Operation(summary = "Create customer")
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "Customer created"),
    @ApiResponse(responseCode = "400", description = "Validation error")
  })
  public ObjectResponse<CustomerResponse> createCustomer(
      @PathVariable String id,
      @RequestBody @Valid CustomerRequest request,
      @AuthenticationPrincipal Jwt jwt) {
    Bucket bucket = rateLimitingService.resolveBucket(jwt);
    if (!bucket.tryConsume(1)) {
      throw new RateLimitException();
    }

    Customer customer = customerMapper.toEntity(request);
    customer.setCustomerId(id);
    customerService.createCustomer(customer);
    return ObjectResponse.of(customer, customerMapper::toResponse);
  }

  @PutMapping(value = "/{id}", produces = "application/json")
  @ResponseStatus(HttpStatus.ACCEPTED)
  @Operation(summary = "Update customer")
  @ApiResponses({
    @ApiResponse(responseCode = "202", description = "Customer updated"),
    @ApiResponse(responseCode = "400", description = "Validation error"),
    @ApiResponse(responseCode = "404", description = "Customer not found")
  })
  public ObjectResponse<CustomerResponse> updateCustomer(
      @PathVariable String id,
      @RequestBody @Valid CustomerRequest request,
      @AuthenticationPrincipal Jwt jwt) {
    Bucket bucket = rateLimitingService.resolveBucket(jwt);
    if (!bucket.tryConsume(1)) {
      throw new RateLimitException();
    }

    Customer customer = customerService.getCustomer(id).orElseThrow(NotFoundException::new);
    customerMapper.updateEntityFromRequest(request, customer);
    customerService.updateCustomer(id, customer);
    return ObjectResponse.of(customer, customerMapper::toResponse);
  }

  @DeleteMapping(value = "/{id}", produces = "application/json")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(summary = "Delete customer")
  @ApiResponses({
    @ApiResponse(responseCode = "204", description = "Customer deleted"),
    @ApiResponse(responseCode = "404", description = "Customer not found")
  })
  public void deleteCustomer(@PathVariable String id, @AuthenticationPrincipal Jwt jwt) {
    Bucket bucket = rateLimitingService.resolveBucket(jwt);
    if (!bucket.tryConsume(1)) {
      throw new RateLimitException();
    }

    customerService.deleteCustomer(id);
  }
}
