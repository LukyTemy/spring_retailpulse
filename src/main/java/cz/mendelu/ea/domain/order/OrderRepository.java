package cz.mendelu.ea.domain.order;

import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

public interface OrderRepository extends CrudRepository<Order, String> {

  @Override
  @EntityGraph(attributePaths = {"customer", "product"})
  Iterable<Order> findAll();

  @Query(
      "select distinct o from Order o "
          + "join fetch o.customer "
          + "join fetch o.product "
          + "left join fetch o.orderItems "
          + "left join fetch o.shippingDetail "
          + "where o.orderId = :id")
  Optional<Order> findDetailedById(String id);

  @EntityGraph(attributePaths = {"customer", "product"})
  Iterable<Order> findByCustomer_Region(String region);

  @EntityGraph(attributePaths = {"customer", "product"})
  Iterable<Order> findByCustomer_CustomerId(String customerId);

  @EntityGraph(attributePaths = {"customer", "product"})
  Iterable<Order> findByOrderDateBetween(LocalDate from, LocalDate to);
}
