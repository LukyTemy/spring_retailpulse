package cz.mendelu.ea.domain.order;

import cz.mendelu.ea.domain.customer.Customer;
import org.springframework.data.repository.CrudRepository;

public interface OrderRepository extends CrudRepository<Order, String> {
}
