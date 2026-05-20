package cz.mendelu.ea.domain.orderitem;

import cz.mendelu.ea.utils.exceptions.NotFoundException;
import cz.mendelu.ea.utils.pagination.Pagination;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class OrderItemService {

  private static final String SORT_QUANTITY = "quantity";
  private static final String SORT_TOTAL_AMOUNT = "totalAmount";
  private static final String DIRECTION_DESC = "desc";

  private final OrderItemRepository repository;

  public OrderItemService(OrderItemRepository repository) {
    this.repository = repository;
  }

  public List<OrderItem> getAllOrderItems() {
    List<OrderItem> orderItems = new ArrayList<>();
    repository.findAll().forEach(orderItems::add);
    return orderItems;
  }

  @Cacheable(value = "orderItems", key = "{#page, #search, #sort, #direction}")
  public List<OrderItem> getOrderItems(int page, String search, String sort, String direction) {
    List<OrderItem> orderItems =
        getAllOrderItems().stream()
            .filter(orderItem -> matchesSearch(orderItem, search))
            .sorted(orderItemComparator(sort, direction))
            .toList();

    return Pagination.page(orderItems, page);
  }

  @Cacheable(value = "orderItem", key = "#id")
  public Optional<OrderItem> getOrderItem(Long id) {
    return repository.findDetailedById(id);
  }

  @CacheEvict(
      value = {"orderItems", "orderItem", "analytics"},
      allEntries = true)
  public OrderItem createOrderItem(OrderItem orderItem) {
    return repository.save(orderItem);
  }

  @CacheEvict(
      value = {"orderItems", "orderItem", "analytics"},
      allEntries = true)
  public OrderItem updateOrderItem(Long id, OrderItem orderItem) {
    orderItem.setOrderItemId(id);
    return repository.save(orderItem);
  }

  @CacheEvict(
      value = {"orderItems", "orderItem", "analytics"},
      allEntries = true)
  public void deleteOrderItem(Long id) {
    if (!repository.existsById(id)) throw new NotFoundException();
    repository.deleteById(id);
  }

  public int normalizePage(int page) {
    return Pagination.normalizePage(page);
  }

  private boolean matchesSearch(OrderItem orderItem, String search) {
    if (search == null || search.isBlank()) {
      return true;
    }

    String normalizedSearch = search.trim().toLowerCase(Locale.ROOT);
    return contains(orderItem.getOrderItemId(), normalizedSearch)
        || contains(orderItem.getQuantity(), normalizedSearch)
        || (orderItem.getOrder() != null
            && contains(orderItem.getOrder().getOrderId(), normalizedSearch))
        || (orderItem.getProduct() != null
            && (contains(orderItem.getProduct().getProductId(), normalizedSearch)
                || contains(orderItem.getProduct().getCategory(), normalizedSearch)));
  }

  private boolean contains(Object value, String search) {
    return value != null && value.toString().toLowerCase(Locale.ROOT).contains(search);
  }

  private Comparator<OrderItem> orderItemComparator(String sort, String direction) {
    Comparator<OrderItem> comparator;
    if (SORT_QUANTITY.equalsIgnoreCase(sort)) {
      comparator =
          Comparator.comparing(OrderItem::getQuantity, intComparator())
              .thenComparing(OrderItem::getOrderItemId, longComparator());
    } else if (SORT_TOTAL_AMOUNT.equalsIgnoreCase(sort)) {
      comparator =
          Comparator.comparing(OrderItem::getTotalAmount, doubleComparator())
              .thenComparing(OrderItem::getOrderItemId, longComparator());
    } else {
      comparator = Comparator.comparing(OrderItem::getOrderItemId, longComparator());
    }

    return DIRECTION_DESC.equalsIgnoreCase(direction) ? comparator.reversed() : comparator;
  }

  private Comparator<Integer> intComparator() {
    return Comparator.nullsLast(Comparator.naturalOrder());
  }

  private Comparator<Long> longComparator() {
    return Comparator.nullsLast(Comparator.naturalOrder());
  }

  private Comparator<Double> doubleComparator() {
    return Comparator.nullsLast(Comparator.naturalOrder());
  }
}
