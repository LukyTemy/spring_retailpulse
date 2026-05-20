package cz.mendelu.ea.utils.response;

import java.util.function.Function;

public class ObjectResponse<T> {

  private final T content;

  // Here is place for meta information about content:
  private final int version; // example of meta information

  // factory method
  public static <I, T> ObjectResponse<T> of(I obj, Function<I, T> mapper) {
    int version = 1; // example of meta information
    return new ObjectResponse<>(mapper.apply(obj), version);
  }

  public ObjectResponse(T content, int version) {
    this.content = content;
    this.version = version;
  }

  public T getContent() {
    return content;
  }

  public int getVersion() {
    return version;
  }
}
