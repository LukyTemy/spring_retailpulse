package cz.mendelu.ea.domain.shippingdetail;

import cz.mendelu.ea.domain.order.Order;
import cz.mendelu.ea.domain.order.OrderRepository;
import cz.mendelu.ea.utils.exceptions.NotFoundException;
import java.util.List;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface ShippingDetailMapper {

  @Mapping(target = "shippingDetailId", ignore = true)
  @Mapping(target = "order", source = "orderId", qualifiedByName = "mapOrder")
  ShippingDetail toEntity(ShippingDetailRequest request, @Context OrderRepository orderRepository);

  @Mapping(target = "shippingDetailId", ignore = true)
  @Mapping(target = "order", source = "orderId", qualifiedByName = "mapOrder")
  void updateEntityFromRequest(
      ShippingDetailRequest request,
      @MappingTarget ShippingDetail shippingDetail,
      @Context OrderRepository orderRepository);

  @Mapping(target = "orderId", source = "order.orderId")
  ShippingDetailResponse toResponse(ShippingDetail shippingDetail);

  List<ShippingDetailResponse> toResponseList(List<ShippingDetail> shippingDetails);

  @Named("mapOrder")
  default Order mapOrder(String orderId, @Context OrderRepository orderRepository) {
    return orderRepository.findById(orderId).orElseThrow(NotFoundException::new);
  }
}
