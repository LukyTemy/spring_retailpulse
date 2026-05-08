package cz.mendelu.ea.domain.order;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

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

  public Optional<Order> getOrder(String id) {
    return repository.findById(id);
  }

  public Order createOrder(Order order) {
    return repository.save(order);
  }

  public Order updateOrder(String id, Order order) {
    order.setOrderId(id);
    return repository.save(order);
  }

  public void deleteOrder(String id) {
    repository.deleteById(id);
  }
}
