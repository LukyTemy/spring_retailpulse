package cz.mendelu.ea.domain.order;

import java.time.LocalDate;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.CrudRepository;

public interface OrderRepository extends CrudRepository<Order, String> {

  @Override
  @EntityGraph(attributePaths = {"customer", "product"})
  Iterable<Order> findAll();

  @EntityGraph(attributePaths = {"customer", "product"})
  Iterable<Order> findByCustomer_Region(String region);

  @EntityGraph(attributePaths = {"customer", "product"})
  Iterable<Order> findByCustomer_CustomerId(String customerId);

  @EntityGraph(attributePaths = {"customer", "product"})
  Iterable<Order> findByOrderDateBetween(LocalDate from, LocalDate to);
}
