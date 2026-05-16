package cz.mendelu.ea.domain.orderitem;

import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

public interface OrderItemRepository extends CrudRepository<OrderItem, Long> {

  @Override
  @EntityGraph(attributePaths = {"order", "product", "order.customer"})
  Iterable<OrderItem> findAll();

  @Query(
      "select oi from OrderItem oi "
          + "join fetch oi.order o "
          + "join fetch o.customer "
          + "join fetch oi.product "
          + "where oi.orderItemId = :id")
  Optional<OrderItem> findDetailedById(Long id);

  @EntityGraph(attributePaths = {"order", "product"})
  Iterable<OrderItem> findByOrder_Customer_CustomerId(String customerId);

  @EntityGraph(attributePaths = {"order", "product"})
  Iterable<OrderItem> findByProduct_Category(String category);

  @EntityGraph(attributePaths = {"order", "product"})
  Iterable<OrderItem> findByOrder_OrderDateBetween(LocalDate from, LocalDate to);
}
