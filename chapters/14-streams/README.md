# Chapter 14 — Streams API

---

## ELI5 — Explain Like You're 10

A stream is like a **factory assembly line**. You have raw materials (data) that go through a series of **machines** (operations): cut, polish, inspect, package. At the end you collect the final products.

With Java Streams:
- Data enters the line (source: list, array, etc.)
- Goes through steps (filter, map, sort, ...)
- Comes out the other end (collect, count, sum, ...)
- The assembly line only runs when you need the final result — **lazy evaluation**!

---

## Background

Java 8's Stream API enables functional-style processing of sequences. Key concepts:
1. **Lazy** — intermediate operations don't execute until a terminal operation is called
2. **Single-use** — streams can only be consumed once
3. **Possibly parallel** — trivially switch to parallel with `.parallelStream()`
4. **Not a data structure** — streams don't store data; they process it

---

## Creating Streams

```java
import java.util.stream.*;

// From collection:
List<String> list = List.of("a", "b", "c");
Stream<String> s1 = list.stream();
Stream<String> s2 = list.parallelStream();

// From array:
String[] arr = {"x", "y", "z"};
Stream<String> s3 = Arrays.stream(arr);
Stream<String> s4 = Arrays.stream(arr, 1, 3);  // subrange: ["y","z"]

// From values:
Stream<String> s5 = Stream.of("a", "b", "c");
Stream<Integer> s6 = Stream.of(1, 2, 3);

// Empty stream:
Stream<String> empty = Stream.empty();

// Infinite streams:
Stream<Integer> naturals = Stream.iterate(1, n -> n + 1);       // 1, 2, 3, ...
Stream<Integer> evens = Stream.iterate(0, n -> n + 2);          // 0, 2, 4, ...
Stream<Integer> bounded = Stream.iterate(0, n -> n < 10, n -> n + 1); // Java 9+
Stream<Double> randoms = Stream.generate(Math::random);
Stream<String> hellos = Stream.generate(() -> "hello");

// From range (int/long):
IntStream range = IntStream.range(0, 10);      // 0..9
IntStream rangeClosed = IntStream.rangeClosed(1, 5);  // 1..5
LongStream longs = LongStream.range(0, 1_000_000L);

// From string (char values):
IntStream chars = "hello".chars();  // IntStream of char values

// From file (Java 8+):
Stream<String> lines = Files.lines(Path.of("file.txt"));  // must close!
try (Stream<String> fileLines = Files.lines(Path.of("file.txt"))) {
    fileLines.forEach(System.out::println);
}
```

---

## Intermediate Operations — Lazy

Each returns a new Stream. Nothing executes until a terminal operation is called.

```java
List<String> words = List.of("hello", "world", "java", "stream", "lambda", "hi");

// filter — keep matching elements:
words.stream().filter(s -> s.length() > 3)  // ["hello","world","java","stream","lambda"]

// map — transform each element:
words.stream().map(String::toUpperCase)     // ["HELLO","WORLD","JAVA","STREAM","LAMBDA","HI"]
words.stream().map(String::length)          // [5, 5, 4, 6, 6, 2]

// flatMap — map + flatten (each element maps to a stream):
List<List<Integer>> nested = List.of(List.of(1,2), List.of(3,4), List.of(5));
nested.stream().flatMap(Collection::stream)  // Stream: 1, 2, 3, 4, 5
// Or: "hello world".chars() as Stream<String> of words:
Stream.of("hello world", "java streams")
    .flatMap(s -> Arrays.stream(s.split(" ")))
    // → "hello", "world", "java", "streams"

// distinct — remove duplicates:
Stream.of(1, 2, 2, 3, 3, 3).distinct()  // 1, 2, 3

// sorted — sort with natural order or comparator:
words.stream().sorted()                              // alphabetical
words.stream().sorted(Comparator.comparingInt(String::length))  // by length
words.stream().sorted(Comparator.reverseOrder())     // reverse alphabetical

// limit — truncate to first n:
Stream.iterate(1, n -> n+1).limit(5)  // 1, 2, 3, 4, 5

// skip — skip first n:
words.stream().skip(2)  // skip "hello","world" → ["java","stream","lambda","hi"]

// peek — inspect without consuming (debugging only):
words.stream()
    .filter(s -> s.length() > 3)
    .peek(s -> System.out.println("After filter: " + s))  // side effect for debugging
    .map(String::toUpperCase)
    .forEach(System.out::println)

// takeWhile (Java 9+) — take while predicate is true:
Stream.of(1, 2, 3, 4, 5, 1, 2).takeWhile(n -> n < 4)  // 1, 2, 3

// dropWhile (Java 9+) — drop while predicate is true:
Stream.of(1, 2, 3, 4, 5, 1, 2).dropWhile(n -> n < 4)  // 4, 5, 1, 2

// mapToInt, mapToLong, mapToDouble — convert to primitive stream:
words.stream().mapToInt(String::length)  // IntStream — avoid boxing
```

---

## Terminal Operations — Trigger Execution

```java
List<Integer> nums = List.of(5, 3, 8, 1, 9, 2, 7);

// forEach — consume each element:
nums.stream().forEach(System.out::println);

// collect — gather into a collection:
List<Integer> sorted = nums.stream().sorted().collect(Collectors.toList());
List<Integer> sorted2 = nums.stream().sorted().collect(Collectors.toUnmodifiableList()); // Java 10+
List<Integer> sorted3 = nums.stream().sorted().toList();  // Java 16+

Set<Integer> asSet = nums.stream().collect(Collectors.toSet());
TreeSet<Integer> treeSet = nums.stream().collect(Collectors.toCollection(TreeSet::new));

Map<Boolean, List<Integer>> partition = nums.stream()
    .collect(Collectors.partitioningBy(n -> n % 2 == 0));
// {false=[5,3,1,9,7], true=[8,2]}

Map<Integer, List<String>> groupByLength = words.stream()
    .collect(Collectors.groupingBy(String::length));
// {2=[hi], 4=[java], 5=[hello,world], 6=[stream,lambda]}

Map<Integer, Long> countByLength = words.stream()
    .collect(Collectors.groupingBy(String::length, Collectors.counting()));

String joined = words.stream().collect(Collectors.joining(", ", "[", "]"));
// "[hello, world, java, stream, lambda, hi]"

// count:
long count = nums.stream().filter(n -> n > 5).count();  // 3

// min/max:
Optional<Integer> max = nums.stream().max(Comparator.naturalOrder());  // Optional[9]
Optional<Integer> min = nums.stream().min(Integer::compareTo);  // Optional[1]

// sum/average (use IntStream for efficiency):
int sum = nums.stream().mapToInt(Integer::intValue).sum();   // 35
double avg = nums.stream().mapToInt(Integer::intValue).average().getAsDouble(); // 5.0

// reduce — fold elements into a single value:
int sum2 = nums.stream().reduce(0, Integer::sum);   // 35
Optional<Integer> product = nums.stream().reduce((a, b) -> a * b);  // 15120

// findFirst/findAny:
Optional<Integer> first = nums.stream().filter(n -> n > 5).findFirst();  // Optional[8]
Optional<Integer> any = nums.parallelStream().filter(n -> n > 5).findAny(); // any match

// anyMatch, allMatch, noneMatch (short-circuit):
boolean anyAbove5 = nums.stream().anyMatch(n -> n > 5);   // true
boolean allPositive = nums.stream().allMatch(n -> n > 0);  // true
boolean noneNegative = nums.stream().noneMatch(n -> n < 0); // true

// toArray:
Integer[] arr = nums.stream().sorted().toArray(Integer[]::new);
int[] intArr = nums.stream().mapToInt(Integer::intValue).toArray();
```

---

## Collectors — Deep Dive

```java
// Grouping with downstream collector:
Map<Integer, IntSummaryStatistics> statsByLength = words.stream()
    .collect(Collectors.groupingBy(
        String::length,
        Collectors.summarizingInt(String::length)
    ));

// Collecting to map:
Map<String, Integer> wordLengths = words.stream()
    .collect(Collectors.toMap(
        s -> s,         // key extractor
        String::length  // value extractor
    ));
// If duplicate keys: .toMap(key, value, (v1, v2) -> v1) — merge function

// Flat mapping (Java 9+):
Map<Integer, Set<Character>> charsByLength = words.stream()
    .collect(Collectors.groupingBy(
        String::length,
        Collectors.flatMapping(s -> s.chars().mapToObj(c -> (char) c).collect(Collectors.toSet()),
                               Collectors.toSet())
    ));

// Teeing (Java 12+) — two collectors, then merge:
int[] minMax = nums.stream().collect(
    Collectors.teeing(
        Collectors.minBy(Comparator.naturalOrder()),
        Collectors.maxBy(Comparator.naturalOrder()),
        (min, max) -> new int[]{min.orElse(0), max.orElse(0)}
    )
);
```

---

## Parallel Streams — Caution!

```java
// Parallel stream — uses ForkJoinPool.commonPool():
long count = nums.parallelStream()
    .filter(n -> n > 5)
    .count();

// When parallel is beneficial:
// - Large data (millions of elements)
// - CPU-bound operations (no IO)
// - Operations are independent (no shared mutable state)
// - Stream is sized (not just filter-heavy)

// Common parallel stream BUGS:
List<Integer> results = new ArrayList<>();  // NOT thread-safe!
nums.parallelStream().forEach(results::add);  // data races!

// CORRECT — use thread-safe collector:
List<Integer> results2 = nums.parallelStream()
    .filter(n -> n > 5)
    .collect(Collectors.toList());  // Collectors.toList() is thread-safe

// Order in parallel streams:
// findAny() — may return different element each time (by design)
// findFirst() — always returns first in encounter order (even in parallel)
// forEach() — unordered in parallel; use forEachOrdered() if order matters
```

---

## Common Stream Patterns

```java
// Pattern 1: Filter-Map-Collect
List<String> longUpperWords = words.stream()
    .filter(s -> s.length() > 4)
    .map(String::toUpperCase)
    .sorted()
    .collect(Collectors.toList());

// Pattern 2: Frequency Map
Map<Character, Long> charFrequency = "hello world".chars()
    .mapToObj(c -> (char) c)
    .collect(Collectors.groupingBy(c -> c, Collectors.counting()));

// Pattern 3: Flat and Distinct
List<Integer> allUnique = listOfLists.stream()
    .flatMap(Collection::stream)
    .distinct()
    .sorted()
    .collect(Collectors.toList());

// Pattern 4: Statistics
IntSummaryStatistics stats = nums.stream()
    .mapToInt(Integer::intValue)
    .summaryStatistics();
System.out.println("Count: " + stats.getCount());
System.out.println("Sum: " + stats.getSum());
System.out.println("Min: " + stats.getMin());
System.out.println("Max: " + stats.getMax());
System.out.println("Avg: " + stats.getAverage());

// Pattern 5: Transform to Map
Map<String, Integer> nameToLength = names.stream()
    .collect(Collectors.toMap(
        name -> name,
        String::length,
        (existing, replacement) -> existing  // keep first on duplicate key
    ));
```

---

## Common Pitfalls

| Pitfall | Detail |
|---------|--------|
| Reusing a stream | Stream can only be consumed once; reuse throws IllegalStateException |
| Parallel with shared state | `ArrayList` not thread-safe; use collectors |
| peek for debugging only | Don't use peek for side effects in production code |
| Infinite stream without limit | `Stream.generate().collect()` = infinite loop |
| Not closing IO streams | `Files.lines()` must be closed; use try-with-resources |
| Null in stream | `filter(Objects::nonNull)` before processing nullable elements |
| forEach order in parallel | Use forEachOrdered() if encounter order matters |
| map vs flatMap confusion | map wraps in Optional/Stream; flatMap unwraps |

---

## Interview Questions

### Basic

**Q1: What is a Stream in Java?**
A sequence of elements supporting sequential and parallel aggregate operations. It's a pipeline: source → intermediate operations (lazy) → terminal operation (triggers execution). Not a data structure — processes data without storing it.

**Q2: What is the difference between intermediate and terminal operations?**
Intermediate: return a Stream, are lazy (don't execute until terminal), can be chained. Examples: filter, map, sorted, distinct. Terminal: return a non-Stream result (or void), trigger execution of the pipeline. Examples: collect, count, forEach, reduce.

**Q3: What does `flatMap` do?**
Maps each element to a Stream, then flattens all those streams into a single stream. Example: list of lists → `flatMap(Collection::stream)` → single flat stream. Useful for "nested" structures.

**Q4: What is `collect()` and what is `Collectors`?**
`collect()` is a terminal operation that gathers stream elements into a container. `Collectors` provides factory methods for common collectors: `toList()`, `toSet()`, `toMap()`, `groupingBy()`, `joining()`, `counting()`.

**Q5: What is `Optional`? How is it used in Streams?**
A container that may or may not hold a value (avoids null). Many terminal operations return Optional: `findFirst()`, `findAny()`, `min()`, `max()`, `reduce()`. Use `optional.isPresent()`, `optional.get()`, `optional.orElse(default)`, `optional.map()`.

### Intermediate

**Q6: How does lazy evaluation work in Streams?**
Intermediate operations build a pipeline description but don't execute. The terminal operation triggers a single traversal. This enables optimizations: short-circuit operations (anyMatch can stop early), loop fusion (filter+map applied in single pass).

**Q7: What is the difference between `findFirst()` and `findAny()`?**
`findFirst()` always returns the first element in encounter order. `findAny()` may return any element — faster in parallel streams because it doesn't need to maintain order. In sequential streams they behave similarly.

**Q8: What is a parallel stream? When should you use it?**
Uses ForkJoinPool to process elements in parallel. Use when: large data sets, CPU-bound stateless operations, source is splittable. Avoid when: small data sets, IO-bound, operations have shared mutable state, ordering matters (or use forEachOrdered).

**Q9: What is `reduce()`?**
A terminal operation that combines stream elements into a single value using a binary operator. `reduce(identity, accumulator)` — starts with identity value. `reduce(accumulator)` — returns Optional. Example: `stream.reduce(0, Integer::sum)` sums all elements.

**Q10: What is `Collectors.groupingBy()`?**
Groups elements by a classifier function into a `Map<Key, List<Element>>`. With a downstream collector: `groupingBy(classifier, Collectors.counting())` gives `Map<Key, Long>`. `partitioningBy` is a special case that groups by boolean predicate into `Map<Boolean, List>`.

### Advanced / Tricky

**Q11: Can you reuse a Stream?**
No. Streams are single-use. After a terminal operation, the stream is consumed. Attempting to reuse throws `IllegalStateException: stream has already been operated upon or closed`. If you need to process the same data multiple times, collect to a list first, then create new streams.

**Q12: How is stream processing optimized internally?**
- **Lazy evaluation**: intermediate ops build a "lazy pipeline" — no processing until terminal op
- **Loop fusion**: consecutive map and filter ops are fused into a single loop pass
- **Short-circuiting**: `findFirst()`, `anyMatch()`, `limit()` stop early
- **Spliterators**: parallel streams use Spliterators to divide work

**Q13: What is the difference between `map()` and `mapToInt()`?**
`map()` returns `Stream<R>` (boxed Integer for ints). `mapToInt()` returns `IntStream` (primitive int values). `IntStream` has primitive aggregate operations: `sum()`, `average()`, `summaryStatistics()`, avoids autoboxing overhead. Always use `mapToInt/Long/Double` for numeric operations.

**Q14: What does `Collectors.toList()` guarantee about mutability?**
It returns a mutable List (typically ArrayList). Java 16+: `stream.toList()` returns an unmodifiable list. If you need guaranteed mutability: `collect(Collectors.toCollection(ArrayList::new))`.

**Q15: How do you handle a checked exception inside a stream lambda?**
Standard functional interfaces don't declare checked exceptions, so lambdas in streams can't throw them. Options: (1) Wrap in RuntimeException. (2) Define a custom functional interface that declares the exception. (3) Use a utility wrapper method: `static <T,R> Function<T,R> wrap(CheckedFunction<T,R> f) { return t -> { try { return f.apply(t); } catch (Exception e) { throw new RuntimeException(e); }}}`.

**Q16: What is `Stream.iterate()` and how is it different in Java 9?**
Java 8: `Stream.iterate(seed, f)` — infinite stream starting from seed, applying f each step. Java 9+: `Stream.iterate(seed, predicate, f)` — same but stops when predicate returns false (like a for-loop). Avoids needing `.limit()` for bounded sequences.

---

## Quick Reference

| Category | Operations |
|----------|-----------|
| Create | `list.stream()`, `Stream.of()`, `Stream.generate()`, `Stream.iterate()`, `IntStream.range()` |
| Filter | `filter(pred)`, `distinct()`, `limit(n)`, `skip(n)`, `takeWhile()`, `dropWhile()` |
| Transform | `map(fn)`, `flatMap(fn)`, `mapToInt/Long/Double()`, `sorted()` |
| Inspect | `peek(consumer)` |
| Collect | `collect(Collectors.*)`, `toList()` (Java 16+) |
| Reduce | `reduce(identity, op)`, `reduce(op)` |
| Find | `findFirst()`, `findAny()`, `min()`, `max()` |
| Test | `anyMatch()`, `allMatch()`, `noneMatch()` |
| Count | `count()` |
| Side effect | `forEach()`, `forEachOrdered()` |
| Array | `toArray(Type[]::new)` |
| Primitive | `sum()`, `average()`, `summaryStatistics()` on IntStream/LongStream/DoubleStream |
