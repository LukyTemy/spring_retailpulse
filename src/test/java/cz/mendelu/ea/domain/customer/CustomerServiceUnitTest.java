package cz.mendelu.ea.domain.customer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class CustomerServiceUnitTest {

  private final CustomerRepository repository = Mockito.mock(CustomerRepository.class);
  private final CustomerService service = new CustomerService(repository);

  @Test
  void getAllCustomersReturnsCollectedIterable() {
    Customer c1 = new Customer("C1", 30, "Female", "Central");
    Customer c2 = new Customer("C2", 45, "Male", "East");
    when(repository.findAll()).thenReturn(List.of(c1, c2));

    List<Customer> result = service.getAllCustomers();

    assertThat(result).containsExactly(c1, c2);
    verify(repository).findAll();
  }

  @Test
  void getCustomersReturnsRequestedPage() {
    when(repository.findAll()).thenReturn(customers(12));

    List<Customer> result = service.getCustomers(2, null, "customerId", "asc").items;

    assertThat(result).extracting(Customer::getCustomerId).containsExactly("C11", "C12");
    assertThat(service.normalizePage(0)).isEqualTo(1);
    verify(repository).findAll();
  }

  @Test
  void getCustomersSearchesByIdGenderRegionAndAge() {
    Customer c1 = new Customer("C1", 30, "Female", "Central");
    Customer c2 = new Customer("C2", 45, "Male", "East");
    Customer c3 = new Customer("VIP-3", 51, "Female", "West");
    when(repository.findAll()).thenReturn(List.of(c1, c2, c3));

    List<Customer> regionResult = service.getCustomers(1, "cent", "customerId", "asc").items;
    List<Customer> idResult = service.getCustomers(1, "vip", "customerId", "asc").items;
    List<Customer> ageResult = service.getCustomers(1, "45", "customerId", "asc").items;

    assertThat(regionResult).containsExactly(c1);
    assertThat(idResult).containsExactly(c3);
    assertThat(ageResult).containsExactly(c2);
    verify(repository, Mockito.times(3)).findAll();
  }

  @Test
  void getCustomersSortsByAgeDescending() {
    Customer c1 = new Customer("C1", 30, "Female", "Central");
    Customer c2 = new Customer("C2", 45, "Male", "East");
    Customer c3 = new Customer("C3", 22, "Female", "West");
    when(repository.findAll()).thenReturn(List.of(c1, c2, c3));

    List<Customer> result = service.getCustomers(1, null, "age", "desc").items;

    assertThat(result).extracting(Customer::getCustomerId).containsExactly("C2", "C1", "C3");
    verify(repository).findAll();
  }

  @Test
  void getCustomersSortsByRegionAscending() {
    Customer c1 = new Customer("C1", 30, "Female", "Central");
    Customer c2 = new Customer("C2", 45, "Male", "East");
    Customer c3 = new Customer("C3", 22, "Female", "Atlantic");
    when(repository.findAll()).thenReturn(List.of(c1, c2, c3));

    List<Customer> result = service.getCustomers(1, null, "region", "asc").items;

    assertThat(result).extracting(Customer::getCustomerId).containsExactly("C3", "C1", "C2");
    verify(repository).findAll();
  }

  @Test
  void getCustomerDelegatesToRepository() {
    Customer c1 = new Customer("C1", 30, "Female", "Central");
    when(repository.findDetailedById("C1")).thenReturn(Optional.of(c1));

    Optional<Customer> result = service.getCustomer("C1");

    assertThat(result).contains(c1);
    verify(repository).findDetailedById("C1");
  }

  @Test
  void createCustomerSavesEntity() {
    Customer customer = new Customer("C9", 22, "Female", "West");
    when(repository.save(customer)).thenReturn(customer);

    Customer result = service.createCustomer(customer);

    assertThat(result).isSameAs(customer);
    verify(repository).save(customer);
  }

  @Test
  void updateCustomerSetsIdAndSavesEntity() {
    Customer customer = new Customer("OLD", 22, "Female", "West");
    when(repository.save(customer)).thenReturn(customer);

    Customer result = service.updateCustomer("C10", customer);

    assertThat(result.getCustomerId()).isEqualTo("C10");
    verify(repository).save(customer);
  }

  @Test
  void deleteCustomerDelegatesToRepository() {
    when(repository.existsById("C11")).thenReturn(true);
    service.deleteCustomer("C11");

    verify(repository).deleteById("C11");
  }

  private List<Customer> customers(int count) {
    return java.util.stream.IntStream.rangeClosed(1, count)
        .mapToObj(number -> new Customer(String.format("C%02d", number), 30, "Female", "Central"))
        .toList();
  }
}
