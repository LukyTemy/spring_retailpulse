package cz.mendelu.ea.domain.customer;

import cz.mendelu.ea.utils.response.ArrayResponse;
import cz.mendelu.ea.utils.response.ObjectResponse;
import cz.mendelu.ea.utils.exceptions.NotFoundException;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("customers")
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
}