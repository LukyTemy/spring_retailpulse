package cz.mendelu.ea.domain.product;

import org.springframework.data.repository.CrudRepository;

public interface ProductRepository extends CrudRepository<Product, String> {

  Iterable<Product> findByCategory(String category);
}
