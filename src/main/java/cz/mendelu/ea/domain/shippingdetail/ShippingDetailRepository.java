package cz.mendelu.ea.domain.shippingdetail;

import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

public interface ShippingDetailRepository extends CrudRepository<ShippingDetail, Long> {

  @Override
  @EntityGraph(attributePaths = {"order", "order.customer"})
  Iterable<ShippingDetail> findAll();

  @Query(
      "select sd from ShippingDetail sd "
          + "join fetch sd.order o "
          + "join fetch o.customer "
          + "where sd.shippingDetailId = :id")
  Optional<ShippingDetail> findDetailedById(Long id);

  @EntityGraph(attributePaths = {"order", "order.customer"})
  Optional<ShippingDetail> findByOrder_OrderId(String orderId);

  @Query(
      "select sd from ShippingDetail sd "
          + "join fetch sd.order o "
          + "join fetch o.customer "
          + "where o.orderId = :orderId")
  Optional<ShippingDetail> findDetailedByOrderId(String orderId);

  @EntityGraph(attributePaths = {"order", "order.customer"})
  Iterable<ShippingDetail> findByReturnedIgnoreCase(String returned);

  @EntityGraph(attributePaths = {"order", "order.customer"})
  Iterable<ShippingDetail> findByOrder_Customer_Region(String region);
}
