package cz.mendelu.ea.utils.response;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class ArrayResponseTest {

  @Test
  void ofUsesDefaultPage() {
    ArrayResponse<String> response = ArrayResponse.of(List.of("a", "b"), value -> value);

    assertThat(response.getItems()).containsExactly("a", "b");
    assertThat(response.getCount()).isEqualTo(2);
    assertThat(response.getPage()).isEqualTo(1);
    assertThat(response.getVersion()).isEqualTo(1);
  }

  @Test
  void ofUsesProvidedPage() {
    ArrayResponse<Integer> response = ArrayResponse.of(List.of("1", "2"), Integer::parseInt, 3);

    assertThat(response.getItems()).containsExactly(1, 2);
    assertThat(response.getCount()).isEqualTo(2);
    assertThat(response.getPage()).isEqualTo(3);
  }

  @Test
  void constructorWithoutPageKeepsDefaultPage() {
    ArrayResponse<String> response = new ArrayResponse<>(List.of("a"), 1, 1);

    assertThat(response.getPage()).isEqualTo(1);
  }
}
