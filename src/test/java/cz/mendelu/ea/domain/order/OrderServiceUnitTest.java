package cz.mendelu.ea.domain.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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

    List<Order> result = service.getOrders(2);

    assertThat(result).extracting(Order::getOrderId).containsExactly("O11", "O12");
    assertThat(service.normalizePage(0)).isEqualTo(1);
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
}
