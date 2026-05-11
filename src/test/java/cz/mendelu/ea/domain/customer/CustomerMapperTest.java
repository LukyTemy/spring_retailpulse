package cz.mendelu.ea.domain.customer;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class CustomerMapperTest {

  private final CustomerMapper mapper = Mappers.getMapper(CustomerMapper.class);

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
}
