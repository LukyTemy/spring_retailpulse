package cz.mendelu.ea.domain.customer;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CustomerMapper {

  Customer toEntity(CustomerRequest request);

  void updateEntityFromRequest(CustomerRequest request, @MappingTarget Customer customer);

  CustomerResponse toResponse(Customer customer);

  List<CustomerResponse> toResponseList(List<Customer> customers);
}
