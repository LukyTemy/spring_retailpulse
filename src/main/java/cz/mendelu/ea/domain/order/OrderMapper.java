package cz.mendelu.ea.domain.order;

import cz.mendelu.ea.domain.customer.Customer;
import cz.mendelu.ea.domain.customer.CustomerRepository;
import cz.mendelu.ea.domain.orderitem.OrderItemMapper;
import cz.mendelu.ea.domain.product.Product;
import cz.mendelu.ea.domain.product.ProductRepository;
import cz.mendelu.ea.domain.shippingdetail.ShippingDetailMapper;
import cz.mendelu.ea.utils.exceptions.NotFoundException;
import java.util.List;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

@Mapper(
    componentModel = "spring",
    uses = {OrderItemMapper.class, ShippingDetailMapper.class})
public interface OrderMapper {

  @Mapping(target = "orderId", ignore = true)
  @Mapping(target = "customer", source = "customerId", qualifiedByName = "mapCustomer")
  @Mapping(target = "product", source = "productId", qualifiedByName = "mapProduct")
  @Mapping(target = "orderItems", ignore = true)
  @Mapping(target = "shippingDetail", ignore = true)
  Order toEntity(
      OrderRequest request,
      @Context CustomerRepository customerRepository,
      @Context ProductRepository productRepository);

  @Mapping(target = "orderId", ignore = true)
  @Mapping(target = "customer", source = "customerId", qualifiedByName = "mapCustomer")
  @Mapping(target = "product", source = "productId", qualifiedByName = "mapProduct")
  @Mapping(target = "orderItems", ignore = true)
  @Mapping(target = "shippingDetail", ignore = true)
  void updateEntityFromRequest(
      OrderRequest request,
      @MappingTarget Order order,
      @Context CustomerRepository customerRepository,
      @Context ProductRepository productRepository);

  @Mapping(target = "customerId", source = "customer.customerId")
  @Mapping(target = "productId", source = "product.productId")
  @Mapping(target = "orderItems", source = "orderItems")
  @Mapping(target = "shippingDetail", source = "shippingDetail")
  OrderResponse toResponse(Order order);

  List<OrderResponse> toResponseList(List<Order> orders);

  @Named("mapCustomer")
  default Customer mapCustomer(String customerId, @Context CustomerRepository customerRepository) {
    return customerRepository.findById(customerId).orElseThrow(NotFoundException::new);
  }

  @Named("mapProduct")
  default Product mapProduct(String productId, @Context ProductRepository productRepository) {
    return productRepository.findById(productId).orElseThrow(NotFoundException::new);
  }
}
