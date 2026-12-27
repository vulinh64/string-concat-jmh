package lab.concat;

import java.util.List;
import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

/** Joins a list of words. Scores are per whole join, not per word. Run with {@code -prof gc}. */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(2)
public class StringConcatBenchmark {

  /** Which words to join. */
  public enum Text {
    /** One byte per char. */
    ASCII,
    /** Two bytes per char, same lengths as {@link #ASCII}. */
    JAPANESE_EMOJI
  }

  @Param public Text text;

  @Param({"10", "100", "1000", "10000"})
  public int count;

  private List<String> parts;

  @Setup
  public void setup() {
    parts =
        switch (text) {
          case ASCII -> Parts.words(count);
          case JAPANESE_EMOJI -> Parts.japaneseWithEmoji(count);
        };
  }

  @Benchmark
  public String naive() {
    return Joiners.naive(parts);
  }

  @Benchmark
  public String stringBuilder() {
    return Joiners.stringBuilder(parts);
  }

  @Benchmark
  public String stringBuffer() {
    return Joiners.stringBuffer(parts);
  }

  @Benchmark
  public String stringJoiner() {
    return Joiners.stringJoiner(parts);
  }

  @Benchmark
  public String stringBuilderPresized() {
    return Joiners.stringBuilderPresized(parts);
  }

  @Benchmark
  public String stringJoin() {
    return Joiners.stringJoin(parts);
  }

  @Benchmark
  public String collectorsJoining() {
    return Joiners.collectorsJoining(parts);
  }
}
