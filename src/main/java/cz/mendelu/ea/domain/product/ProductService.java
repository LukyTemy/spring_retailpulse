package cz.mendelu.ea.domain.product;

import cz.mendelu.ea.utils.exceptions.NotFoundException;
import cz.mendelu.ea.utils.pagination.Pagination;
import cz.mendelu.ea.utils.pagination.QueryUtils;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

  private static final String SORT_CATEGORY = "category";

  private final ProductRepository repository;

  public ProductService(ProductRepository repository) {
    this.repository = repository;
  }

  public List<Product> getAllProducts() {
    List<Product> products = new ArrayList<>();
    repository.findAll().forEach(products::add);
    return products;
  }

  @Cacheable(value = "products", key = "{#page, #search, #sort, #direction}")
  public Pagination.PagedResult<Product> getProducts(
      int page, String search, String sort, String direction) {
    int normalizedPage = normalizePage(page);

    List<Product> products =
        getAllProducts().stream()
            .filter(product -> matchesSearch(product, search))
            .sorted(productComparator(sort, direction))
            .toList();

    return Pagination.pageWithCount(products, normalizedPage);
  }

  public int normalizePage(int page) {
    return Pagination.normalizePage(page);
  }

  @Cacheable(value = "product", key = "#id")
  public Optional<Product> getProduct(String id) {
    return repository.findById(id);
  }

  @CacheEvict(
      value = {"products", "product", "analytics"},
      allEntries = true)
  public Product createProduct(Product product) {
    return repository.save(product);
  }

  @CacheEvict(
      value = {"products", "product", "analytics"},
      allEntries = true)
  public Product updateProduct(String id, Product product) {
    product.setProductId(id);
    return repository.save(product);
  }

  @CacheEvict(
      value = {"products", "product", "analytics"},
      allEntries = true)
  @Transactional
  public void deleteProduct(String id) {
    Product product = repository.findById(id).orElseThrow(NotFoundException::new);
    product.getOrders().forEach(order -> order.setProduct(null));
    product.getOrderItems().forEach(item -> item.setProduct(null));
    repository.delete(product);
  }

  private boolean matchesSearch(Product product, String search) {
    return QueryUtils.matchesSearch(search, product.getProductId(), product.getCategory());
  }

  private Comparator<Product> productComparator(String sort, String direction) {
    Comparator<String> stringComparator = QueryUtils.stringComparator();
    Comparator<Product> comparator;

    if (SORT_CATEGORY.equalsIgnoreCase(sort)) {
      comparator =
          Comparator.comparing(Product::getCategory, stringComparator)
              .thenComparing(Product::getProductId, stringComparator);
    } else {
      comparator = Comparator.comparing(Product::getProductId, stringComparator);
    }

    return QueryUtils.applyDirection(comparator, direction);
  }
}
