package cz.mendelu.ea.domain.orderitem;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class OrderItemServiceUnitTest {

  private final OrderItemRepository repository = Mockito.mock(OrderItemRepository.class);
  private final OrderItemService service = new OrderItemService(repository);

  @Test
  void getAllOrderItemsReturnsCollectedIterable() {
    OrderItem item1 = new OrderItem();
    item1.setOrderItemId(1L);
    OrderItem item2 = new OrderItem();
    item2.setOrderItemId(2L);
    when(repository.findAll()).thenReturn(List.of(item1, item2));

    List<OrderItem> result = service.getAllOrderItems();

    assertThat(result).containsExactly(item1, item2);
    verify(repository).findAll();
  }

  @Test
  void getOrderItemsReturnsRequestedPage() {
    when(repository.findAll()).thenReturn(orderItems(12));

    List<OrderItem> result = service.getOrderItems(2);

    assertThat(result).extracting(OrderItem::getOrderItemId).containsExactly(11L, 12L);
    assertThat(service.normalizePage(0)).isEqualTo(1);
    verify(repository).findAll();
  }

  @Test
  void getOrderItemDelegatesToRepository() {
    OrderItem item = new OrderItem();
    item.setOrderItemId(10L);
    when(repository.findDetailedById(10L)).thenReturn(Optional.of(item));

    Optional<OrderItem> result = service.getOrderItem(10L);

    assertThat(result).contains(item);
    verify(repository).findDetailedById(10L);
  }

  @Test
  void createOrderItemSavesEntity() {
    OrderItem item = new OrderItem();
    when(repository.save(item)).thenReturn(item);

    OrderItem result = service.createOrderItem(item);

    assertThat(result).isSameAs(item);
    verify(repository).save(item);
  }

  @Test
  void updateOrderItemSetsIdAndSavesEntity() {
    OrderItem item = new OrderItem();
    when(repository.save(item)).thenReturn(item);

    OrderItem result = service.updateOrderItem(33L, item);

    assertThat(result.getOrderItemId()).isEqualTo(33L);
    verify(repository).save(item);
  }

  @Test
  void deleteOrderItemDelegatesToRepository() {
    service.deleteOrderItem(44L);

    verify(repository).deleteById(44L);
  }

  private List<OrderItem> orderItems(int count) {
    return java.util.stream.IntStream.rangeClosed(1, count)
        .mapToObj(
            number -> {
              OrderItem item = new OrderItem();
              item.setOrderItemId((long) number);
              return item;
            })
        .toList();
  }
}
