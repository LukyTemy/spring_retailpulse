package cz.mendelu.ea.domain.product;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ProductMapper {

  @Mapping(target = "productId", ignore = true)
  @Mapping(target = "orders", ignore = true)
  @Mapping(target = "orderItems", ignore = true)
  Product toEntity(ProductRequest request);

  @Mapping(target = "productId", ignore = true)
  @Mapping(target = "orders", ignore = true)
  @Mapping(target = "orderItems", ignore = true)
  void updateEntityFromRequest(ProductRequest request, @MappingTarget Product product);

  ProductResponse toResponse(Product product);

  List<ProductResponse> toResponseList(List<Product> products);
}
