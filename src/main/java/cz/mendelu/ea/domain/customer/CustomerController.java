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

  public CustomerController(CustomerService customerService) {
    this.customerService = customerService;
  }

  @GetMapping(value = "", produces = "application/json")
  public ArrayResponse<CustomerResponse> getCustomers() {
    return ArrayResponse.of(customerService.getAllCustomers(), CustomerResponse::new);
  }

  @GetMapping(value = "/{id}", produces = "application/json")
  public ObjectResponse<CustomerResponse> getCustomer(@PathVariable String id) {
    Customer customer = customerService.getCustomer(id).orElseThrow(NotFoundException::new);
    return ObjectResponse.of(customer, CustomerResponse::new);
  }

  @PostMapping(value = "/{id}", produces = "application/json")
  @ResponseStatus(HttpStatus.CREATED)
  public ObjectResponse<CustomerResponse> createCustomer(
      @PathVariable String id, @RequestBody @Valid CustomerRequest request) {
    Customer customer = new Customer();
    customer.setCustomerId(id);
    request.toCustomer(customer);
    customerService.createCustomer(customer);
    return ObjectResponse.of(customer, CustomerResponse::new);
  }

  @PutMapping(value = "/{id}", produces = "application/json")
  @ResponseStatus(HttpStatus.ACCEPTED)
  public ObjectResponse<CustomerResponse> updateCustomer(
      @PathVariable String id, @RequestBody @Valid CustomerRequest request) {
    Customer customer = customerService.getCustomer(id).orElseThrow(NotFoundException::new);
    request.toCustomer(customer);
    customerService.updateCustomer(id, customer);
    return ObjectResponse.of(customer, CustomerResponse::new);
  }

  @DeleteMapping(value = "/{id}", produces = "application/json")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteCustomer(@PathVariable String id) {
    customerService.deleteCustomer(id);
  }
}
