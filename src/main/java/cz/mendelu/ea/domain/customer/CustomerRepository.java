package cz.mendelu.ea.domain.customer;

import org.springframework.data.repository.CrudRepository;

public interface CustomerRepository extends CrudRepository<Customer, String> {

  Iterable<Customer> findByRegion(String region);

  Iterable<Customer> findByAgeBetween(Integer minAge, Integer maxAge);
}
