package cz.mendelu.ea.domain.customer;

import cz.mendelu.ea.utils.exceptions.NotFoundException;
import cz.mendelu.ea.utils.response.ArrayResponse;
import cz.mendelu.ea.utils.response.ObjectResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("customers")
@Validated
public class CustomerController {

  private final CustomerService customerService;
  private final CustomerMapper customerMapper;

  public CustomerController(CustomerService customerService, CustomerMapper customerMapper) {
    this.customerService = customerService;
    this.customerMapper = customerMapper;
  }

  @GetMapping(value = "", produces = "application/json")
  public ArrayResponse<CustomerResponse> getCustomers() {
    return ArrayResponse.of(customerService.getAllCustomers(), customerMapper::toResponse);
  }

  @GetMapping(value = "/{id}", produces = "application/json")
  public ObjectResponse<CustomerResponse> getCustomer(@PathVariable String id) {
    Customer customer = customerService.getCustomer(id).orElseThrow(NotFoundException::new);
    return ObjectResponse.of(customer, customerMapper::toResponse);
  }

  @PostMapping(value = "/{id}", produces = "application/json")
  @ResponseStatus(HttpStatus.CREATED)
  public ObjectResponse<CustomerResponse> createCustomer(
      @PathVariable String id, @RequestBody @Valid CustomerRequest request) {
    Customer customer = customerMapper.toEntity(request);
    customer.setCustomerId(id);
    customerService.createCustomer(customer);
    return ObjectResponse.of(customer, customerMapper::toResponse);
  }

  @PutMapping(value = "/{id}", produces = "application/json")
  @ResponseStatus(HttpStatus.ACCEPTED)
  public ObjectResponse<CustomerResponse> updateCustomer(
      @PathVariable String id, @RequestBody @Valid CustomerRequest request) {
    Customer customer = customerService.getCustomer(id).orElseThrow(NotFoundException::new);
    customerMapper.updateEntityFromRequest(request, customer);
    customerService.updateCustomer(id, customer);
    return ObjectResponse.of(customer, customerMapper::toResponse);
  }

  @DeleteMapping(value = "/{id}", produces = "application/json")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteCustomer(@PathVariable String id) {
    customerService.deleteCustomer(id);
  }
}
