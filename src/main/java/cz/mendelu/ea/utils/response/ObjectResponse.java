package cz.mendelu.ea.utils.response;

import java.util.function.Function;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ObjectResponse<T> {

  T content;

  // factory method
  public static <I, T> ObjectResponse<T> of(I obj, Function<I, T> mapper) {
    int version = 1; // example of meta information
    return new ObjectResponse<>(mapper.apply(obj), version);
  }

  // Here is place for meta information about content:

  int version; // example of meta information
}
