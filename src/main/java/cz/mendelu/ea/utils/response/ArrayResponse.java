package cz.mendelu.ea.utils.response;

import java.util.List;
import java.util.function.Function;

public class ArrayResponse<T> {

  private final List<T> items;

  // Here is place for meta information about items:
  private final int count;

  private final int page;

  private final int version;

  // factory method
  public static <I, T> ArrayResponse<T> of(List<I> items, Function<I, T> mapper) {
    return of(items, mapper, 1);
  }

  public static <I, T> ArrayResponse<T> of(List<I> items, Function<I, T> mapper, int page) {
    List<T> responses = items.stream().map(mapper).toList();
    int version = 1; // example of meta information
    return new ArrayResponse<>(responses, responses.size(), page, version);
  }

  public ArrayResponse(List<T> items, int count, int page, int version) {
    this.items = items;
    this.count = count;
    this.page = page;
    this.version = version;
  }

  public ArrayResponse(List<T> items, int count, int version) {
    this(items, count, 1, version);
  }

  public List<T> getItems() {
    return items;
  }

  public int getCount() {
    return count;
  }

  public int getPage() {
    return page;
  }

  public int getVersion() {
    return version;
  }
}
