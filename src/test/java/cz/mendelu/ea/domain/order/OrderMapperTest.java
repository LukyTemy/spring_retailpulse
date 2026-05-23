package cz.mendelu.ea.domain.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import cz.mendelu.ea.domain.customer.Customer;
import cz.mendelu.ea.domain.customer.CustomerRepository;
import cz.mendelu.ea.domain.orderitem.OrderItemMapper;
import cz.mendelu.ea.domain.product.Product;
import cz.mendelu.ea.domain.product.ProductRepository;
import cz.mendelu.ea.domain.shippingdetail.ShippingDetailMapper;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.Mockito;

class OrderMapperTest {

  private final OrderMapper mapper = Mappers.getMapper(OrderMapper.class);

  @BeforeEach
  void initMappers() {
    // When MapStruct mappers use componentModel = "spring", the generated mapper
    // expects injected mapper instances. In tests we obtain the mapper via
    // Mappers.getMapper(...) so its nested mapper fields may be null. Set them
    // via reflection to the MapStruct-provided instances so mapping works in tests.
    try {
      java.lang.reflect.Field f = mapper.getClass().getDeclaredField("orderItemMapper");
      f.setAccessible(true);
      f.set(mapper, Mappers.getMapper(OrderItemMapper.class));
    } catch (NoSuchFieldException | IllegalAccessException ignored) {
    }

    try {
      java.lang.reflect.Field f2 = mapper.getClass().getDeclaredField("shippingDetailMapper");
      f2.setAccessible(true);
      f2.set(mapper, Mappers.getMapper(ShippingDetailMapper.class));
    } catch (NoSuchFieldException | IllegalAccessException ignored) {
    }
  }

  @Test
  void toEntityMapsRequestAndResolvesReferences() {
    CustomerRepository customerRepository = Mockito.mock(CustomerRepository.class);
    ProductRepository productRepository = Mockito.mock(ProductRepository.class);

    Customer customer = new Customer("C-1", 30, "Female", "East");
    Product product = new Product();
    product.setProductId("P-1");
    product.setCategory("Electronics");
    when(customerRepository.findById("C-1")).thenReturn(Optional.of(customer));
    when(productRepository.findById("P-1")).thenReturn(Optional.of(product));

    OrderRequest request =
        new OrderRequest(
            "C-1",
            "P-1",
            120.0,
            5.0,
            2,
            "Card",
            LocalDate.parse("2026-01-01"),
            3,
            "No",
            228.0,
            12.0,
            30.0);

    Order order = mapper.toEntity(request, customerRepository, productRepository);

    assertThat(order.getOrderId()).isNull();
    assertThat(order.getCustomer()).isSameAs(customer);
    assertThat(order.getProduct()).isSameAs(product);
    assertThat(order.getPrice()).isEqualTo(120.0);
    assertThat(order.getDiscount()).isEqualTo(5.0);
    assertThat(order.getQuantity()).isEqualTo(2);
    assertThat(order.getPaymentMethod()).isEqualTo("Card");
    assertThat(order.getOrderDate()).isEqualTo(LocalDate.parse("2026-01-01"));
    assertThat(order.getDeliveryTimeDays()).isEqualTo(3);
    assertThat(order.getReturned()).isEqualTo("No");
    assertThat(order.getTotalAmount()).isEqualTo(228.0);
    assertThat(order.getShippingCost()).isEqualTo(12.0);
    assertThat(order.getProfitMargin()).isEqualTo(30.0);
  }

  @Test
  void toResponseMapsEntity() {
    Customer customer = new Customer("C-7", 40, "Male", "North");
    Product product = new Product();
    product.setProductId("P-9");
    product.setCategory("Books");

    Order order = new Order();
    order.setOrderId("O-1");
    order.setCustomer(customer);
    order.setProduct(product);
    order.setPrice(150.0);
    order.setDiscount(0.0);
    order.setQuantity(1);
    order.setPaymentMethod("Cash");
    order.setOrderDate(LocalDate.parse("2026-02-01"));
    order.setDeliveryTimeDays(5);
    order.setReturned("Yes");
    order.setTotalAmount(150.0);
    order.setShippingCost(10.0);
    order.setProfitMargin(25.0);

    OrderResponse response = mapper.toResponse(order);

    assertThat(response.getOrderId()).isEqualTo("O-1");
    assertThat(response.getCustomerId()).isEqualTo("C-7");
    assertThat(response.getProductId()).isEqualTo("P-9");
    assertThat(response.getPrice()).isEqualTo(150.0);
    assertThat(response.getDiscount()).isEqualTo(0.0);
    assertThat(response.getQuantity()).isEqualTo(1);
    assertThat(response.getPaymentMethod()).isEqualTo("Cash");
    assertThat(response.getOrderDate()).isEqualTo(LocalDate.parse("2026-02-01"));
    assertThat(response.getDeliveryTimeDays()).isEqualTo(5);
    assertThat(response.getReturned()).isEqualTo("Yes");
    assertThat(response.getTotalAmount()).isEqualTo(150.0);
    assertThat(response.getShippingCost()).isEqualTo(10.0);
    assertThat(response.getProfitMargin()).isEqualTo(25.0);
  }
}
