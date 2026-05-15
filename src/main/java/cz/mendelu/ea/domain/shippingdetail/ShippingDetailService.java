package cz.mendelu.ea.domain.shippingdetail;

import cz.mendelu.ea.utils.pagination.Pagination;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class ShippingDetailService {

  private final ShippingDetailRepository repository;

  public ShippingDetailService(ShippingDetailRepository repository) {
    this.repository = repository;
  }

  public List<ShippingDetail> getAllShippingDetails() {
    List<ShippingDetail> shippingDetails = new ArrayList<>();
    repository.findAll().forEach(shippingDetails::add);
    return shippingDetails;
  }

  public List<ShippingDetail> getShippingDetails(int page) {
    return Pagination.page(getAllShippingDetails(), page);
  }

  public int normalizePage(int page) {
    return Pagination.normalizePage(page);
  }

  public Optional<ShippingDetail> getShippingDetail(Long id) {
    return repository.findDetailedById(id);
  }

  public Optional<ShippingDetail> getShippingDetailByOrderId(String orderId) {
    return repository.findDetailedByOrderId(orderId);
  }

  public ShippingDetail createShippingDetail(ShippingDetail shippingDetail) {
    return repository.save(shippingDetail);
  }

  public ShippingDetail updateShippingDetail(Long id, ShippingDetail shippingDetail) {
    shippingDetail.setShippingDetailId(id);
    return repository.save(shippingDetail);
  }

  public void deleteShippingDetail(Long id) {
    repository.deleteById(id);
  }
}
