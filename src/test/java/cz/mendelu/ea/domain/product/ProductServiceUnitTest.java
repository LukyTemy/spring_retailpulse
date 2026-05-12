package cz.mendelu.ea.domain.product;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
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
    p1.setProductId("UUID-1");
    Product p2 = new Product();
    p2.setProductId("UUID-2");
    when(repository.findAll()).thenReturn(List.of(p1, p2));

    List<Product> result = service.getAllProducts();

    assertThat(result).containsExactly(p1, p2);
    verify(repository).findAll();
  }

  @Test
  void getProductDelegatesToRepository() {
    Product product = new Product();
    product.setProductId("UUID-9");
    when(repository.findById("UUID-9")).thenReturn(Optional.of(product));

    Optional<Product> result = service.getProduct("UUID-9");

    assertThat(result).contains(product);
    verify(repository).findById("UUID-9");
  }

  @Test
  void createProductSavesEntity() {
    Product product = new Product();
    Product savedProduct = new Product();
    savedProduct.setProductId("GENERATED-UUID");

    when(repository.save(any(Product.class))).thenReturn(savedProduct);

    Product result = service.createProduct(product);

    assertThat(result.getProductId()).isEqualTo("GENERATED-UUID");
    verify(repository).save(product);
  }

  @Test
  void updateProductSetsIdAndSavesEntity() {
    Product product = new Product();
    when(repository.save(product)).thenReturn(product);

    Product result = service.updateProduct("EXISTING-UUID", product);

    assertThat(result.getProductId()).isEqualTo("EXISTING-UUID");
    verify(repository).save(product);
  }

  @Test
  void deleteProductDelegatesToRepository() {
    Product product = new Product();
    product.setProductId("P11");
    when(repository.findById("P11")).thenReturn(Optional.of(product));

    service.deleteProduct("P11");

    verify(repository).delete(product);
  }
}
