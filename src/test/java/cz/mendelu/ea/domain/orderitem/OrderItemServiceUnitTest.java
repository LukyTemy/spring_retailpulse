package cz.mendelu.ea.domain.orderitem;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cz.mendelu.ea.domain.order.Order;
import cz.mendelu.ea.domain.product.Product;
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

    List<OrderItem> result = service.getOrderItems(2, null, "orderItemId", "asc");

    assertThat(result).extracting(OrderItem::getOrderItemId).containsExactly(11L, 12L);
    assertThat(service.normalizePage(0)).isEqualTo(1);
    verify(repository).findAll();
  }

  @Test
  void getOrderItemsSearchesByItemOrderProductAndCategory() {
    Order order = new Order();
    order.setOrderId("O1");
    Product product = new Product();
    product.setProductId("P1");
    product.setCategory("Electronics");
    OrderItem item1 = orderItem(1L, order, product);
    OrderItem item2 = orderItem(2L, null, null);
    when(repository.findAll()).thenReturn(List.of(item1, item2));

    List<OrderItem> orderResult = service.getOrderItems(1, "O1", "orderItemId", "asc");
    List<OrderItem> categoryResult = service.getOrderItems(1, "electro", "orderItemId", "asc");
    List<OrderItem> itemIdResult = service.getOrderItems(1, "2", "orderItemId", "asc");

    assertThat(orderResult).containsExactly(item1);
    assertThat(categoryResult).containsExactly(item1);
    assertThat(itemIdResult).containsExactly(item2);
    verify(repository, Mockito.times(3)).findAll();
  }

  @Test
  void getOrderItemsSortsByQuantityDescending() {
    OrderItem item1 = new OrderItem();
    item1.setOrderItemId(1L);
    item1.setQuantity(2);
    OrderItem item2 = new OrderItem();
    item2.setOrderItemId(2L);
    item2.setQuantity(5);
    OrderItem item3 = new OrderItem();
    item3.setOrderItemId(3L);
    item3.setQuantity(1);
    when(repository.findAll()).thenReturn(List.of(item1, item2, item3));

    List<OrderItem> result = service.getOrderItems(1, null, "quantity", "desc");

    assertThat(result).extracting(OrderItem::getOrderItemId).containsExactly(2L, 1L, 3L);
    verify(repository).findAll();
  }

  @Test
  void getOrderItemsSortsByTotalAmountAscending() {
    OrderItem item1 = new OrderItem();
    item1.setOrderItemId(1L);
    item1.setTotalAmount(120.0);
    OrderItem item2 = new OrderItem();
    item2.setOrderItemId(2L);
    item2.setTotalAmount(50.0);
    when(repository.findAll()).thenReturn(List.of(item1, item2));

    List<OrderItem> result = service.getOrderItems(1, null, "totalAmount", "asc");

    assertThat(result).extracting(OrderItem::getOrderItemId).containsExactly(2L, 1L);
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
    when(repository.existsById(44L)).thenReturn(true);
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

  private OrderItem orderItem(Long id, Order order, Product product) {
    OrderItem item = new OrderItem();
    item.setOrderItemId(id);
    item.setOrder(order);
    item.setProduct(product);
    return item;
  }
}
