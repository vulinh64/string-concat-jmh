# Which way of joining Strings in a loop is fastest?

> **TL;DR:** Use `StringBuilder`, or `StringJoiner` / `String.join` when there is a separator. Naive
> `+` in a loop is only 25% slower for 10 words, but 5× slower for 100 and 184× slower for 10,000,
> because every step copies the whole result again. `StringBuffer` was as fast as `StringBuilder` on
> one thread with ASCII text, but gives no benefit there.
>
> With [Japanese text and emoji](#japanese-text-and-emoji), the advice is the same. Naive `+` takes
> about twice as long for 100 words or more, and `StringBuffer` becomes much slower than
> `StringBuilder` on some short joins.
>
> [Follow-up runs](#follow-up-preset-capacity-stringjoin-and-collectorsjoining): an exact initial capacity
> always saves memory, but saves clear time only for short joins. `String.join` is up to 56% slower than
> `StringBuilder` with ASCII, and faster with Japanese and emoji. With
> [two threads](#two-threads), naive `+` falls even further behind.

## What was measured

[`Joiners`](src/main/java/lab/concat/Joiners.java) joins a list of words with a comma. The main runs compare four ways:

- `naive`: `result = result + SEPARATOR + part` in a loop.
- `stringBuilder`: `append` in a loop, default initial capacity.
- `stringBuffer`: the same with `StringBuffer`.
- `stringJoiner`: `add` in a loop; it handles the separator itself.

Three more were added in a [follow-up](#follow-up-preset-capacity-stringjoin-and-collectorsjoining):
`stringBuilderPresized`, `stringJoin` and `collectorsJoining`.

All of them include the separator, because joining with one is what `StringJoiner` is for. The words are
random lowercase letters, 4 to 12 long, from a fixed seed; a [second list](#japanese-text-and-emoji)
uses Japanese and emoji. The tests check all of them against
`String.join`.

## Results: ASCII

Time per whole join. Lower is better.

| Words | Result length | `naive` | `stringBuilder` | `stringBuffer` | `stringJoiner` |
|---:|---:|---:|---:|---:|---:|
| 10 | 88 | 115.6 ± 0.8 ns | 92.5 ± 0.4 ns | 95.5 ± 1.2 ns | **83.6 ± 0.3 ns** |
| 100 | 903 | 3.63 ± 0.06 µs | 0.729 ± 0.002 µs | **0.710 ± 0.008 µs** | 0.851 ± 0.010 µs |
| 1,000 | 9,090 | 320 ± 1 µs | 7.44 ± 0.26 µs | **7.37 ± 0.32 µs** | 13.7 ± 0.2 µs |
| 10,000 | 90,358 | 37,205 ± 133 µs | **202 ± 2 µs** | 202 ± 4 µs | 244 ± 2 µs |

Memory allocated per join:

| Words | `naive` | `stringBuilder` | `stringBuffer` | `stringJoiner` |
|---:|---:|---:|---:|---:|
| 10 | 840 B | 464 B | 464 B | **256 B** |
| 100 | 49.7 kB | 3.3 kB | 3.3 kB | **2.0 kB** |
| 1,000 | 4.6 MB | 27.7 kB | 27.7 kB | **17.4 kB** |
| 10,000 | 452 MB | 386 kB | 386 kB | **222 kB** |

Raw JMH output: [results](results/2026-12-27-jdk25.json).

## Reading the results

1. **Naive concatenation grows with the square of the length.** Strings can't change, so each step
   makes a new one and copies everything so far. Ten times more words means about 100 times more
   copying: building a 90 kB string from 10,000 words allocates 452 MB.
2. **`StringBuffer` and `StringBuilder` are equal here.** The differences are 3% or less and go both
   ways. The same holds with [two threads](#two-threads), each with its own buffer. Sharing a `StringBuffer` between threads wasn't measured.
3. **`StringJoiner` always allocates the least of these four.** It keeps references to the words and builds the text
   once, in `toString()`, while a builder's buffer has to grow and is then copied into the String.
4. **`StringJoiner` isn't always the fastest.** It won at 10 words, but was 17% slower than
   `StringBuilder` at 100, 85% slower at 1,000 and 21% slower at 10,000. The reason wasn't
   investigated.

## Japanese text and emoji

The second list is the first sentence of the preamble of the Constitution of Japan, cut into short
pieces and repeated as needed, with an emoji ending every fourth piece:

> 日本国民は、正当に選😀 · 挙された · 国会におけ · る代表者を通じて行 · 動し、わ🎉

These are slices, not real words. Each has the same `length()` as the ASCII word in the same place, so
the results have the same number of `char`s. Java stores Latin-1 text, which includes ASCII, in one byte
per `char`, and any String with a character outside it in two.

Time per whole join, and the change from ASCII:

| Words | `naive` | `stringBuilder` | `stringBuffer` | `stringJoiner` |
|---:|---:|---:|---:|---:|
| 10 | 181 ± 6 ns (1.6×) | 151 ± 10 ns (1.6×) | 409 ± 2 ns (4.3×) | **99 ± 1 ns** (1.2×) |
| 100 | 7.48 ± 0.04 µs (2.1×) | 1.16 ± 0.10 µs (1.6×) | about 1.1 or 4.0 µs, see below | **1.06 ± <0.01 µs** (1.2×) |
| 1,000 | 643 ± 3 µs (2.0×) | **11.1 ± 0.5 µs** (1.5×) | 11.9 ± 0.1 µs (1.6×) | 11.8 ± 0.8 µs (0.9×) |
| 10,000 | 77,129 ± 265 µs (2.1×) | 252 ± 1 µs (1.2×) | 258 ± 2 µs (1.3×) | **220 ± 11 µs** (0.9×) |

Memory allocated per join:

| Words | `naive` | `stringBuilder` | `stringBuffer` | `stringJoiner` |
|---:|---:|---:|---:|---:|
| 10 | 1.3 kB | 0.9 kB | 0.9 kB | **0.3 kB** |
| 100 | 95.1 kB | 6.6 kB | 6.6 kB | **2.9 kB** |
| 1,000 | 9.2 MB | 55.2 kB | 55.2 kB | **26.5 kB** |
| 10,000 | 904 MB | 771 kB | 771 kB | **312 kB** |

- **Naive `+` suffers most.** Nearly all its work is copying text, and there are twice as many bytes to
  copy. From 100 words up, both time and memory double.
- **`StringJoiner` compares better than with ASCII.** It was clearly fastest at 10 and 10,000 words, and
  about level with `StringBuilder` at 100 and 1,000. Its memory grows by 34–52% rather than
  doubling, because its array of references to the words stays the same size.
- **`StringJoiner` was faster than with ASCII at 1,000 and 10,000 words.** That is unexpected, and the
  reason wasn't investigated.
- **`StringBuffer` is no longer a safe equal of `StringBuilder`.** At 10 words it was 2.7× slower in every
  JVM. At 100 words, 5 of 8 JVMs took about 1.1 µs and the other 3 about 4.0 µs, each steady from one
  iteration to the next. That suggests the JIT compiles it differently from run to run, but this wasn't
  confirmed.

`stringBuilder` and `stringBuffer` at 10 and 100 words come from a rerun with 8 forks × 3 iterations,
because 2 forks disagreed too much. A recheck of ASCII at 1,000 words was within about 1% of the results
above.

Raw JMH output: [main run](results/2026-12-27-jdk25-japanese-emoji.json),
[8-fork rerun](results/2026-12-27-jdk25-japanese-emoji-8-forks.json).

## Follow-up: preset capacity, `String.join` and `Collectors.joining`

4 forks × 5 iterations. `stringBuilder` and `stringJoiner` were rerun as controls and came within 7% of the
results above. `stringBuilderPresized` adds up the lengths first, and that is part of its time.

Time per whole join:

| Text | Words | `stringBuilder` | `stringBuilderPresized` | `stringJoiner` | `stringJoin` | `collectorsJoining` |
|---|---:|---:|---:|---:|---:|---:|
| ASCII | 10 | 93.4 ± 0.2 ns | **69.6 ± 0.7 ns** | 84.0 ± 0.1 ns | 120.0 ± 0.2 ns | 179.6 ± 1.3 ns |
| | 100 | 0.726 ± 0.003 µs | **0.665 ± 0.004 µs** | 0.859 ± 0.006 µs | 1.136 ± 0.008 µs | 1.527 ± 0.009 µs |
| | 1,000 | **7.65 ± 0.13 µs** | 8.00 ± 0.22 µs | 13.6 ± 0.1 µs | 11.8 ± <0.1 µs | 15.1 ± 0.3 µs |
| | 10,000 | 204 ± 1 µs | **194 ± 8 µs** | 242 ± 2 µs | 220 ± 1 µs | 258 ± 4 µs |
| Japanese, emoji | 10 | 155 ± 10 ns | 100 ± 5 ns | 101 ± 1 ns | **98 ± 1 ns** | 155 ± 1 ns |
| | 100 | 1.08 ± 0.02 µs | 1.03 ± 0.04 µs | 1.00 ± 0.01 µs | **0.86 ± <0.01 µs** | 1.37 ± 0.05 µs |
| | 1,000 | 11.4 ± 0.1 µs | 11.4 ± 0.5 µs | 11.9 ± 0.3 µs | **10.2 ± <0.1 µs** | 13.3 ± 0.1 µs |
| | 10,000 | 253 ± 1 µs | 239 ± 3 µs | 230 ± 1 µs | **215 ± 2 µs** | 240 ± 1 µs |

Memory allocated per join:

| Text | Words | `stringBuilder` | `stringBuilderPresized` | `stringJoiner` | `stringJoin` | `collectorsJoining` |
|---|---:|---:|---:|---:|---:|---:|
| ASCII | 10 | 464 B | **232 B** | 256 B | 256 B | 472 B |
| | 100 | 3.3 kB | **1.9 kB** | 2.0 kB | 2.0 kB | 2.2 kB |
| | 1,000 | 27.7 kB | 18.2 kB | **17.4 kB** | **17.4 kB** | 17.6 kB |
| | 10,000 | 386 kB | **181 kB** | 222 kB | 222 kB | 222 kB |
| Japanese, emoji | 10 | 866 B | 512 B | **344 B** | **344 B** | 560 B |
| | 100 | 6.6 kB | 4.6 kB | **2.9 kB** | **2.9 kB** | 3.1 kB |
| | 1,000 | 55.2 kB | 45.5 kB | **26.5 kB** | **26.5 kB** | 26.7 kB |
| | 10,000 | 771 kB | 452 kB | **312 kB** | **312 kB** | **312 kB** |

- With ASCII, the exact capacity saves 34–53% of the memory. It is 25% faster at 10 words and 8% at 100. At
  1,000 and 10,000 words, the gap is about as large as the one between forks.
- `String.join` is 8–56% slower than `StringBuilder` with ASCII, and 11–37% faster with Japanese and emoji.
- At 10 ASCII words, `String.join` and `Collectors.joining` are slower than `naive` (116 ns). From 100 words
  up, they are far ahead of it.

Raw JMH output: [results](results/2026-12-27-jdk25-presized-and-join.json).

## Two threads

ASCII, 2 forks × 5 iterations, `-t 2`, each thread joining into its own String. Time per join, and the change
from one thread:

| Words | `naive` | `stringBuilder` | `stringBuffer` | `stringJoiner` |
|---:|---:|---:|---:|---:|
| 10 | 142 ± 3 ns (1.2×) | 113 ± 1 ns (1.2×) | 118 ± 1 ns (1.2×) | **102 ± 2 ns** (1.2×) |
| 100 | 5.58 ± 0.02 µs (1.5×) | 0.864 ± 0.014 µs (1.2×) | **0.846 ± 0.009 µs** (1.2×) | 0.989 ± 0.017 µs (1.2×) |
| 1,000 | 521 ± 13 µs (1.6×) | **8.38 ± 0.21 µs** (1.1×) | 8.44 ± 0.10 µs (1.1×) | 14.9 ± 0.2 µs (1.1×) |
| 10,000 | 52,421 ± 317 µs (1.4×) | 214 ± 3 µs (1.1×) | **209 ± 4 µs** (1.0×) | 250 ± 4 µs (1.0×) |

From 100 words up, `naive` slows down the most. At 10,000 words it is 245× slower than `StringBuilder`, up from
184×.

Raw JMH output: [results](results/2026-12-27-jdk25-2-threads.json).

## Limits

- One machine: Core 5 120U laptop, Temurin 25.0.5.1, `powersave` governor, pinned to CPUs 0–3 (the
  performance cores). Compare the versions with each other rather than relying on the absolute times.
- 2 forks × 5 one-second iterations, after 5 for warm-up, except where a section says otherwise; errors are 99.9%
  confidence intervals. Two forks can miss differences between JVM runs like the one above.
- The words are always in the same order. Mostly ASCII text with a single emoji wasn't tested: a builder
  then has to switch from one byte per `char` to two partway through.
- Two threads were tested only with ASCII, and only for the original four.
- This is about loops. A single expression such as `a + "," + b` doesn't have the repeated copying.

## Run it

```bash
mvn package
taskset -c 0-3 java -jar target/benchmarks.jar -prof gc
```

That runs everything on both word lists, about 19 minutes. For one of them, add `-p text=ASCII` or
`-p text=JAPANESE_EMOJI`. The 8-fork rerun:

```bash
taskset -c 0-3 java -jar target/benchmarks.jar stringBu -p text=JAPANESE_EMOJI -p count=10,100 -f 8 -i 3 -prof gc
```

The follow-up and the two-thread run:

```bash
taskset -c 0-3 java -jar target/benchmarks.jar 'StringConcatBenchmark.(stringBuilder|stringBuilderPresized|stringJoin|stringJoiner|collectorsJoining)$' -f 4 -prof gc
taskset -c 0-3 java -jar target/benchmarks.jar 'StringConcatBenchmark.(naive|stringBuilder|stringBuffer|stringJoiner)$' -p text=ASCII -t 2 -prof gc
```

`taskset` picks the performance cores of this CPU; adjust or drop it elsewhere.
