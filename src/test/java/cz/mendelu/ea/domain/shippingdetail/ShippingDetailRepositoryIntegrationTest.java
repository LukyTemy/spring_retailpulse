package cz.mendelu.ea.domain.shippingdetail;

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
class ShippingDetailRepositoryIntegrationTest {

  @Autowired private ShippingDetailRepository shippingDetailRepository;

  @Test
  void testFindAll() {
    List<ShippingDetail> result = new ArrayList<>();
    shippingDetailRepository.findAll().forEach(result::add);

    assertThat(result).hasSize(1);
    assertThat(result.get(0).getOrder().getOrderId()).isEqualTo("O1");
  }

  @Test
  void testFindDetailedById() {
    var result = shippingDetailRepository.findDetailedById(1L);

    assertThat(result).isPresent();
    assertThat(result.get().getOrder().getOrderId()).isEqualTo("O1");
    assertThat(result.get().getDeliveryTimeDays()).isEqualTo(3);
  }

  @Test
  void testFindDetailedById_NotFound() {
    assertThat(shippingDetailRepository.findDetailedById(9999L)).isEmpty();
  }

  @Test
  void testFindByOrder_OrderId() {
    var result = shippingDetailRepository.findByOrder_OrderId("O1");

    assertThat(result).isPresent();
    assertThat(result.get().getReturned()).isEqualTo("No");
  }

  @Test
  void testFindByOrder_OrderId_NotFound() {
    assertThat(shippingDetailRepository.findByOrder_OrderId("UNKNOWN")).isEmpty();
  }

  @Test
  void testFindDetailedByOrderId() {
    var result = shippingDetailRepository.findDetailedByOrderId("O1");

    assertThat(result).isPresent();
    assertThat(result.get().getOrder().getCustomer()).isNotNull();
    assertThat(result.get().getShippingCost()).isEqualTo(12.0);
  }

  @Test
  void testFindDetailedByOrderId_NotFound() {
    assertThat(shippingDetailRepository.findDetailedByOrderId("UNKNOWN")).isEmpty();
  }

  @Test
  void testFindByReturnedIgnoreCase() {
    List<ShippingDetail> result = new ArrayList<>();
    shippingDetailRepository.findByReturnedIgnoreCase("no").forEach(result::add);

    assertThat(result).hasSize(1);
    assertThat(result.get(0).getReturned()).isEqualTo("No");
  }

  @Test
  void testFindByReturnedIgnoreCase_NoMatch() {
    List<ShippingDetail> result = new ArrayList<>();
    shippingDetailRepository.findByReturnedIgnoreCase("yes").forEach(result::add);

    assertThat(result).isEmpty();
  }

  @Test
  void testFindByOrder_Customer_Region() {
    List<ShippingDetail> result = new ArrayList<>();
    shippingDetailRepository.findByOrder_Customer_Region("Central").forEach(result::add);

    assertThat(result).hasSize(1);
    assertThat(result.get(0).getOrder().getOrderId()).isEqualTo("O1");
  }

  @Test
  void testFindByOrder_Customer_Region_NoMatch() {
    List<ShippingDetail> result = new ArrayList<>();
    shippingDetailRepository.findByOrder_Customer_Region("Unknown").forEach(result::add);

    assertThat(result).isEmpty();
  }
}
