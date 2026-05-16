package cz.mendelu.ea.domain.shippingdetail;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cz.mendelu.ea.domain.order.Order;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class ShippingDetailServiceUnitTest {

  private final ShippingDetailRepository repository = Mockito.mock(ShippingDetailRepository.class);
  private final ShippingDetailService service = new ShippingDetailService(repository);

  @Test
  void getAllShippingDetailsReturnsCollectedIterable() {
    ShippingDetail d1 = new ShippingDetail();
    d1.setShippingDetailId(1L);
    ShippingDetail d2 = new ShippingDetail();
    d2.setShippingDetailId(2L);
    when(repository.findAll()).thenReturn(List.of(d1, d2));

    List<ShippingDetail> result = service.getAllShippingDetails();

    assertThat(result).containsExactly(d1, d2);
    verify(repository).findAll();
  }

  @Test
  void getShippingDetailsReturnsRequestedPage() {
    when(repository.findAll()).thenReturn(shippingDetails(12));

    List<ShippingDetail> result = service.getShippingDetails(2, null, "shippingDetailId", "asc");

    assertThat(result).extracting(ShippingDetail::getShippingDetailId).containsExactly(11L, 12L);
    assertThat(service.normalizePage(0)).isEqualTo(1);
    verify(repository).findAll();
  }

  @Test
  void getShippingDetailsSearchesByIdOrderReturnedAndDeliveryTime() {
    Order order = new Order();
    order.setOrderId("O1");
    ShippingDetail d1 = shippingDetail(1L, order, "No", 3);
    ShippingDetail d2 = shippingDetail(2L, null, "Yes", 5);
    when(repository.findAll()).thenReturn(List.of(d1, d2));

    List<ShippingDetail> orderResult = service.getShippingDetails(1, "O1", "shippingDetailId", "asc");
    List<ShippingDetail> returnedResult =
        service.getShippingDetails(1, "yes", "shippingDetailId", "asc");
    List<ShippingDetail> daysResult =
        service.getShippingDetails(1, "5", "shippingDetailId", "asc");

    assertThat(orderResult).containsExactly(d1);
    assertThat(returnedResult).containsExactly(d2);
    assertThat(daysResult).containsExactly(d2);
    verify(repository, Mockito.times(3)).findAll();
  }

  @Test
  void getShippingDetailsSortsByDeliveryTimeDescending() {
    ShippingDetail d1 = shippingDetail(1L, null, "No", 3);
    ShippingDetail d2 = shippingDetail(2L, null, "No", 7);
    ShippingDetail d3 = shippingDetail(3L, null, "No", 5);
    when(repository.findAll()).thenReturn(List.of(d1, d2, d3));

    List<ShippingDetail> result =
        service.getShippingDetails(1, null, "deliveryTimeDays", "desc");

    assertThat(result).extracting(ShippingDetail::getShippingDetailId).containsExactly(2L, 3L, 1L);
    verify(repository).findAll();
  }

  @Test
  void getShippingDetailsSortsByShippingCostAscending() {
    ShippingDetail d1 = shippingDetail(1L, null, "No", 3);
    d1.setShippingCost(12.0);
    ShippingDetail d2 = shippingDetail(2L, null, "No", 3);
    d2.setShippingCost(5.0);
    when(repository.findAll()).thenReturn(List.of(d1, d2));

    List<ShippingDetail> result = service.getShippingDetails(1, null, "shippingCost", "asc");

    assertThat(result).extracting(ShippingDetail::getShippingDetailId).containsExactly(2L, 1L);
    verify(repository).findAll();
  }

  @Test
  void getShippingDetailDelegatesToRepository() {
    ShippingDetail detail = new ShippingDetail();
    detail.setShippingDetailId(8L);
    when(repository.findDetailedById(8L)).thenReturn(Optional.of(detail));

    Optional<ShippingDetail> result = service.getShippingDetail(8L);

    assertThat(result).contains(detail);
    verify(repository).findDetailedById(8L);
  }

  @Test
  void getShippingDetailByOrderIdDelegatesToRepository() {
    ShippingDetail detail = new ShippingDetail();
    detail.setShippingDetailId(9L);
    when(repository.findDetailedByOrderId("O-1")).thenReturn(Optional.of(detail));

    Optional<ShippingDetail> result = service.getShippingDetailByOrderId("O-1");

    assertThat(result).contains(detail);
    verify(repository).findDetailedByOrderId("O-1");
  }

  @Test
  void createShippingDetailSavesEntity() {
    ShippingDetail detail = new ShippingDetail();
    when(repository.save(detail)).thenReturn(detail);

    ShippingDetail result = service.createShippingDetail(detail);

    assertThat(result).isSameAs(detail);
    verify(repository).save(detail);
  }

  @Test
  void updateShippingDetailSetsIdAndSavesEntity() {
    ShippingDetail detail = new ShippingDetail();
    when(repository.save(detail)).thenReturn(detail);

    ShippingDetail result = service.updateShippingDetail(5L, detail);

    assertThat(result.getShippingDetailId()).isEqualTo(5L);
    verify(repository).save(detail);
  }

  @Test
  void deleteShippingDetailDelegatesToRepository() {
    when(repository.existsById(77L)).thenReturn(true);

    service.deleteShippingDetail(77L);

    verify(repository).deleteById(77L);
  }

  private List<ShippingDetail> shippingDetails(int count) {
    return java.util.stream.IntStream.rangeClosed(1, count)
        .mapToObj(
            number -> {
              ShippingDetail detail = new ShippingDetail();
              detail.setShippingDetailId((long) number);
              return detail;
            })
        .toList();
  }

  private ShippingDetail shippingDetail(Long id, Order order, String returned, Integer days) {
    ShippingDetail detail = new ShippingDetail();
    detail.setShippingDetailId(id);
    detail.setOrder(order);
    detail.setReturned(returned);
    detail.setDeliveryTimeDays(days);
    return detail;
  }
}
