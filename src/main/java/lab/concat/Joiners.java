package lab.concat;

import java.util.List;
import java.util.StringJoiner;

/**
 * The same comma-separated join written four ways. All of them read the list by index, so they
 * differ only in how they build the result.
 */
public final class Joiners {

  private static final String SEPARATOR = ",";

  private Joiners() {}

  /**
   * Naive concatenation: every iteration copies everything joined so far into a new String. It is
   * written as one expression because {@code result += SEPARATOR + part} would also create a
   * temporary String for the right-hand side.
   */
  public static String naive(List<String> parts) {
    if (parts.isEmpty()) {
      return "";
    }
    String result = parts.getFirst();
    for (int i = 1; i < parts.size(); i++) {
      result = result + SEPARATOR + parts.get(i);
    }
    return result;
  }

  /** Default initial capacity, as most code uses it. */
  public static String stringBuilder(List<String> parts) {
    if (parts.isEmpty()) {
      return "";
    }
    StringBuilder result = new StringBuilder();
    result.append(parts.getFirst());
    for (int i = 1; i < parts.size(); i++) {
      result.append(SEPARATOR).append(parts.get(i));
    }
    return result.toString();
  }

  /** {@link #stringBuilder} with synchronized methods. */
  public static String stringBuffer(List<String> parts) {
    if (parts.isEmpty()) {
      return "";
    }
    StringBuffer result = new StringBuffer();
    result.append(parts.getFirst());
    for (int i = 1; i < parts.size(); i++) {
      result.append(SEPARATOR).append(parts.get(i));
    }
    return result.toString();
  }

  /** Handles the separator and the empty list itself. */
  public static String stringJoiner(List<String> parts) {
    StringJoiner result = new StringJoiner(SEPARATOR);
    for (int i = 0; i < parts.size(); i++) {
      result.add(parts.get(i));
    }
    return result.toString();
  }
}
