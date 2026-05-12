package cz.mendelu.ea.domain.product;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

  private final ProductRepository repository;

  public ProductService(ProductRepository repository) {
    this.repository = repository;
  }

  public List<Product> getAllProducts() {
    List<Product> products = new ArrayList<>();
    repository.findAll().forEach(products::add);
    return products;
  }

  public Optional<Product> getProduct(String id) {
    return repository.findById(id);
  }

  public Product createProduct(Product product) {
    return repository.save(product);
  }

  public Product updateProduct(String id, Product product) {
    product.setProductId(id);
    return repository.save(product);
  }

  @Transactional
  public void deleteProduct(String id) {
    repository
        .findById(id)
        .ifPresent(
            product -> {
              product.getOrders().forEach(order -> order.setProduct(null));
              product.getOrderItems().forEach(item -> item.setProduct(null));

              repository.delete(product);
            });
  }
}
