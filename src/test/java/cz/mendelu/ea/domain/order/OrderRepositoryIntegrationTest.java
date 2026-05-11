package cz.mendelu.ea.domain.order;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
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
class OrderRepositoryIntegrationTest {

  @Autowired private OrderRepository orderRepository;

  @Test
  void testFindByCustomerRegion() {
    List<Order> orders = new ArrayList<>();
    orderRepository.findByCustomer_Region("Central").forEach(orders::add);

    assertThat(orders).hasSize(1);
    assertThat(orders.get(0).getOrderId()).isEqualTo("O1");
  }

  @Test
  void testFindByCustomerId() {
    List<Order> orders = new ArrayList<>();
    orderRepository.findByCustomer_CustomerId("C2").forEach(orders::add);

    assertThat(orders).hasSize(1);
    assertThat(orders.get(0).getOrderId()).isEqualTo("O2");
  }

  @Test
  void testFindByOrderDateBetween() {
    List<Order> orders = new ArrayList<>();
    orderRepository
        .findByOrderDateBetween(LocalDate.parse("2026-01-01"), LocalDate.parse("2026-01-31"))
        .forEach(orders::add);

    assertThat(orders).hasSize(2);
  }
}
