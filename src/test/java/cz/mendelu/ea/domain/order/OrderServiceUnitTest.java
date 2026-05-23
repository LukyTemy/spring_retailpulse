package cz.mendelu.ea.domain.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cz.mendelu.ea.domain.customer.Customer;
import cz.mendelu.ea.domain.product.Product;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class OrderServiceUnitTest {

  private final OrderRepository repository = Mockito.mock(OrderRepository.class);
  private final OrderService service = new OrderService(repository);

  @Test
  void getAllOrdersReturnsCollectedIterable() {
    Order o1 = new Order();
    o1.setOrderId("O1");
    Order o2 = new Order();
    o2.setOrderId("O2");
    when(repository.findAll()).thenReturn(List.of(o1, o2));

    List<Order> result = service.getAllOrders();

    assertThat(result).containsExactly(o1, o2);
    verify(repository).findAll();
  }

  @Test
  void getOrdersReturnsRequestedPage() {
    when(repository.findAll()).thenReturn(orders(12));

    List<Order> result = service.getOrders(2, null, "orderId", "asc").items;

    assertThat(result).extracting(Order::getOrderId).containsExactly("O11", "O12");
    assertThat(service.normalizePage(0)).isEqualTo(1);
    verify(repository).findAll();
  }

  @Test
  void getOrdersSearchesByOrderCustomerProductPaymentAndReturned() {
    Customer customer = new Customer("C1", 30, "Female", "Central");
    Product product = new Product();
    product.setProductId("P1");
    product.setCategory("Electronics");

    Order o1 = order("ORD-1", customer, product, "Card", "No");
    Order o2 = order("ORD-2", new Customer("C2", 45, "Male", "East"), null, "Cash", "Yes");
    when(repository.findAll()).thenReturn(List.of(o1, o2));

    List<Order> customerResult = service.getOrders(1, "C1", "orderId", "asc").items;
    List<Order> categoryResult = service.getOrders(1, "electro", "orderId", "asc").items;
    List<Order> returnedResult = service.getOrders(1, "yes", "orderId", "asc").items;

    assertThat(customerResult).containsExactly(o1);
    assertThat(categoryResult).containsExactly(o1);
    assertThat(returnedResult).containsExactly(o2);
    verify(repository, Mockito.times(3)).findAll();
  }

  @Test
  void getOrdersSortsByTotalAmountDescending() {
    Order o1 = new Order();
    o1.setOrderId("O1");
    o1.setTotalAmount(100.0);
    Order o2 = new Order();
    o2.setOrderId("O2");
    o2.setTotalAmount(250.0);
    Order o3 = new Order();
    o3.setOrderId("O3");
    o3.setTotalAmount(50.0);
    when(repository.findAll()).thenReturn(List.of(o1, o2, o3));

    List<Order> result = service.getOrders(1, null, "totalAmount", "desc").items;

    assertThat(result).extracting(Order::getOrderId).containsExactly("O2", "O1", "O3");
    verify(repository).findAll();
  }

  @Test
  void getOrdersSortsByPaymentMethodAscending() {
    Order o1 = new Order();
    o1.setOrderId("O1");
    o1.setPaymentMethod("Card");
    Order o2 = new Order();
    o2.setOrderId("O2");
    o2.setPaymentMethod("Bank");
    when(repository.findAll()).thenReturn(List.of(o1, o2));

    List<Order> result = service.getOrders(1, null, "paymentMethod", "asc").items;

    assertThat(result).extracting(Order::getOrderId).containsExactly("O2", "O1");
    verify(repository).findAll();
  }

  @Test
  void getOrderDelegatesToRepository() {
    Order order = new Order();
    order.setOrderId("O9");
    when(repository.findDetailedById("O9")).thenReturn(Optional.of(order));

    Optional<Order> result = service.getOrder("O9");

    assertThat(result).contains(order);
    verify(repository).findDetailedById("O9");
  }

  @Test
  void createOrderSavesEntity() {
    Order order = new Order();
    when(repository.save(order)).thenReturn(order);

    Order result = service.createOrder(order);

    assertThat(result).isSameAs(order);
    verify(repository).save(order);
  }

  @Test
  void updateOrderSetsIdAndSavesEntity() {
    Order order = new Order();
    when(repository.save(order)).thenReturn(order);

    Order result = service.updateOrder("O10", order);

    assertThat(result.getOrderId()).isEqualTo("O10");
    verify(repository).save(order);
  }

  @Test
  void deleteOrderDelegatesToRepository() {
    when(repository.existsById("O11")).thenReturn(true);

    service.deleteOrder("O11");

    verify(repository).deleteById("O11");
  }

  private List<Order> orders(int count) {
    return java.util.stream.IntStream.rangeClosed(1, count)
        .mapToObj(
            number -> {
              Order order = new Order();
              order.setOrderId(String.format("O%02d", number));
              return order;
            })
        .toList();
  }

  private Order order(
      String id, Customer customer, Product product, String paymentMethod, String returned) {
    Order order = new Order();
    order.setOrderId(id);
    order.setCustomer(customer);
    order.setProduct(product);
    order.setPaymentMethod(paymentMethod);
    order.setReturned(returned);
    return order;
  }
}
