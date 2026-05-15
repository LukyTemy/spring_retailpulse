package cz.mendelu.ea.domain.orderitem;

import cz.mendelu.ea.utils.pagination.Pagination;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class OrderItemService {

  private final OrderItemRepository repository;

  public OrderItemService(OrderItemRepository repository) {
    this.repository = repository;
  }

  public List<OrderItem> getAllOrderItems() {
    List<OrderItem> orderItems = new ArrayList<>();
    repository.findAll().forEach(orderItems::add);
    return orderItems;
  }

  @Cacheable(value = "orderItems", key = "#page")
  public List<OrderItem> getOrderItems(int page) {
    return Pagination.page(getAllOrderItems(), page);
  }

  public int normalizePage(int page) {
    return Pagination.normalizePage(page);
  }

  @Cacheable(value = "orderItem", key = "#id")
  public Optional<OrderItem> getOrderItem(Long id) {
    return repository.findDetailedById(id);
  }

  @CacheEvict(value = {"orderItems", "orderItem", "analytics"}, allEntries = true)
  public OrderItem createOrderItem(OrderItem orderItem) {
    return repository.save(orderItem);
  }

  @CacheEvict(value = {"orderItems", "orderItem", "analytics"}, allEntries = true)
  public OrderItem updateOrderItem(Long id, OrderItem orderItem) {
    orderItem.setOrderItemId(id);
    return repository.save(orderItem);
  }

  @CacheEvict(value = {"orderItems", "orderItem", "analytics"}, allEntries = true)
  public void deleteOrderItem(Long id) {
    repository.deleteById(id);
  }
}
