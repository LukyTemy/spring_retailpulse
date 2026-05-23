package cz.mendelu.ea.domain.customer;

import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

public interface CustomerRepository extends CrudRepository<Customer, String> {

  Iterable<Customer> findByRegion(String region);

  Iterable<Customer> findByAgeBetween(Integer minAge, Integer maxAge);

  @Query("select distinct c from Customer c left join fetch c.orders where c.customerId = :id")
  Optional<Customer> findDetailedById(String id);
}
