package cz.mendelu.ea.domain.shippingdetail;

import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.CrudRepository;

public interface ShippingDetailRepository extends CrudRepository<ShippingDetail, Long> {

  @Override
  @EntityGraph(attributePaths = {"order", "order.customer"})
  Iterable<ShippingDetail> findAll();

  @EntityGraph(attributePaths = {"order", "order.customer"})
  Optional<ShippingDetail> findByOrder_OrderId(String orderId);

  @EntityGraph(attributePaths = {"order", "order.customer"})
  Iterable<ShippingDetail> findByReturnedIgnoreCase(String returned);

  @EntityGraph(attributePaths = {"order", "order.customer"})
  Iterable<ShippingDetail> findByOrder_Customer_Region(String region);
}
