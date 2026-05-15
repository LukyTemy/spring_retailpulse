package cz.mendelu.ea.domain.customer;

import cz.mendelu.ea.utils.pagination.Pagination;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {

  private final CustomerRepository repository;

  public CustomerService(CustomerRepository repository) {
    this.repository = repository;
  }

  public List<Customer> getAllCustomers() {
    List<Customer> customers = new ArrayList<>();
    repository.findAll().forEach(customers::add);
    return customers;
  }

  public List<Customer> getCustomers(int page) {
    return Pagination.page(getAllCustomers(), page);
  }

  public int normalizePage(int page) {
    return Pagination.normalizePage(page);
  }

  public Optional<Customer> getCustomer(String id) {
    return repository.findById(id);
  }

  public Customer createCustomer(Customer customer) {
    return repository.save(customer);
  }

  public Customer updateCustomer(String id, Customer customer) {
    customer.setCustomerId(id);
    return repository.save(customer);
  }

  public void deleteCustomer(String id) {
    repository.deleteById(id);
  }
}
