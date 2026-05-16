package cz.mendelu.ea.domain.customer;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

@ActiveProfiles("test")
@SpringBootTest
@Sql("/test-data/cleanup.sql")
@Sql("/test-data/base-data.sql")
class CustomerRepositoryIntegrationTest {

  @Autowired private CustomerRepository customerRepository;

  @Test
  void testFindByRegion() {
    List<Customer> result = new ArrayList<>();
    customerRepository.findByRegion("Central").forEach(result::add);

    assertThat(result).hasSize(1);
    assertThat(result.get(0).getCustomerId()).isEqualTo("C1");
  }

  @Test
  void testFindByRegion_NoMatch() {
    List<Customer> result = new ArrayList<>();
    customerRepository.findByRegion("Unknown").forEach(result::add);

    assertThat(result).isEmpty();
  }

  @Test
  void testFindByAgeBetween() {
    List<Customer> result = new ArrayList<>();
    customerRepository.findByAgeBetween(25, 35).forEach(result::add);

    assertThat(result).hasSize(1);
    assertThat(result.get(0).getCustomerId()).isEqualTo("C1");
    assertThat(result.get(0).getAge()).isEqualTo(30);
  }

  @Test
  void testFindByAgeBetween_BothCustomers() {
    List<Customer> result = new ArrayList<>();
    customerRepository.findByAgeBetween(20, 50).forEach(result::add);

    assertThat(result).hasSize(2);
  }

  @Test
  void testFindByAgeBetween_NoMatch() {
    List<Customer> result = new ArrayList<>();
    customerRepository.findByAgeBetween(60, 80).forEach(result::add);

    assertThat(result).isEmpty();
  }

  @Test
  void testCountCustomers() {
    assertThat(customerRepository.count()).isEqualTo(2);
  }

  @Test
  void testFindById() {
    assertThat(customerRepository.findById("C1")).isPresent();
    assertThat(customerRepository.findById("UNKNOWN")).isEmpty();
  }
}
