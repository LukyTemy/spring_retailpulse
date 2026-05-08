package cz.mendelu.ea.domain.product;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class ProductMapperTest {

  private final ProductMapper mapper = Mappers.getMapper(ProductMapper.class);

  @Test
  void toEntityMapsRequest() {
    ProductRequest request = new ProductRequest("Electronics");

    Product product = mapper.toEntity(request);

    assertThat(product.getCategory()).isEqualTo("Electronics");
  }

  @Test
  void updateEntityFromRequestUpdatesCategory() {
    Product product = new Product();
    product.setProductId("P-1");
    product.setCategory("Home");

    mapper.updateEntityFromRequest(new ProductRequest("Books"), product);

    assertThat(product.getProductId()).isEqualTo("P-1");
    assertThat(product.getCategory()).isEqualTo("Books");
  }

  @Test
  void toResponseMapsEntity() {
    Product product = new Product();
    product.setProductId("P-9");
    product.setCategory("Fashion");

    ProductResponse response = mapper.toResponse(product);

    assertThat(response.getProductId()).isEqualTo("P-9");
    assertThat(response.getCategory()).isEqualTo("Fashion");
  }
}
