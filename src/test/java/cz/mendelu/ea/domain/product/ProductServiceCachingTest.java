package cz.mendelu.ea.domain.product;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

@SpringJUnitConfig(classes = ProductServiceCachingTest.CacheTestConfig.class)
class ProductServiceCachingTest {

  private final ProductService service;
  private final ProductRepository repository;
  private final CacheManager cacheManager;

  @Autowired
  ProductServiceCachingTest(
      ProductService service, ProductRepository repository, CacheManager cacheManager) {
    this.service = service;
    this.repository = repository;
    this.cacheManager = cacheManager;
  }

  @BeforeEach
  void resetMocksAndCaches() {
    Mockito.reset(repository);
    for (String cacheName : cacheManager.getCacheNames()) {
      Cache cache = cacheManager.getCache(cacheName);
      if (cache != null) {
        cache.clear();
      }
    }
  }

  @Test
  void getProductsCachesIdenticalRequests() {
    Product product = product("P1", "Electronics");
    when(repository.findAll()).thenReturn(List.of(product));

    List<Product> firstResult = service.getProducts(1, null, "productId", "asc").items;
    List<Product> secondResult = service.getProducts(1, null, "productId", "asc").items;

    assertThat(firstResult).containsExactly(product);
    assertThat(secondResult).containsExactly(product);
    verify(repository, times(1)).findAll();
  }

  @Test
  void getProductCachesIdenticalRequests() {
    Product product = product("P1", "Electronics");
    when(repository.findById("P1")).thenReturn(Optional.of(product));

    Optional<Product> firstResult = service.getProduct("P1");
    Optional<Product> secondResult = service.getProduct("P1");

    assertThat(firstResult).contains(product);
    assertThat(secondResult).contains(product);
    verify(repository, times(1)).findById("P1");
  }

  @Test
  void createProductEvictsProductsCache() {
    Product firstProduct = product("P1", "Electronics");
    Product secondProduct = product("P2", "Home");
    when(repository.findAll()).thenReturn(List.of(firstProduct), List.of(secondProduct));

    service.getProducts(1, null, "productId", "asc");
    service.createProduct(product("P3", "Books"));
    List<Product> result = service.getProducts(1, null, "productId", "asc").items;

    assertThat(result).containsExactly(secondProduct);
    verify(repository, times(2)).findAll();
  }

  @Test
  void updateProductEvictsProductCache() {
    Product firstProduct = product("P1", "Electronics");
    Product updatedProduct = product("P1", "Gaming");
    when(repository.findById("P1"))
        .thenReturn(Optional.of(firstProduct), Optional.of(updatedProduct));

    service.getProduct("P1");
    service.updateProduct("P1", updatedProduct);
    Optional<Product> result = service.getProduct("P1");

    assertThat(result).contains(updatedProduct);
    verify(repository, times(2)).findById("P1");
  }

  @Test
  void deleteProductEvictsProductsCache() {
    Product firstProduct = product("P1", "Electronics");
    Product secondProduct = product("P2", "Home");
    when(repository.findAll()).thenReturn(List.of(firstProduct), List.of(secondProduct));
    when(repository.findById("P1")).thenReturn(Optional.of(firstProduct));

    service.getProducts(1, null, "productId", "asc");
    service.deleteProduct("P1");
    List<Product> result = service.getProducts(1, null, "productId", "asc").items;

    assertThat(result).containsExactly(secondProduct);
    verify(repository, times(2)).findAll();
    verify(repository).delete(firstProduct);
  }

  private Product product(String id, String category) {
    Product product = new Product();
    product.setProductId(id);
    product.setCategory(category);
    return product;
  }

  @Configuration
  @EnableCaching
  static class CacheTestConfig {

    @Bean
    ProductService productService(ProductRepository repository) {
      return new ProductService(repository);
    }

    @Bean
    ProductRepository productRepository() {
      return Mockito.mock(ProductRepository.class);
    }

    @Bean
    CacheManager cacheManager() {
      return new ConcurrentMapCacheManager("products", "product", "analytics");
    }
  }
}
