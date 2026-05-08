package cz.mendelu.ea.domain.product;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class ProductServiceUnitTest {

  private final ProductRepository repository = Mockito.mock(ProductRepository.class);
  private final ProductService service = new ProductService(repository);

  @Test
  void getAllProductsReturnsCollectedIterable() {
    Product p1 = new Product();
    p1.setProductId("P1");
    Product p2 = new Product();
    p2.setProductId("P2");
    when(repository.findAll()).thenReturn(List.of(p1, p2));

    List<Product> result = service.getAllProducts();

    assertThat(result).containsExactly(p1, p2);
    verify(repository).findAll();
  }

  @Test
  void getProductDelegatesToRepository() {
    Product product = new Product();
    product.setProductId("P9");
    when(repository.findById("P9")).thenReturn(Optional.of(product));

    Optional<Product> result = service.getProduct("P9");

    assertThat(result).contains(product);
    verify(repository).findById("P9");
  }

  @Test
  void createProductSavesEntity() {
    Product product = new Product();
    when(repository.save(product)).thenReturn(product);

    Product result = service.createProduct(product);

    assertThat(result).isSameAs(product);
    verify(repository).save(product);
  }

  @Test
  void updateProductSetsIdAndSavesEntity() {
    Product product = new Product();
    when(repository.save(product)).thenReturn(product);

    Product result = service.updateProduct("P10", product);

    assertThat(result.getProductId()).isEqualTo("P10");
    verify(repository).save(product);
  }

  @Test
  void deleteProductDelegatesToRepository() {
    service.deleteProduct("P11");

    verify(repository).deleteById("P11");
  }
}
