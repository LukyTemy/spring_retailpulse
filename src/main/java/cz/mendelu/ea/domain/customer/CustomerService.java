package cz.mendelu.ea.domain.customer;

import cz.mendelu.ea.utils.pagination.Pagination;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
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

  @Cacheable(value = "customers", key = "#page")
  public List<Customer> getCustomers(int page) {
    return Pagination.page(getAllCustomers(), page);
  }

  public int normalizePage(int page) {
    return Pagination.normalizePage(page);
  }

  @Cacheable(value = "customer", key = "#id")
  public Optional<Customer> getCustomer(String id) {
    return repository.findById(id);
  }

  @CacheEvict(value = {"customers", "customer", "analytics"}, allEntries = true)
  public Customer createCustomer(Customer customer) {
    return repository.save(customer);
  }

  @CacheEvict(value = {"customers", "customer", "analytics"}, allEntries = true)
  public Customer updateCustomer(String id, Customer customer) {
    customer.setCustomerId(id);
    return repository.save(customer);
  }

  @CacheEvict(value = {"customers", "customer", "analytics"}, allEntries = true)
  public void deleteCustomer(String id) {
    repository.deleteById(id);
  }
}
