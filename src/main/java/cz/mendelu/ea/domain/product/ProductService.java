package cz.mendelu.ea.domain.product;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

  private static final int DEFAULT_PAGE = 1;
  private static final int PAGE_SIZE = 10;
  private static final String SORT_CATEGORY = "category";
  private static final String DIRECTION_DESC = "desc";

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
  public List<Product> getProducts(int page, String search, String sort, String direction) {
    int normalizedPage = normalizePage(page);
    long skip = (long) (normalizedPage - 1) * PAGE_SIZE;

    return getAllProducts().stream()
        .filter(product -> matchesSearch(product, search))
        .sorted(productComparator(sort, direction))
        .skip(skip)
        .limit(PAGE_SIZE)
        .toList();
  }

  public int normalizePage(int page) {
    return Math.max(page, DEFAULT_PAGE);
  }

  @Cacheable(value = "product", key = "#id")
  public Optional<Product> getProduct(String id) {
    return repository.findById(id);
  }

  @CacheEvict(value = {"products", "product"}, allEntries = true)
  public Product createProduct(Product product) {
    return repository.save(product);
  }

  @CacheEvict(value = {"products", "product"}, allEntries = true)
  public Product updateProduct(String id, Product product) {
    product.setProductId(id);
    return repository.save(product);
  }

  @CacheEvict(value = {"products", "product"}, allEntries = true)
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

  private boolean matchesSearch(Product product, String search) {
    if (search == null || search.isBlank()) {
      return true;
    }

    String normalizedSearch = search.trim().toLowerCase(Locale.ROOT);
    return contains(product.getProductId(), normalizedSearch)
        || contains(product.getCategory(), normalizedSearch);
  }

  private boolean contains(String value, String search) {
    return value != null && value.toLowerCase(Locale.ROOT).contains(search);
  }

  private Comparator<Product> productComparator(String sort, String direction) {
    Comparator<String> stringComparator = Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER);
    Comparator<Product> comparator;

    if (SORT_CATEGORY.equalsIgnoreCase(sort)) {
      comparator =
          Comparator.comparing(Product::getCategory, stringComparator)
              .thenComparing(Product::getProductId, stringComparator);
    } else {
      comparator = Comparator.comparing(Product::getProductId, stringComparator);
    }

    if (DIRECTION_DESC.equalsIgnoreCase(direction)) {
      return comparator.reversed();
    }

    return comparator;
  }
}
