package cz.mendelu.ea.domain.product;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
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
  void getProductsReturnsFirstPageWithTenProducts() {
    when(repository.findAll()).thenReturn(products(12));

    List<Product> result = service.getProducts(1, null, "productId", "asc").items;

    assertThat(result)
        .extracting(Product::getProductId)
        .containsExactlyElementsOf(productIds(1, 10));
    verify(repository).findAll();
  }

  @Test
  void getProductsReturnsSecondPage() {
    when(repository.findAll()).thenReturn(products(12));

    List<Product> result = service.getProducts(2, null, "productId", "asc").items;

    assertThat(result).extracting(Product::getProductId).containsExactly("P11", "P12");
    verify(repository).findAll();
  }

  @Test
  void getProductsSearchesByIdAndCategory() {
    Product p1 = product("P1", "Electronics");
    Product p2 = product("P2", "Home");
    Product p3 = product("ABC-3", "Books");
    when(repository.findAll()).thenReturn(List.of(p1, p2, p3));

    List<Product> categoryResult = service.getProducts(1, "electro", "productId", "asc").items;
    List<Product> idResult = service.getProducts(1, "abc", "productId", "asc").items;

    assertThat(categoryResult).containsExactly(p1);
    assertThat(idResult).containsExactly(p3);
    verify(repository, Mockito.times(2)).findAll();
  }

  @Test
  void getProductsSortsByCategoryDescending() {
    Product p1 = product("P1", "Books");
    Product p2 = product("P2", "Electronics");
    Product p3 = product("P3", "Home");
    when(repository.findAll()).thenReturn(List.of(p1, p2, p3));

    List<Product> result = service.getProducts(1, null, "category", "desc").items;

    assertThat(result)
        .extracting(Product::getCategory)
        .containsExactly("Home", "Electronics", "Books");
    verify(repository).findAll();
  }

  @Test
  void getProductsNormalizesInvalidPage() {
    when(repository.findAll()).thenReturn(products(2));

    List<Product> result = service.getProducts(0, null, "productId", "asc").items;

    assertThat(result).extracting(Product::getProductId).containsExactly("P01", "P02");
    assertThat(service.normalizePage(0)).isEqualTo(1);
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

  private List<Product> products(int count) {
    List<Product> products = new ArrayList<>();
    for (int i = count; i >= 1; i--) {
      products.add(product(String.format("P%02d", i), "Category " + i));
    }
    return products;
  }

  private List<String> productIds(int from, int to) {
    List<String> ids = new ArrayList<>();
    for (int i = from; i <= to; i++) {
      ids.add(String.format("P%02d", i));
    }
    return ids;
  }

  private Product product(String id, String category) {
    Product product = new Product();
    product.setProductId(id);
    product.setCategory(category);
    return product;
  }
}
