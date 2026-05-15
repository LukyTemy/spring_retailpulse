package cz.mendelu.ea.utils.pagination;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class PaginationTest {

  @Test
  void pageReturnsFirstTenItems() {
    List<Integer> result = Pagination.page(numbers(12), 1);

    assertThat(result).containsExactly(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
  }

  @Test
  void pageReturnsRequestedPage() {
    List<Integer> result = Pagination.page(numbers(12), 2);

    assertThat(result).containsExactly(11, 12);
  }

  @Test
  void pageNormalizesInvalidPageToFirstPage() {
    List<Integer> result = Pagination.page(numbers(3), 0);

    assertThat(result).containsExactly(1, 2, 3);
    assertThat(Pagination.normalizePage(-3)).isEqualTo(1);
  }

  private List<Integer> numbers(int count) {
    return java.util.stream.IntStream.rangeClosed(1, count).boxed().toList();
  }
}
