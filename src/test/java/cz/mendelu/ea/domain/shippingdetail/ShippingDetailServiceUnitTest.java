package cz.mendelu.ea.domain.shippingdetail;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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

    List<ShippingDetail> result = service.getShippingDetails(2);

    assertThat(result).extracting(ShippingDetail::getShippingDetailId).containsExactly(11L, 12L);
    assertThat(service.normalizePage(0)).isEqualTo(1);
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
}
