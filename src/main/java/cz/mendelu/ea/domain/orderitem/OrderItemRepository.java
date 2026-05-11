package cz.mendelu.ea.domain.orderitem;

import java.time.LocalDate;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.CrudRepository;

public interface OrderItemRepository extends CrudRepository<OrderItem, Long> {

  @Override
  @EntityGraph(attributePaths = {"order", "product", "order.customer"})
  Iterable<OrderItem> findAll();

  @EntityGraph(attributePaths = {"order", "product"})
  Iterable<OrderItem> findByOrder_Customer_CustomerId(String customerId);

  @EntityGraph(attributePaths = {"order", "product"})
  Iterable<OrderItem> findByProduct_Category(String category);

  @EntityGraph(attributePaths = {"order", "product"})
  Iterable<OrderItem> findByOrder_OrderDateBetween(LocalDate from, LocalDate to);
}
