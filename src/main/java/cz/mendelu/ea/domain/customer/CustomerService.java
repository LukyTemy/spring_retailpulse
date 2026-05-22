package cz.mendelu.ea.domain.customer;

import cz.mendelu.ea.utils.exceptions.NotFoundException;
import cz.mendelu.ea.utils.pagination.Pagination;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {

  private static final String SORT_AGE = "age";
  private static final String SORT_GENDER = "gender";
  private static final String SORT_REGION = "region";
  private static final String DIRECTION_DESC = "desc";

  private final CustomerRepository repository;

  public CustomerService(CustomerRepository repository) {
    this.repository = repository;
  }

  public List<Customer> getAllCustomers() {
    List<Customer> customers = new ArrayList<>();
    repository.findAll().forEach(customers::add);
    return customers;
  }

  @Cacheable(value = "customers", key = "{#page, #search, #sort, #direction}")
  public Pagination.PagedResult<Customer> getCustomers(
      int page, String search, String sort, String direction) {
    List<Customer> customers =
        getAllCustomers().stream()
            .filter(customer -> matchesSearch(customer, search))
            .sorted(customerComparator(sort, direction))
            .toList();

    return Pagination.pageWithCount(customers, page);
  }

  @Cacheable(value = "customer", key = "#id")
  public Optional<Customer> getCustomer(String id) {
    return repository.findDetailedById(id);
  }

  @CacheEvict(
      value = {"customers", "customer", "analytics"},
      allEntries = true)
  public Customer createCustomer(Customer customer) {
    return repository.save(customer);
  }

  @CacheEvict(
      value = {"customers", "customer", "analytics"},
      allEntries = true)
  public Customer updateCustomer(String id, Customer customer) {
    customer.setCustomerId(id);
    return repository.save(customer);
  }

  @CacheEvict(
      value = {"customers", "customer", "analytics"},
      allEntries = true)
  public void deleteCustomer(String id) {
    if (!repository.existsById(id)) throw new NotFoundException();
    repository.deleteById(id);
  }

  public int normalizePage(int page) {
    return Pagination.normalizePage(page);
  }

  private boolean matchesSearch(Customer customer, String search) {
    if (search == null || search.isBlank()) {
      return true;
    }

    String normalizedSearch = search.trim().toLowerCase(Locale.ROOT);
    return contains(customer.getCustomerId(), normalizedSearch)
        || contains(customer.getGender(), normalizedSearch)
        || contains(customer.getRegion(), normalizedSearch)
        || contains(customer.getAge(), normalizedSearch);
  }

  private boolean contains(Object value, String search) {
    return value != null && value.toString().toLowerCase(Locale.ROOT).contains(search);
  }

  private Comparator<Customer> customerComparator(String sort, String direction) {
    Comparator<Customer> comparator;
    if (SORT_AGE.equalsIgnoreCase(sort)) {
      comparator =
          Comparator.comparing(Customer::getAge, intComparator())
              .thenComparing(Customer::getCustomerId, stringComparator());
    } else if (SORT_GENDER.equalsIgnoreCase(sort)) {
      comparator =
          Comparator.comparing(Customer::getGender, stringComparator())
              .thenComparing(Customer::getCustomerId, stringComparator());
    } else if (SORT_REGION.equalsIgnoreCase(sort)) {
      comparator =
          Comparator.comparing(Customer::getRegion, stringComparator())
              .thenComparing(Customer::getCustomerId, stringComparator());
    } else {
      comparator = Comparator.comparing(Customer::getCustomerId, stringComparator());
    }

    return DIRECTION_DESC.equalsIgnoreCase(direction) ? comparator.reversed() : comparator;
  }

  private Comparator<String> stringComparator() {
    return Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER);
  }

  private Comparator<Integer> intComparator() {
    return Comparator.nullsLast(Comparator.naturalOrder());
  }
}
