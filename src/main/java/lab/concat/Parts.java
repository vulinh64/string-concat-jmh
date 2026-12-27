package lab.concat;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

/** Input for the joins, the same on every run. */
public final class Parts {

  private static final long SEED = 42;
  private static final int MIN_LENGTH = 4;
  private static final int MAX_LENGTH = 12;

  /** First sentence of the preamble of the Constitution of Japan, in its original spelling. */
  private static final String PREAMBLE =
      "日本国民は、正当に選挙された国会における代表者を通じて行動し、"
          + "われらとわれらの子孫のために、諸国民との協和による成果と、"
          + "わが国全土にわたつて自由のもたらす恵沢を確保し、"
          + "政府の行為によつて再び戦争の惨禍が起ることのないやうにすることを決意し、"
          + "ここに主権が国民に存することを宣言し、この憲法を確定する。";

  private static final List<String> EMOJI = List.of("😀", "🎉", "🚀", "🍣", "🗾");
  private static final int EMOJI_EVERY = 4;

  private Parts() {}

  /** Returns {@code count} random lowercase words of 4 to 12 letters. */
  public static List<String> words(int count) {
    Random random = new Random(SEED);
    return IntStream.range(0, count).mapToObj(_ -> word(random)).toList();
  }

  /**
   * Returns consecutive slices of the preamble, starting over at its end; every fourth one ends with
   * an emoji. Each has the same {@code length()} as the word at that index in {@link #words}, so the
   * two lists differ only in encoding: these need two bytes per char instead of one.
   */
  public static List<String> japaneseWithEmoji(int count) {
    List<String> words = words(count);
    List<String> result = new ArrayList<>(count);
    int start = 0;
    for (int i = 0; i < count; i++) {
      String emoji = i % EMOJI_EVERY == 0 ? EMOJI.get(i / EMOJI_EVERY % EMOJI.size()) : "";
      int length = words.get(i).length() - emoji.length();
      result.add(preambleSlice(start, length) + emoji);
      start += length;
    }
    return List.copyOf(result);
  }

  private static String preambleSlice(int start, int length) {
    StringBuilder slice = new StringBuilder(length);
    for (int i = start; i < start + length; i++) {
      slice.append(PREAMBLE.charAt(i % PREAMBLE.length()));
    }
    return slice.toString();
  }

  private static String word(Random random) {
    char[] letters = new char[random.nextInt(MIN_LENGTH, MAX_LENGTH + 1)];
    for (int i = 0; i < letters.length; i++) {
      letters[i] = (char) random.nextInt('a', 'z' + 1);
    }
    return new String(letters);
  }
}
