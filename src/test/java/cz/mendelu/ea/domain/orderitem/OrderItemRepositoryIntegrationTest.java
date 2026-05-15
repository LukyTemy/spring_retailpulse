package cz.mendelu.ea.domain.orderitem;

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
class OrderItemRepositoryIntegrationTest {

  @Autowired private OrderItemRepository orderItemRepository;

  @Test
  void testFindAll() {
    List<OrderItem> result = new ArrayList<>();
    orderItemRepository.findAll().forEach(result::add);

    assertThat(result).hasSize(1);
    assertThat(result.get(0).getOrder().getOrderId()).isEqualTo("O1");
  }

  @Test
  void testFindDetailedById() {
    var result = orderItemRepository.findDetailedById(1L);

    assertThat(result).isPresent();
    assertThat(result.get().getOrder().getOrderId()).isEqualTo("O1");
    assertThat(result.get().getProduct().getProductId()).isEqualTo("P1");
    assertThat(result.get().getQuantity()).isEqualTo(2);
  }

  @Test
  void testFindDetailedById_NotFound() {
    assertThat(orderItemRepository.findDetailedById(9999L)).isEmpty();
  }

  @Test
  void testFindByOrder_Customer_CustomerId() {
    List<OrderItem> result = new ArrayList<>();
    orderItemRepository.findByOrder_Customer_CustomerId("C1").forEach(result::add);

    assertThat(result).hasSize(1);
    assertThat(result.get(0).getOrder().getOrderId()).isEqualTo("O1");
  }

  @Test
  void testFindByOrder_Customer_CustomerId_NoMatch() {
    List<OrderItem> result = new ArrayList<>();
    orderItemRepository.findByOrder_Customer_CustomerId("UNKNOWN").forEach(result::add);

    assertThat(result).isEmpty();
  }

  @Test
  void testFindByProduct_Category() {
    List<OrderItem> result = new ArrayList<>();
    orderItemRepository.findByProduct_Category("Electronics").forEach(result::add);

    assertThat(result).hasSize(1);
    assertThat(result.get(0).getProduct().getProductId()).isEqualTo("P1");
  }

  @Test
  void testFindByProduct_Category_NoMatch() {
    List<OrderItem> result = new ArrayList<>();
    orderItemRepository.findByProduct_Category("Books").forEach(result::add);

    assertThat(result).isEmpty();
  }

  @Test
  void testFindByOrder_OrderDateBetween() {
    List<OrderItem> result = new ArrayList<>();
    orderItemRepository
        .findByOrder_OrderDateBetween(
            LocalDate.parse("2026-01-01"), LocalDate.parse("2026-01-31"))
        .forEach(result::add);

    assertThat(result).hasSize(1);
  }

  @Test
  void testFindByOrder_OrderDateBetween_NoMatch() {
    List<OrderItem> result = new ArrayList<>();
    orderItemRepository
        .findByOrder_OrderDateBetween(
            LocalDate.parse("2025-01-01"), LocalDate.parse("2025-12-31"))
        .forEach(result::add);

    assertThat(result).isEmpty();
  }
}
