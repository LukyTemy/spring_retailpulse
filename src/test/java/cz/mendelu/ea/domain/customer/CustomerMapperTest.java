package cz.mendelu.ea.domain.customer;

import static org.assertj.core.api.Assertions.assertThat;

import cz.mendelu.ea.domain.order.Order;
import cz.mendelu.ea.domain.order.OrderMapper;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class CustomerMapperTest {

  private final CustomerMapper mapper = Mappers.getMapper(CustomerMapper.class);

  @BeforeEach
  void initMappers() {
    try {
      OrderMapper ord = Mappers.getMapper(OrderMapper.class);

      try {
        java.lang.reflect.Field f1 = ord.getClass().getDeclaredField("orderItemMapper");
        f1.setAccessible(true);
        f1.set(ord, Mappers.getMapper(cz.mendelu.ea.domain.orderitem.OrderItemMapper.class));
      } catch (NoSuchFieldException | IllegalAccessException ignored) {
      }

      try {
        java.lang.reflect.Field f2 = ord.getClass().getDeclaredField("shippingDetailMapper");
        f2.setAccessible(true);
        f2.set(
            ord, Mappers.getMapper(cz.mendelu.ea.domain.shippingdetail.ShippingDetailMapper.class));
      } catch (NoSuchFieldException | IllegalAccessException ignored) {
      }

      java.lang.reflect.Field f = mapper.getClass().getDeclaredField("orderMapper");
      f.setAccessible(true);
      f.set(mapper, ord);
    } catch (NoSuchFieldException | IllegalAccessException ignored) {
    }
  }

  @Test
  void toEntityMapsRequestFields() {
    CustomerRequest request = new CustomerRequest(28, "Female", "North");

    Customer customer = mapper.toEntity(request);

    assertThat(customer.getAge()).isEqualTo(28);
    assertThat(customer.getGender()).isEqualTo("Female");
    assertThat(customer.getRegion()).isEqualTo("North");
  }

  @Test
  void updateEntityFromRequestOverwritesMutableFields() {
    Customer customer = new Customer("C-1", 20, "Male", "West");
    CustomerRequest request = new CustomerRequest(21, "Female", "South");

    mapper.updateEntityFromRequest(request, customer);

    assertThat(customer.getCustomerId()).isEqualTo("C-1");
    assertThat(customer.getAge()).isEqualTo(21);
    assertThat(customer.getGender()).isEqualTo("Female");
    assertThat(customer.getRegion()).isEqualTo("South");
  }

  @Test
  void toResponseMapsEntityFields() {
    Customer customer = new Customer("C-5", 35, "Male", "Central");

    CustomerResponse response = mapper.toResponse(customer);

    assertThat(response.getCustomerId()).isEqualTo("C-5");
    assertThat(response.getAge()).isEqualTo(35);
    assertThat(response.getGender()).isEqualTo("Male");
    assertThat(response.getRegion()).isEqualTo("Central");
  }

  @Test
  void toResponseMapsOrders() {
    Customer customer = new Customer("C-10", 45, "Male", "South");

    Order order = new Order();
    order.setOrderId("O-10");
    order.setOrderDate(LocalDate.parse("2026-03-01"));
    order.setTotalAmount(199.99);
    order.setCustomer(customer);

    customer.setOrders(List.of(order));

    CustomerResponse response = mapper.toResponse(customer);

    assertThat(response.getOrders()).isNotNull();
    assertThat(response.getOrders()).hasSize(1);
    assertThat(response.getOrders().get(0).getOrderId()).isEqualTo("O-10");
    assertThat(response.getOrders().get(0).getTotalAmount()).isEqualTo(199.99);
  }
}
