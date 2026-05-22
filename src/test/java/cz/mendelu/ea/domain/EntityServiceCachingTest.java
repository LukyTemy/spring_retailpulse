package cz.mendelu.ea.domain;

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
import cz.mendelu.ea.domain.shippingdetail.ShippingDetail;
import cz.mendelu.ea.domain.shippingdetail.ShippingDetailRepository;
import cz.mendelu.ea.domain.shippingdetail.ShippingDetailService;
import cz.mendelu.ea.domain.user.User;
import cz.mendelu.ea.domain.user.UserRepository;
import cz.mendelu.ea.domain.user.UserService;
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

@SpringJUnitConfig(classes = EntityServiceCachingTest.CacheTestConfig.class)
class EntityServiceCachingTest {

  @Autowired private CustomerService customerService;
  @Autowired private CustomerRepository customerRepository;
  @Autowired private OrderService orderService;
  @Autowired private OrderRepository orderRepository;
  @Autowired private OrderItemService orderItemService;
  @Autowired private OrderItemRepository orderItemRepository;
  @Autowired private ShippingDetailService shippingDetailService;
  @Autowired private ShippingDetailRepository shippingDetailRepository;
  @Autowired private UserService userService;
  @Autowired private UserRepository userRepository;
  @Autowired private CacheManager cacheManager;

  @BeforeEach
  void resetMocksAndCaches() {
    Mockito.reset(
        customerRepository,
        orderRepository,
        orderItemRepository,
        shippingDetailRepository,
        userRepository);

    for (String cacheName : cacheManager.getCacheNames()) {
      Cache cache = cacheManager.getCache(cacheName);
      if (cache != null) {
        cache.clear();
      }
    }
  }

  @Test
  void customerListAndDetailRequestsAreCached() {
    Customer customer = customer("C1");
    when(customerRepository.findAll()).thenReturn(List.of(customer));
    when(customerRepository.findDetailedById("C1")).thenReturn(Optional.of(customer));

    assertThat(customerService.getCustomers(1, null, "customerId", "asc").items)
        .containsExactly(customer);
    assertThat(customerService.getCustomers(1, null, "customerId", "asc").items)
        .containsExactly(customer);
    assertThat(customerService.getCustomer("C1")).contains(customer);
    assertThat(customerService.getCustomer("C1")).contains(customer);

    verify(customerRepository, times(1)).findAll();
    verify(customerRepository, times(1)).findDetailedById("C1");
  }

  @Test
  void customerMutationEvictsCaches() {
    Customer firstCustomer = customer("C1");
    Customer secondCustomer = customer("C2");
    when(customerRepository.findAll()).thenReturn(List.of(firstCustomer), List.of(secondCustomer));

    customerService.getCustomers(1, null, "customerId", "asc");
    customerService.createCustomer(customer("C3"));
    assertThat(customerService.getCustomers(1, null, "customerId", "asc").items)
        .containsExactly(secondCustomer);

    verify(customerRepository, times(2)).findAll();
  }

  @Test
  void orderListAndDetailRequestsAreCached() {
    Order order = order("O1");
    when(orderRepository.findAll()).thenReturn(List.of(order));
    when(orderRepository.findDetailedById("O1")).thenReturn(Optional.of(order));

    assertThat(orderService.getOrders(1, null, "orderId", "asc").items).containsExactly(order);
    assertThat(orderService.getOrders(1, null, "orderId", "asc").items).containsExactly(order);
    assertThat(orderService.getOrder("O1")).contains(order);
    assertThat(orderService.getOrder("O1")).contains(order);

    verify(orderRepository, times(1)).findAll();
    verify(orderRepository, times(1)).findDetailedById("O1");
  }

  @Test
  void orderMutationEvictsCaches() {
    Order firstOrder = order("O1");
    Order secondOrder = order("O2");
    when(orderRepository.findAll()).thenReturn(List.of(firstOrder), List.of(secondOrder));

    orderService.getOrders(1, null, "orderId", "asc");
    orderService.updateOrder("O3", order("OLD"));
    assertThat(orderService.getOrders(1, null, "orderId", "asc").items)
        .containsExactly(secondOrder);

    verify(orderRepository, times(2)).findAll();
  }

  @Test
  void orderItemListAndDetailRequestsAreCached() {
    OrderItem item = orderItem(1L);
    when(orderItemRepository.findAll()).thenReturn(List.of(item));
    when(orderItemRepository.findDetailedById(1L)).thenReturn(Optional.of(item));

    assertThat(orderItemService.getOrderItems(1, null, "orderItemId", "asc")).containsExactly(item);
    assertThat(orderItemService.getOrderItems(1, null, "orderItemId", "asc")).containsExactly(item);
    assertThat(orderItemService.getOrderItem(1L)).contains(item);
    assertThat(orderItemService.getOrderItem(1L)).contains(item);

    verify(orderItemRepository, times(1)).findAll();
    verify(orderItemRepository, times(1)).findDetailedById(1L);
  }

  @Test
  void orderItemMutationEvictsCaches() {
    OrderItem firstItem = orderItem(1L);
    OrderItem secondItem = orderItem(2L);
    when(orderItemRepository.findAll()).thenReturn(List.of(firstItem), List.of(secondItem));

    orderItemService.getOrderItems(1, null, "orderItemId", "asc");
    orderItemService.createOrderItem(orderItem(3L));
    assertThat(orderItemService.getOrderItems(1, null, "orderItemId", "asc"))
        .containsExactly(secondItem);

    verify(orderItemRepository, times(2)).findAll();
  }

  @Test
  void shippingDetailListAndDetailRequestsAreCached() {
    ShippingDetail detail = shippingDetail(1L);
    when(shippingDetailRepository.findAll()).thenReturn(List.of(detail));
    when(shippingDetailRepository.findDetailedById(1L)).thenReturn(Optional.of(detail));
    when(shippingDetailRepository.findDetailedByOrderId("O1")).thenReturn(Optional.of(detail));

    assertThat(shippingDetailService.getShippingDetails(1, null, "shippingDetailId", "asc"))
        .containsExactly(detail);
    assertThat(shippingDetailService.getShippingDetails(1, null, "shippingDetailId", "asc"))
        .containsExactly(detail);
    assertThat(shippingDetailService.getShippingDetail(1L)).contains(detail);
    assertThat(shippingDetailService.getShippingDetail(1L)).contains(detail);
    assertThat(shippingDetailService.getShippingDetailByOrderId("O1")).contains(detail);
    assertThat(shippingDetailService.getShippingDetailByOrderId("O1")).contains(detail);

    verify(shippingDetailRepository, times(1)).findAll();
    verify(shippingDetailRepository, times(1)).findDetailedById(1L);
    verify(shippingDetailRepository, times(1)).findDetailedByOrderId("O1");
  }

  @Test
  void shippingDetailMutationEvictsCaches() {
    ShippingDetail firstDetail = shippingDetail(1L);
    ShippingDetail secondDetail = shippingDetail(2L);
    when(shippingDetailRepository.findAll())
        .thenReturn(List.of(firstDetail), List.of(secondDetail));

    shippingDetailService.getShippingDetails(1, null, "shippingDetailId", "asc");
    shippingDetailService.updateShippingDetail(3L, shippingDetail(0L));
    assertThat(shippingDetailService.getShippingDetails(1, null, "shippingDetailId", "asc"))
        .containsExactly(secondDetail);

    verify(shippingDetailRepository, times(2)).findAll();
  }

  @Test
  void userListAndDetailRequestsAreCached() {
    User user = user(1L);
    when(userRepository.findAll()).thenReturn(List.of(user));
    when(userRepository.findById(1L)).thenReturn(Optional.of(user));

    assertThat(userService.getUsers(1, null, "id", "asc")).containsExactly(user);
    assertThat(userService.getUsers(1, null, "id", "asc")).containsExactly(user);
    assertThat(userService.getUser(1L)).contains(user);
    assertThat(userService.getUser(1L)).contains(user);

    verify(userRepository, times(1)).findAll();
    verify(userRepository, times(1)).findById(1L);
  }

  @Test
  void userMutationEvictsCaches() {
    User firstUser = user(1L);
    User secondUser = user(2L);
    when(userRepository.findAll()).thenReturn(List.of(firstUser), List.of(secondUser));
    when(userRepository.existsById(3L)).thenReturn(true);

    userService.getUsers(1, null, "id", "asc");
    userService.deleteUser(3L);
    assertThat(userService.getUsers(1, null, "id", "asc")).containsExactly(secondUser);

    verify(userRepository, times(2)).findAll();
  }

  private Customer customer(String id) {
    return new Customer(id, 30, "Female", "Central");
  }

  private Order order(String id) {
    Order order = new Order();
    order.setOrderId(id);
    return order;
  }

  private OrderItem orderItem(Long id) {
    OrderItem item = new OrderItem();
    item.setOrderItemId(id);
    return item;
  }

  private ShippingDetail shippingDetail(Long id) {
    ShippingDetail detail = new ShippingDetail();
    detail.setShippingDetailId(id);
    return detail;
  }

  private User user(Long id) {
    User user = new User("user" + id, "user" + id + "@example.com", "hash", "OFFICER");
    user.setId(id);
    return user;
  }

  @Configuration
  @EnableCaching
  static class CacheTestConfig {

    @Bean
    CustomerService customerService(CustomerRepository repository) {
      return new CustomerService(repository);
    }

    @Bean
    CustomerRepository customerRepository() {
      return Mockito.mock(CustomerRepository.class);
    }

    @Bean
    OrderService orderService(OrderRepository repository) {
      return new OrderService(repository);
    }

    @Bean
    OrderRepository orderRepository() {
      return Mockito.mock(OrderRepository.class);
    }

    @Bean
    OrderItemService orderItemService(OrderItemRepository repository) {
      return new OrderItemService(repository);
    }

    @Bean
    OrderItemRepository orderItemRepository() {
      return Mockito.mock(OrderItemRepository.class);
    }

    @Bean
    ShippingDetailService shippingDetailService(ShippingDetailRepository repository) {
      return new ShippingDetailService(repository);
    }

    @Bean
    ShippingDetailRepository shippingDetailRepository() {
      return Mockito.mock(ShippingDetailRepository.class);
    }

    @Bean
    UserService userService(UserRepository repository) {
      return new UserService(repository);
    }

    @Bean
    UserRepository userRepository() {
      return Mockito.mock(UserRepository.class);
    }

    @Bean
    CacheManager cacheManager() {
      return new ConcurrentMapCacheManager(
          "customers",
          "customer",
          "orders",
          "order",
          "orderItems",
          "orderItem",
          "shippingDetails",
          "shippingDetail",
          "shippingDetailByOrder",
          "analytics",
          "users",
          "user");
    }
  }
}
