package lab.concat;

import static java.nio.charset.StandardCharsets.ISO_8859_1;
import static java.nio.charset.StandardCharsets.US_ASCII;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class JoinersTest {

  static Stream<List<String>> inputs() {
    return Stream.of(
        List.of(),
        List.of(""),
        List.of("a"),
        List.of("", "a", ""),
        List.of("a", "b", "c"),
        List.of("café", "東京"),
        Parts.words(1000),
        Parts.japaneseWithEmoji(1000));
  }

  @ParameterizedTest
  @MethodSource("inputs")
  void allJoinersMatchStringJoin(List<String> parts) {
    String expected = String.join(",", parts);

    assertAll(
        () -> assertEquals(expected, Joiners.naive(parts)),
        () -> assertEquals(expected, Joiners.stringBuilder(parts)),
        () -> assertEquals(expected, Joiners.stringBuffer(parts)),
        () -> assertEquals(expected, Joiners.stringJoiner(parts)),
        () -> assertEquals(expected, Joiners.stringBuilderPresized(parts)),
        () -> assertEquals(expected, Joiners.stringJoin(parts)),
        () -> assertEquals(expected, Joiners.collectorsJoining(parts)));
  }

  @Test
  void bothWordListsHaveTheSameLengthsButDifferentEncodings() {
    List<String> ascii = Parts.words(1000);
    List<String> japanese = Parts.japaneseWithEmoji(1000);

    assertEquals(
        ascii.stream().map(String::length).toList(),
        japanese.stream().map(String::length).toList());
    assertTrue(ascii.stream().allMatch(US_ASCII.newEncoder()::canEncode));
    assertTrue(japanese.stream().noneMatch(ISO_8859_1.newEncoder()::canEncode));
  }
}
