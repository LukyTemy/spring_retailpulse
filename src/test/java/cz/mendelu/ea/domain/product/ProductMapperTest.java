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
    assertThat(product.getProductId()).isNull();
  }

  @Test
  void updateEntityFromRequestUpdatesCategory() {
    Product product = new Product();
    product.setProductId("EXISTING-ID");
    product.setCategory("Home");

    mapper.updateEntityFromRequest(new ProductRequest("Books"), product);

    assertThat(product.getProductId()).isEqualTo("EXISTING-ID");
    assertThat(product.getCategory()).isEqualTo("Books");
  }
}
