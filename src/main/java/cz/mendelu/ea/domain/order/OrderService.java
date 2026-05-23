package cz.mendelu.ea.domain.order;

import cz.mendelu.ea.utils.exceptions.NotFoundException;
import cz.mendelu.ea.utils.pagination.Pagination;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

  private static final String SORT_ORDER_DATE = "orderDate";
  private static final String SORT_TOTAL_AMOUNT = "totalAmount";
  private static final String SORT_PAYMENT_METHOD = "paymentMethod";
  private static final String DIRECTION_DESC = "desc";

  private final OrderRepository repository;

  public OrderService(OrderRepository repository) {
    this.repository = repository;
  }

  public List<Order> getAllOrders() {
    List<Order> orders = new ArrayList<>();
    repository.findAll().forEach(orders::add);
    return orders;
  }

  @Cacheable(value = "orders", key = "{#page, #search, #sort, #direction}")
  public Pagination.PagedResult<Order> getOrders(
      int page, String search, String sort, String direction) {
    List<Order> orders =
        getAllOrders().stream()
            .filter(order -> matchesSearch(order, search))
            .sorted(orderComparator(sort, direction))
            .toList();

    return Pagination.pageWithCount(orders, page);
  }

  @Cacheable(value = "order", key = "#id")
  public Optional<Order> getOrder(String id) {
    return repository.findDetailedById(id);
  }

  @CacheEvict(
      value = {"orders", "order", "analytics"},
      allEntries = true)
  @Transactional
  public Order createOrder(Order order) {
    return repository.save(order);
  }

  @CacheEvict(
      value = {"orders", "order", "analytics"},
      allEntries = true)
  @Transactional
  public Order updateOrder(String id, Order order) {
    order.setOrderId(id);
    return repository.save(order);
  }

  @CacheEvict(
      value = {"orders", "order", "analytics"},
      allEntries = true)
  @Transactional
  public Order markAsReturned(String id) {
    Order order = repository.findById(id).orElseThrow(NotFoundException::new);
    order.setReturned("Yes");
    return repository.save(order);
  }

  @CacheEvict(
      value = {"orders", "order", "analytics"},
      allEntries = true)
  @Transactional
  public Order cancelOrder(String id) {
    Order order = repository.findById(id).orElseThrow(NotFoundException::new);
    order.setReturned("Cancelled");
    return repository.save(order);
  }

  @CacheEvict(
      value = {"orders", "order", "analytics"},
      allEntries = true)
  @Transactional
  public void deleteOrder(String id) {
    if (!repository.existsById(id)) throw new NotFoundException();
    repository.deleteById(id);
  }

  public int normalizePage(int page) {
    return Pagination.normalizePage(page);
  }

  private boolean matchesSearch(Order order, String search) {
    if (search == null || search.isBlank()) {
      return true;
    }

    String normalizedSearch = search.trim().toLowerCase(Locale.ROOT);
    return contains(order.getOrderId(), normalizedSearch)
        || contains(order.getPaymentMethod(), normalizedSearch)
        || contains(order.getReturned(), normalizedSearch)
        || contains(order.getOrderDate(), normalizedSearch)
        || (order.getCustomer() != null
            && contains(order.getCustomer().getCustomerId(), normalizedSearch))
        || (order.getProduct() != null
            && (contains(order.getProduct().getProductId(), normalizedSearch)
                || contains(order.getProduct().getCategory(), normalizedSearch)));
  }

  private boolean contains(Object value, String search) {
    return value != null && value.toString().toLowerCase(Locale.ROOT).contains(search);
  }

  private Comparator<Order> orderComparator(String sort, String direction) {
    Comparator<Order> comparator;
    if (SORT_ORDER_DATE.equalsIgnoreCase(sort)) {
      comparator =
          Comparator.comparing(Order::getOrderDate, dateComparator())
              .thenComparing(Order::getOrderId, stringComparator());
    } else if (SORT_TOTAL_AMOUNT.equalsIgnoreCase(sort)) {
      comparator =
          Comparator.comparingDouble(Order::getTotalAmount)
              .thenComparing(Order::getOrderId, stringComparator());
    } else if (SORT_PAYMENT_METHOD.equalsIgnoreCase(sort)) {
      comparator =
          Comparator.comparing(Order::getPaymentMethod, stringComparator())
              .thenComparing(Order::getOrderId, stringComparator());
    } else {
      comparator = Comparator.comparing(Order::getOrderId, stringComparator());
    }

    return DIRECTION_DESC.equalsIgnoreCase(direction) ? comparator.reversed() : comparator;
  }

  private Comparator<String> stringComparator() {
    return Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER);
  }

  private Comparator<LocalDate> dateComparator() {
    return Comparator.nullsLast(Comparator.naturalOrder());
  }
}
