package cz.mendelu.ea.domain.analytics;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cz.mendelu.ea.domain.customer.Customer;
import cz.mendelu.ea.domain.customer.CustomerRepository;
import cz.mendelu.ea.domain.customer.CustomerService;
import cz.mendelu.ea.domain.order.Order;
import cz.mendelu.ea.domain.order.OrderRepository;
import cz.mendelu.ea.domain.order.OrderService;
import cz.mendelu.ea.domain.orderitem.OrderItem;
import cz.mendelu.ea.domain.orderitem.OrderItemRepository;
import cz.mendelu.ea.domain.orderitem.OrderItemService;
import cz.mendelu.ea.domain.product.Product;
import cz.mendelu.ea.domain.product.ProductRepository;
import cz.mendelu.ea.domain.product.ProductService;
import cz.mendelu.ea.domain.shippingdetail.ShippingDetail;
import cz.mendelu.ea.domain.shippingdetail.ShippingDetailRepository;
import cz.mendelu.ea.domain.shippingdetail.ShippingDetailService;
import java.time.LocalDate;
import java.util.List;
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

@SpringJUnitConfig(classes = AnalyticsServiceCachingTest.CacheTestConfig.class)
class AnalyticsServiceCachingTest {

  @Autowired private AnalyticsService analyticsService;
  @Autowired private CustomerService customerService;
  @Autowired private OrderService orderService;
  @Autowired private OrderItemService orderItemService;
  @Autowired private ProductService productService;
  @Autowired private ShippingDetailService shippingDetailService;
  @Autowired private CustomerRepository customerRepository;
  @Autowired private OrderRepository orderRepository;
  @Autowired private OrderItemRepository orderItemRepository;
  @Autowired private ProductRepository productRepository;
  @Autowired private ShippingDetailRepository shippingDetailRepository;
  @Autowired private CacheManager cacheManager;

  @BeforeEach
  void resetMocksAndCaches() {
    Mockito.reset(
        customerRepository,
        orderRepository,
        orderItemRepository,
        productRepository,
        shippingDetailRepository);

    for (String cacheName : cacheManager.getCacheNames()) {
      Cache cache = cacheManager.getCache(cacheName);
      if (cache != null) {
        cache.clear();
      }
    }
  }

  @Test
  void getAvailableRegionsCachesResult() {
    when(customerRepository.findAll())
        .thenReturn(List.of(customer("C1", "Central"), customer("C2", "West")));

    assertThat(analyticsService.getAvailableRegions()).containsExactly("Central", "West");
    assertThat(analyticsService.getAvailableRegions()).containsExactly("Central", "West");

    verify(customerRepository, times(1)).findAll();
  }

  @Test
  void regionalProfitabilityCachesResultByParameters() {
    Order order = order("O1", customer("C1", "Central"), product("P1", "Electronics"));
    when(orderRepository.findByCustomer_Region("Central")).thenReturn(List.of(order));

    LocalDate startDate = LocalDate.of(2025, 1, 1);
    LocalDate endDate = LocalDate.of(2025, 12, 31);

    RegionalProfitabilityResponse firstResult =
        analyticsService.calculateRegionalProfitability("Central", startDate, endDate);
    RegionalProfitabilityResponse secondResult =
        analyticsService.calculateRegionalProfitability("Central", startDate, endDate);

    assertThat(firstResult.getOrderCount()).isEqualTo(1);
    assertThat(secondResult.getOrderCount()).isEqualTo(1);
    verify(orderRepository, times(1)).findByCustomer_Region("Central");
  }

  @Test
  void analyticsCacheKeysIncludeMethodName() {
    Order order = order("O1", customer("C1", "Central"), product("P1", "Electronics"));
    OrderItem item = orderItem(1L, order, order.getProduct());
    when(orderItemRepository.findAll()).thenReturn(List.of(item));
    when(orderRepository.findAll()).thenReturn(List.of(order));

    List<CategoryPerformanceResponse> categoryPerformance =
        analyticsService.getCategoryPerformance(null, null, null);
    List<RiskAssessmentResponse> riskAssessment =
        analyticsService.getRiskAssessment(null, null, null);

    assertThat(categoryPerformance).hasSize(1);
    assertThat(riskAssessment).hasSize(1);
    verify(orderItemRepository, times(1)).findAll();
    verify(orderRepository, times(1)).findAll();
  }

  @Test
  void customerClvCachesResult() {
    Order order = order("O1", customer("C1", "Central"), product("P1", "Electronics"));
    OrderItem item = orderItem(1L, order, order.getProduct());
    when(orderItemRepository.findByOrder_Customer_CustomerId("C1")).thenReturn(List.of(item));

    assertThat(analyticsService.getCustomerClv("C1").getOrderCount()).isEqualTo(1);
    assertThat(analyticsService.getCustomerClv("C1").getOrderCount()).isEqualTo(1);

    verify(orderItemRepository, times(1)).findByOrder_Customer_CustomerId("C1");
  }

  @Test
  void analyticsCacheIsEvictedByEntityMutations() {
    assertAnalyticsCacheEvictedBy(() -> customerService.createCustomer(customer("C9", "East")));
    assertAnalyticsCacheEvictedBy(() -> orderService.updateOrder("O9", order("OLD", null, null)));
    when(orderItemRepository.existsById(9L)).thenReturn(true);
    assertAnalyticsCacheEvictedBy(() -> orderItemService.deleteOrderItem(9L));
    assertAnalyticsCacheEvictedBy(() -> productService.createProduct(product("P9", "Home")));
    assertAnalyticsCacheEvictedBy(
        () -> shippingDetailService.createShippingDetail(shippingDetail(9L, null)));
  }

  private void assertAnalyticsCacheEvictedBy(Runnable mutation) {
    Cache analyticsCache = cacheManager.getCache("analytics");
    assertThat(analyticsCache).isNotNull();
    analyticsCache.put("probe", "cached");

    mutation.run();

    assertThat(analyticsCache.get("probe")).isNull();
  }

  private Customer customer(String id, String region) {
    return new Customer(id, 30, "Female", region);
  }

  private Product product(String id, String category) {
    Product product = new Product();
    product.setProductId(id);
    product.setCategory(category);
    return product;
  }

  private Order order(String id, Customer customer, Product product) {
    Order order = new Order();
    order.setOrderId(id);
    order.setCustomer(customer);
    order.setProduct(product);
    order.setPrice(1200.0);
    order.setQuantity(1);
    order.setDiscount(5.0);
    order.setOrderDate(LocalDate.of(2025, 5, 1));
    order.setReturned("No");
    order.setTotalAmount(1200.0);
    order.setShippingCost(20.0);
    return order;
  }

  private OrderItem orderItem(Long id, Order order, Product product) {
    OrderItem item = new OrderItem();
    item.setOrderItemId(id);
    item.setOrder(order);
    item.setProduct(product);
    item.setQuantity(1);
    item.setTotalAmount(1200.0);
    return item;
  }

  private ShippingDetail shippingDetail(Long id, Order order) {
    ShippingDetail detail = new ShippingDetail();
    detail.setShippingDetailId(id);
    detail.setOrder(order);
    detail.setShippingCost(20.0);
    detail.setDeliveryTimeDays(3);
    detail.setReturned("No");
    return detail;
  }

  @Configuration
  @EnableCaching
  static class CacheTestConfig {

    @Bean
    AnalyticsService analyticsService(
        OrderRepository orderRepository,
        OrderItemRepository orderItemRepository,
        ShippingDetailRepository shippingDetailRepository,
        CustomerRepository customerRepository) {
      return new AnalyticsService(
          orderRepository, orderItemRepository, shippingDetailRepository, customerRepository);
    }

    @Bean
    CustomerService customerService(CustomerRepository repository) {
      return new CustomerService(repository);
    }

    @Bean
    OrderService orderService(OrderRepository repository) {
      return new OrderService(repository);
    }

    @Bean
    OrderItemService orderItemService(OrderItemRepository repository) {
      return new OrderItemService(repository);
    }

    @Bean
    ProductService productService(ProductRepository repository) {
      return new ProductService(repository);
    }

    @Bean
    ShippingDetailService shippingDetailService(ShippingDetailRepository repository) {
      return new ShippingDetailService(repository);
    }

    @Bean
    CustomerRepository customerRepository() {
      return Mockito.mock(CustomerRepository.class);
    }

    @Bean
    OrderRepository orderRepository() {
      return Mockito.mock(OrderRepository.class);
    }

    @Bean
    OrderItemRepository orderItemRepository() {
      return Mockito.mock(OrderItemRepository.class);
    }

    @Bean
    ProductRepository productRepository() {
      return Mockito.mock(ProductRepository.class);
    }

    @Bean
    ShippingDetailRepository shippingDetailRepository() {
      return Mockito.mock(ShippingDetailRepository.class);
    }

    @Bean
    CacheManager cacheManager() {
      return new ConcurrentMapCacheManager(
          "analytics",
          "customers",
          "customer",
          "orders",
          "order",
          "orderItems",
          "orderItem",
          "products",
          "product",
          "shippingDetails",
          "shippingDetail",
          "shippingDetailByOrder");
    }
  }
}
