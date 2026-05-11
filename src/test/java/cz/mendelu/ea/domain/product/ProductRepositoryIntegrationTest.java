package cz.mendelu.ea.domain.product;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

@ActiveProfiles("test")
@SpringBootTest
@Sql("/test-data/cleanup.sql")
@Sql("/test-data/base-data.sql")
class ProductRepositoryIntegrationTest {

  @Autowired private ProductRepository productRepository;

  @Test
  void testFindByCategory() {
    List<Product> products = new ArrayList<>();
    productRepository.findByCategory("Electronics").forEach(products::add);

    assertThat(products).hasSize(1);
    assertThat(products.get(0).getProductId()).isEqualTo("P1");
  }

  @Test
  void testCountProducts() {
    assertThat(productRepository.count()).isEqualTo(2);
  }
}
