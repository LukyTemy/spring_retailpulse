package cz.mendelu.ea.domain.order;

import cz.mendelu.ea.utils.exceptions.NotFoundException;
import cz.mendelu.ea.utils.pagination.Pagination;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

  private final OrderRepository repository;

  public OrderService(OrderRepository repository) {
    this.repository = repository;
  }

  public List<Order> getAllOrders() {
    List<Order> orders = new ArrayList<>();
    repository.findAll().forEach(orders::add);
    return orders;
  }

  @Cacheable(value = "orders", key = "#page")
  public List<Order> getOrders(int page) {
    return Pagination.page(getAllOrders(), page);
  }

  public int normalizePage(int page) {
    return Pagination.normalizePage(page);
  }

  @Cacheable(value = "order", key = "#id")
  public Optional<Order> getOrder(String id) {
    return repository.findDetailedById(id);
  }

  @CacheEvict(value = {"orders", "order", "analytics"}, allEntries = true)
  @Transactional
  public Order createOrder(Order order) {
    return repository.save(order);
  }

  @CacheEvict(value = {"orders", "order", "analytics"}, allEntries = true)
  @Transactional
  public Order updateOrder(String id, Order order) {
    order.setOrderId(id);
    return repository.save(order);
  }

  @CacheEvict(value = {"orders", "order", "analytics"}, allEntries = true)
  @Transactional
  public Order markAsReturned(String id) {
    Order order = repository.findById(id).orElseThrow(NotFoundException::new);
    order.setReturned("Yes");
    return repository.save(order);
  }

  @CacheEvict(value = {"orders", "order", "analytics"}, allEntries = true)
  @Transactional
  public Order cancelOrder(String id) {
    Order order = repository.findById(id).orElseThrow(NotFoundException::new);
    order.setReturned("Cancelled");
    return repository.save(order);
  }

  @CacheEvict(value = {"orders", "order", "analytics"}, allEntries = true)
  @Transactional
  public void deleteOrder(String id) {
    repository.deleteById(id);
  }
}
