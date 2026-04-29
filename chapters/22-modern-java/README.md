# Chapter 22 — Java 9–21: Modern Features

## Background & Why

Java accelerated its release cadence in 2017 — new versions every 6 months (LTS every 3 years: 11, 17, 21). This brought a wave of language improvements, API additions, and performance gains. Knowing modern Java signals you write contemporary, idiomatic code.

**LTS versions**: Java 11 (2018), Java 17 (2021), Java 21 (2023)

---

## Java 9 (2017)

### Modules (Project Jigsaw)
```
module com.example.app {
    requires java.sql;
    requires com.example.core;
    exports com.example.api;
    opens com.example.internal to com.example.tests;
}
```
Strong encapsulation — modules can't access each other's internals without explicit `opens`/`exports`.

### Other Java 9 highlights
- `List.of()`, `Set.of()`, `Map.of()` — immutable factory methods
- `Optional.stream()`, `Optional.or()`, `Optional.ifPresentOrElse()`
- `Stream.takeWhile()`, `Stream.dropWhile()`, `Stream.iterate(seed, predicate, next)`
- `Map.entry()`, `Map.copyOf()`
- Process API improvements (`ProcessHandle`)
- `try-with-resources` improvements — can use effectively-final variables
- Reactive Streams: `Flow` API (`Publisher/Subscriber/Subscription`)

---

## Java 10 (2018)

### `var` — Local Variable Type Inference
```java
var list = new ArrayList<String>();      // inferred: ArrayList<String>
var entry = map.entrySet().iterator();   // complex generic types
var stream = Files.lines(path);          // Stream<String>

// NOT allowed:
// var x = null;  — cannot infer
// var field;     — only local variables
// var m(var x)   — not method params
```

---

## Java 11 (2018 — LTS)

### String Methods
```java
" hello \n".strip()           // "hello" — Unicode-aware (vs trim())
"   ".isBlank()               // true
"line1\nline2".lines()        // Stream<String>
"ha".repeat(3)                // "hahaha"
"Hello".stripLeading()        // no leading whitespace
```

### Files
```java
Files.readString(path)                      // read entire file as String
Files.writeString(path, content)            // write String to file
```

### `var` in lambda parameters
```java
list.stream().filter((var s) -> !s.isBlank())
```

### HttpClient (standardized from Java 9 incubator)
```java
HttpClient client = HttpClient.newHttpClient();
HttpRequest req = HttpRequest.newBuilder(URI.create("https://api.example.com/data"))
    .GET().build();
HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
System.out.println(resp.statusCode() + " " + resp.body());
```

---

## Java 14 (2020)

### Records (Preview)
```java
record Point(int x, int y) {}  // immutable data carrier
// auto-generates: constructor, getters, equals, hashCode, toString
Point p = new Point(1, 2);
System.out.println(p.x()); // accessor (not getX())
```

### Pattern Matching instanceof (Preview)
```java
// Before: if (obj instanceof String) { String s = (String) obj; }
// After:
if (obj instanceof String s) {
    System.out.println(s.length()); // s is in scope
}
```

---

## Java 15 (2020)

### Text Blocks
```java
String json = """
    {
        "name": "Alice",
        "age": 30
    }
    """;  // trailing """ sets indentation baseline
```

### Sealed Classes (Preview)
```java
sealed interface Shape permits Circle, Rectangle, Triangle {}
record Circle(double radius) implements Shape {}
record Rectangle(double width, double height) implements Shape {}
```

---

## Java 16 (2021)

- Records (finalized)
- Pattern matching `instanceof` (finalized)
- `Stream.toList()` — shorthand for `collect(Collectors.toUnmodifiableList())`

---

## Java 17 (2021 — LTS)

- Sealed classes (finalized)
- `RandomGeneratorFactory` — improved random number generation
- Foreign Function & Memory API (incubator)
- Pattern matching for `switch` (preview)

---

## Java 21 (2023 — LTS)

### Pattern Matching for switch (finalized)
```java
String format(Object obj) {
    return switch (obj) {
        case Integer i -> "int: " + i;
        case String s when s.length() > 10 -> "long string: " + s;
        case String s -> "string: " + s;
        case null -> "null";
        default -> "other: " + obj;
    };
}
```

### Record Patterns
```java
Object obj = new Point(1, 2);
if (obj instanceof Point(int x, int y)) {
    System.out.println("Destructured: x=" + x + " y=" + y);
}
```

### Virtual Threads (Project Loom — finalized)
```java
// Lightweight threads — millions can exist simultaneously
Thread vt = Thread.ofVirtual().start(() -> System.out.println("virtual!"));

// With executor (most idiomatic)
try (ExecutorService es = Executors.newVirtualThreadPerTaskExecutor()) {
    for (int i = 0; i < 100_000; i++) {
        es.submit(() -> Thread.sleep(Duration.ofMillis(100)));
    }
}
// All 100,000 tasks complete quickly — no thread pool starvation
```

**Why Virtual Threads?**  
On traditional JVM, one `Thread` = one OS thread (heavy, ~1MB stack). Virtual threads are JVM-managed, scheduled on a small carrier thread pool. Blocking a virtual thread doesn't block the carrier thread — the JVM parks it and runs another. This makes blocking I/O code as scalable as async code.

### Sequenced Collections
```java
SequencedCollection<String> sc = new ArrayList<>(List.of("a","b","c"));
sc.getFirst()    // "a"
sc.getLast()     // "c"
sc.addFirst("z") // prepend
sc.reversed()    // reversed view

SequencedMap<String, Integer> sm = new LinkedHashMap<>();
sm.getFirst(); sm.getLast();
```

### String Templates (Preview — Java 21)
```java
String name = "Alice";
// STR template processor
// String greeting = STR."Hello, \{name}!"; // Java 21 preview
```

---

## Summary: When to Use Modern Features

| Feature | Since | Use When |
|---------|-------|---------|
| `var` | 10 | Complex generic types; clearer local variables |
| `Records` | 16 | Immutable data holders (DTOs, value types) |
| `Text blocks` | 15 | Multi-line strings (JSON, SQL, HTML) |
| `Sealed classes` | 17 | Model closed hierarchies with exhaustive switch |
| `Pattern matching` | 16/21 | Replace instanceof-cast chains |
| `Virtual threads` | 21 | High-concurrency servers; replace async callback hell |
| `Stream.toList()` | 16 | Instead of `collect(toUnmodifiableList())` |
| Immutable collections | 9 | Read-only collections after construction |

---

## Interview Q&A

**Q1: What are virtual threads and how do they differ from platform threads?**
> Platform threads map 1:1 to OS threads (~1MB stack, expensive). Virtual threads are JVM-managed, multiplexed on a small carrier thread pool. When a virtual thread blocks (e.g., I/O), the JVM parks it and runs another — no OS thread blockage. This allows millions of concurrent virtual threads.

**Q2: When should you use records?**
> Records are ideal for immutable data carriers — DTOs, value objects, response objects. They automatically generate constructor, accessors (not getters — `x()` not `getX()`), `equals`, `hashCode`, and `toString`. Don't use records if you need mutability or inheritance.

**Q3: What is the difference between `strip()` and `trim()`?**
> `trim()` removes characters with ASCII code ≤ 32. `strip()` uses the Unicode definition of whitespace — handles multibyte whitespace characters correctly. Prefer `strip()`.

**Q4: What are sealed classes for?**
> Sealed classes/interfaces restrict which classes can implement/extend them. Combined with exhaustive `switch` (pattern matching), the compiler can verify all cases are handled — eliminating `default` branches when all subtypes are covered. Useful for modeling algebraic data types (e.g., `Result<T>` = `Success(T) | Failure(Exception)`).

**Q5: What is `Stream.toList()` vs `collect(Collectors.toList())`?**
> `Stream.toList()` (Java 16+) returns an **unmodifiable** list — mutations throw `UnsupportedOperationException`. `Collectors.toList()` returns a modifiable `ArrayList`. Choose based on whether you need to modify the result.

**Q6: What did Java 9 modules change?**
> Modules enforce strong encapsulation at the JVM level — packages not explicitly exported are inaccessible to other modules, even via reflection (unless `opens`). This improves security, reduces the public API surface, and enables better tree-shaking/ahead-of-time compilation.

**Q7: How do you migrate from Java 8 to Java 17+?**
> 1. Update `--release` flag. 2. Move to `java.time` (from `Date`/`Calendar`). 3. Update deprecated API usages. 4. Resolve module-related `InaccessibleObjectException` (if using reflection on JDK internals). 5. Leverage records, text blocks, pattern matching.

---

## Challenges

1. **Record API**: Create an `Order` record with computed methods; verify equals/hashCode behavior.
2. **Sealed hierarchy**: Model a `Result<T>` type with `Success<T>` and `Failure` subtypes; use pattern matching switch.
3. **Text block SQL**: Write a multi-line SQL query using text blocks with proper indentation.
4. **Virtual threads**: Launch 10,000 virtual threads each sleeping 100ms; measure total elapsed time.
5. **Pattern matching**: Write a method that takes `Object` and handles `String`, `Integer`, `List`, and `null` with pattern matching switch.
6. **Stream.toList()**: Demonstrate the immutability of `stream.toList()` vs `collect(toList())`.
7. **HttpClient**: Make a GET request to a public API and parse the response using `HttpClient`.
