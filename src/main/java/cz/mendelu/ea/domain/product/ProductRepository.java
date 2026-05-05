package cz.mendelu.ea.domain.product;

import cz.mendelu.ea.domain.customer.Customer;
import org.springframework.data.repository.CrudRepository;

public interface ProductRepository extends CrudRepository<Product, String> {
}
