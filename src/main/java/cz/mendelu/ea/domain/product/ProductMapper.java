package cz.mendelu.ea.domain.product;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ProductMapper {

  Product toEntity(ProductRequest request);

  void updateEntityFromRequest(ProductRequest request, @MappingTarget Product product);

  ProductResponse toResponse(Product product);

  List<ProductResponse> toResponseList(List<Product> products);
}
