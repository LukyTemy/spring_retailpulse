package cz.mendelu.ea.domain.product;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ProductResponse {

  @NotNull private String productId;
  @NotNull private String category;

  public ProductResponse(Product product) {
    this.productId = product.getProductId();
    this.category = product.getCategory();
  }
}
