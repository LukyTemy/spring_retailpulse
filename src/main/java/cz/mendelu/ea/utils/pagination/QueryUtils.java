package cz.mendelu.ea.utils.pagination;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.Locale;

public final class QueryUtils {

  private static final String DIRECTION_DESC = "desc";

  private QueryUtils() {}

  public static boolean matchesSearch(String search, Object... values) {
    if (search == null || search.isBlank()) {
      return true;
    }

    String normalizedSearch = search.trim().toLowerCase(Locale.ROOT);
    for (Object value : values) {
      if (contains(value, normalizedSearch)) {
        return true;
      }
    }
    return false;
  }

  public static boolean contains(Object value, String normalizedSearch) {
    return value != null && value.toString().toLowerCase(Locale.ROOT).contains(normalizedSearch);
  }

  public static Comparator<String> stringComparator() {
    return Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER);
  }

  public static Comparator<Long> longComparator() {
    return Comparator.nullsLast(Comparator.naturalOrder());
  }

  public static Comparator<Integer> intComparator() {
    return Comparator.nullsLast(Comparator.naturalOrder());
  }

  public static Comparator<Double> doubleComparator() {
    return Comparator.nullsLast(Comparator.naturalOrder());
  }

  public static Comparator<LocalDate> dateComparator() {
    return Comparator.nullsLast(Comparator.naturalOrder());
  }

  public static <T> Comparator<T> applyDirection(Comparator<T> comparator, String direction) {
    return DIRECTION_DESC.equalsIgnoreCase(direction) ? comparator.reversed() : comparator;
  }
}
