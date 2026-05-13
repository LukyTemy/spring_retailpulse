package cz.mendelu.ea.utils.response;

import java.util.List;
import java.util.function.Function;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ArrayResponse<T> {

  List<T> items;

  // factory method
  public static <I, T> ArrayResponse<T> of(List<I> items, Function<I, T> mapper) {
    return of(items, mapper, 1);
  }

  public static <I, T> ArrayResponse<T> of(List<I> items, Function<I, T> mapper, int page) {
    List<T> responses = items.stream().map(mapper).toList();
    int version = 1; // example of meta information
    return new ArrayResponse<>(responses, responses.size(), page, version);
  }

  // Here is place for meta information about items:

  int count;

  int page;

  int version;

  public ArrayResponse(List<T> items, int count, int version) {
    this(items, count, 1, version);
  }
}
