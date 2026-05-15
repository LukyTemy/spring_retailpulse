package cz.mendelu.ea.domain.shippingdetail;

import cz.mendelu.ea.utils.pagination.Pagination;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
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

  @Cacheable(value = "shippingDetails", key = "#page")
  public List<ShippingDetail> getShippingDetails(int page) {
    return Pagination.page(getAllShippingDetails(), page);
  }

  public int normalizePage(int page) {
    return Pagination.normalizePage(page);
  }

  @Cacheable(value = "shippingDetail", key = "#id")
  public Optional<ShippingDetail> getShippingDetail(Long id) {
    return repository.findDetailedById(id);
  }

  @Cacheable(value = "shippingDetailByOrder", key = "#orderId")
  public Optional<ShippingDetail> getShippingDetailByOrderId(String orderId) {
    return repository.findDetailedByOrderId(orderId);
  }

  @CacheEvict(
      value = {"shippingDetails", "shippingDetail", "shippingDetailByOrder", "analytics"},
      allEntries = true)
  public ShippingDetail createShippingDetail(ShippingDetail shippingDetail) {
    return repository.save(shippingDetail);
  }

  @CacheEvict(
      value = {"shippingDetails", "shippingDetail", "shippingDetailByOrder", "analytics"},
      allEntries = true)
  public ShippingDetail updateShippingDetail(Long id, ShippingDetail shippingDetail) {
    shippingDetail.setShippingDetailId(id);
    return repository.save(shippingDetail);
  }

  @CacheEvict(
      value = {"shippingDetails", "shippingDetail", "shippingDetailByOrder", "analytics"},
      allEntries = true)
  public void deleteShippingDetail(Long id) {
    repository.deleteById(id);
  }
}
