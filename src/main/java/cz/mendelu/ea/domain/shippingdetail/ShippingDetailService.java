package cz.mendelu.ea.domain.shippingdetail;

import cz.mendelu.ea.utils.exceptions.NotFoundException;
import cz.mendelu.ea.utils.pagination.Pagination;
import cz.mendelu.ea.utils.pagination.QueryUtils;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class ShippingDetailService {

  private static final String SORT_DELIVERY_TIME = "deliveryTimeDays";
  private static final String SORT_SHIPPING_COST = "shippingCost";
  private static final String SORT_RETURNED = "returned";

  private final ShippingDetailRepository repository;

  public ShippingDetailService(ShippingDetailRepository repository) {
    this.repository = repository;
  }

  public List<ShippingDetail> getAllShippingDetails() {
    List<ShippingDetail> shippingDetails = new ArrayList<>();
    repository.findAll().forEach(shippingDetails::add);
    return shippingDetails;
  }

  @Cacheable(value = "shippingDetails", key = "{#page, #search, #sort, #direction}")
  public List<ShippingDetail> getShippingDetails(
      int page, String search, String sort, String direction) {
    List<ShippingDetail> shippingDetails =
        getAllShippingDetails().stream()
            .filter(shippingDetail -> matchesSearch(shippingDetail, search))
            .sorted(shippingDetailComparator(sort, direction))
            .toList();

    return Pagination.page(shippingDetails, page);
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
    if (!repository.existsById(id)) throw new NotFoundException();
    repository.deleteById(id);
  }

  public int normalizePage(int page) {
    return Pagination.normalizePage(page);
  }

  private boolean matchesSearch(ShippingDetail shippingDetail, String search) {
    return QueryUtils.matchesSearch(
        search,
        shippingDetail.getShippingDetailId(),
        shippingDetail.getReturned(),
        shippingDetail.getDeliveryTimeDays(),
        shippingDetail.getOrder() != null ? shippingDetail.getOrder().getOrderId() : null);
  }

  private Comparator<ShippingDetail> shippingDetailComparator(String sort, String direction) {
    Comparator<ShippingDetail> comparator;
    if (SORT_DELIVERY_TIME.equalsIgnoreCase(sort)) {
      comparator =
          Comparator.comparing(ShippingDetail::getDeliveryTimeDays, intComparator())
              .thenComparing(ShippingDetail::getShippingDetailId, longComparator());
    } else if (SORT_SHIPPING_COST.equalsIgnoreCase(sort)) {
      comparator =
          Comparator.comparing(ShippingDetail::getShippingCost, doubleComparator())
              .thenComparing(ShippingDetail::getShippingDetailId, longComparator());
    } else if (SORT_RETURNED.equalsIgnoreCase(sort)) {
      comparator =
          Comparator.comparing(ShippingDetail::getReturned, stringComparator())
              .thenComparing(ShippingDetail::getShippingDetailId, longComparator());
    } else {
      comparator = Comparator.comparing(ShippingDetail::getShippingDetailId, longComparator());
    }

    return QueryUtils.applyDirection(comparator, direction);
  }

  private Comparator<String> stringComparator() {
    return QueryUtils.stringComparator();
  }

  private Comparator<Long> longComparator() {
    return QueryUtils.longComparator();
  }

  private Comparator<Integer> intComparator() {
    return QueryUtils.intComparator();
  }

  private Comparator<Double> doubleComparator() {
    return QueryUtils.doubleComparator();
  }
}
