package cz.mendelu.ea.domain.customer;

import cz.mendelu.ea.domain.order.OrderMapper;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(
    componentModel = "spring",
    uses = {OrderMapper.class})
public interface CustomerMapper {

  Customer toEntity(CustomerRequest request);

  void updateEntityFromRequest(CustomerRequest request, @MappingTarget Customer customer);

  @Mapping(target = "orders", source = "orders")
  CustomerResponse toResponse(Customer customer);

  List<CustomerResponse> toResponseList(List<Customer> customers);
}
