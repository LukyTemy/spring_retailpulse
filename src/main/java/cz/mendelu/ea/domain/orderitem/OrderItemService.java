package cz.mendelu.ea.domain.orderitem;

import cz.mendelu.ea.utils.pagination.Pagination;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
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

  public List<OrderItem> getOrderItems(int page) {
    return Pagination.page(getAllOrderItems(), page);
  }

  public int normalizePage(int page) {
    return Pagination.normalizePage(page);
  }

  public Optional<OrderItem> getOrderItem(Long id) {
    return repository.findDetailedById(id);
  }

  public OrderItem createOrderItem(OrderItem orderItem) {
    return repository.save(orderItem);
  }

  public OrderItem updateOrderItem(Long id, OrderItem orderItem) {
    orderItem.setOrderItemId(id);
    return repository.save(orderItem);
  }

  public void deleteOrderItem(Long id) {
    repository.deleteById(id);
  }
}
