package cz.mendelu.ea.utils.pagination;

import java.util.List;

public final class Pagination {

  public static final int DEFAULT_PAGE = 1;
  public static final int PAGE_SIZE = 10;

  private Pagination() {}

  public static class PagedResult<T> {
    public final List<T> items;
    public final long totalElements;

    public PagedResult(List<T> items, long totalElements) {
      this.items = items;
      this.totalElements = totalElements;
    }
  }

  public static int normalizePage(int page) {
    return Math.max(page, DEFAULT_PAGE);
  }

  public static <T> List<T> page(List<T> items, int page) {
    int normalizedPage = normalizePage(page);
    long skip = (long) (normalizedPage - 1) * PAGE_SIZE;
    return items.stream().skip(skip).limit(PAGE_SIZE).toList();
  }

  public static <T> PagedResult<T> pageWithCount(List<T> items, int page) {
    int normalizedPage = normalizePage(page);
    long skip = (long) (normalizedPage - 1) * PAGE_SIZE;
    List<T> pagedItems = items.stream().skip(skip).limit(PAGE_SIZE).toList();
    return new PagedResult<>(pagedItems, items.size());
  }
}
