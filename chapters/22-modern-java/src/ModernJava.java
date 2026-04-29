// =============================================================================
// Chapter 22 - Modern Java (9-21)
// =============================================================================
// Run: javac ModernJava.java && java ModernJava
// Note: All features used (records, sealed, pattern matching, virtual threads)
//       are finalized in Java 21+ and require no preview flags.
// =============================================================================

import java.net.URI;
import java.net.http.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.*;
import java.util.stream.*;

public class ModernJava {

    // =========================================================================
    // Records (Java 16)
    // =========================================================================
    record Point(int x, int y) {
        // Compact canonical constructor (validation)
        Point {
            if (x < 0 || y < 0) throw new IllegalArgumentException("Coordinates must be non-negative");
        }
        // Custom methods allowed
        double distanceTo(Point other) {
            return Math.sqrt(Math.pow(x - other.x, 2) + Math.pow(y - other.y, 2));
        }
        Point translate(int dx, int dy) { return new Point(x + dx, y + dy); }
    }

    record Employee(String name, String dept, double salary) implements Comparable<Employee> {
        @Override public int compareTo(Employee o) { return Double.compare(salary, o.salary); }
    }

    // =========================================================================
    // Sealed classes (Java 17)
    // =========================================================================
    sealed interface Shape permits Circle, Rectangle, Triangle {}
    record Circle(double radius) implements Shape {}
    record Rectangle(double width, double height) implements Shape {}
    record Triangle(double base, double height) implements Shape {}

    static double area(Shape s) {
        return switch (s) {                          // exhaustive — no default needed
            case Circle c      -> Math.PI * c.radius() * c.radius();
            case Rectangle r   -> r.width() * r.height();
            case Triangle t    -> 0.5 * t.base() * t.height();
        };
    }

    // =========================================================================
    // Generic Result type (sealed)
    // =========================================================================
    sealed interface Result<T> permits Result.Success, Result.Failure {
        record Success<T>(T value) implements Result<T> {}
        record Failure<T>(String error) implements Result<T> {}
    }

    static Result<Integer> divide(int a, int b) {
        if (b == 0) return new Result.Failure<>("Division by zero");
        return new Result.Success<>(a / b);
    }

    // =========================================================================
    public static void main(String[] args) throws Exception {
        System.out.println("=== Chapter 22: Modern Java (9-21) ===\n");

        demonstrateJava9();
        demonstrateVar();
        demonstrateRecords();
        demonstrateTextBlocks();
        demonstrateSealedClasses();
        demonstratePatternMatching();
        demonstrateModernStreams();
        demonstrateModernCollections();
        demonstrateVirtualThreads();
        demonstrateHttpClient();
    }

    // -------------------------------------------------------------------------
    static void demonstrateJava9() {
        System.out.println("--- Java 9: Immutable Collections & Optional Enhancements ---");

        // Immutable factory methods
        List<String> list = List.of("a", "b", "c");         // unmodifiable
        Set<Integer>  set = Set.of(1, 2, 3, 4, 5);
        Map<String, Integer> map = Map.of("one", 1, "two", 2, "three", 3);
        Map<String, Integer> map2 = Map.ofEntries(
            Map.entry("alpha", 1), Map.entry("beta", 2));

        System.out.println("  List.of:        " + list);
        System.out.println("  Map.of:         " + new TreeMap<>(map));

        // Optional enhancements
        Optional<String> opt = Optional.of("hello");
        System.out.println("  or():            " + Optional.<String>empty().or(() -> Optional.of("fallback")));
        System.out.println("  ifPresentOrElse:");
        opt.ifPresentOrElse(
            s -> System.out.println("    present: " + s),
            () -> System.out.println("    empty"));
        System.out.println("  optional.stream: " + opt.stream().toList());

        // Stream.takeWhile / dropWhile
        List<Integer> nums = List.of(1, 2, 3, 4, 5, 6, 7);
        System.out.println("  takeWhile < 4:  " + nums.stream().takeWhile(n -> n < 4).toList());
        System.out.println("  dropWhile < 4:  " + nums.stream().dropWhile(n -> n < 4).toList());

        // Stream.iterate with predicate (Java 9)
        List<Integer> powered = Stream.iterate(1, n -> n < 100, n -> n * 2).toList();
        System.out.println("  iterate powers: " + powered + "\n");
    }

    // -------------------------------------------------------------------------
    static void demonstrateVar() {
        System.out.println("--- Java 10: var (Local Variable Type Inference) ---");

        var list = new ArrayList<String>();     // ArrayList<String>
        list.addAll(List.of("apple", "banana", "cherry"));
        var sorted = list.stream().sorted().toList();  // List<String>
        System.out.println("  var list:   " + list.getClass().getSimpleName());
        System.out.println("  var sorted: " + sorted);

        // var in for-each
        var map = Map.of("x", 10, "y", 20, "z", 30);
        for (var entry : map.entrySet()) {
            System.out.println("  " + entry.getKey() + " → " + entry.getValue());
        }
        System.out.println();
    }

    // -------------------------------------------------------------------------
    static void demonstrateRecords() {
        System.out.println("--- Java 16: Records ---");

        Point p1 = new Point(3, 4);
        Point p2 = new Point(0, 0);
        System.out.println("  Point: " + p1);
        System.out.println("  x=" + p1.x() + " y=" + p1.y());
        System.out.printf("  Distance to origin: %.2f%n", p1.distanceTo(p2));
        System.out.println("  Translated: " + p1.translate(1, 1));

        // equals and hashCode are auto-generated structurally
        Point p3 = new Point(3, 4);
        System.out.println("  p1.equals(p3): " + p1.equals(p3) + " (same value)");
        System.out.println("  p1 == p3:      " + (p1 == p3) + " (different references)");

        // Validation in compact constructor
        try {
            new Point(-1, 5);
        } catch (IllegalArgumentException e) {
            System.out.println("  Validated: " + e.getMessage());
        }

        // Records work great as Map keys / Set members
        Set<Point> points = new HashSet<>(Set.of(new Point(1,1), new Point(2,2), new Point(1,1)));
        System.out.println("  Set size (should be 2): " + points.size() + "\n");
    }

    // -------------------------------------------------------------------------
    static void demonstrateTextBlocks() {
        System.out.println("--- Java 15: Text Blocks ---");

        // JSON
        String json = """
                {
                    "name": "Alice",
                    "age": 30,
                    "skills": ["Java", "Python"]
                }
                """;
        System.out.println("  JSON text block:");
        System.out.print(json.indent(2));

        // SQL
        String sql = """
                SELECT e.name, e.salary, d.dept_name
                FROM employees e
                JOIN departments d ON e.dept_id = d.id
                WHERE e.salary > 80000
                ORDER BY e.salary DESC
                """;
        System.out.println("  SQL:\n" + sql.indent(2));

        // Formatted — \ at end of line avoids newline
        String compact = """
                Line 1 \
                Line 2 \
                Line 3""";
        System.out.println("  Compact: " + compact + "\n");
    }

    // -------------------------------------------------------------------------
    static void demonstrateSealedClasses() {
        System.out.println("--- Java 17: Sealed Classes ---");

        List<Shape> shapes = List.of(
            new Circle(5), new Rectangle(4, 6), new Triangle(3, 8));

        shapes.forEach(s -> System.out.printf("  %-25s area=%.2f%n", s, area(s)));

        // Result type
        System.out.println("  Result pattern:");
        for (int[] pair : new int[][]{{10, 3}, {5, 0}}) {
            Result<Integer> r = divide(pair[0], pair[1]);
            String msg = switch (r) {
                case Result.Success<Integer> s -> "Success: " + s.value();
                case Result.Failure<Integer> f -> "Failure: " + f.error();
            };
            System.out.println("  " + pair[0] + "/" + pair[1] + " → " + msg);
        }
        System.out.println();
    }

    // -------------------------------------------------------------------------
    static void demonstratePatternMatching() {
        System.out.println("--- Pattern Matching (instanceof + switch) ---");

        // instanceof (Java 16)
        Object[] objects = {"hello", 42, 3.14, List.of(1,2,3), null};
        for (Object obj : objects) {
            // Guard patterns (when) in switch (Java 21)
            String desc = switch (obj) {
                case String s when s.length() > 4 -> "long string: '" + s + "'";
                case String s                      -> "short string: '" + s + "'";
                case Integer i when i > 0          -> "positive int: " + i;
                case Integer i                     -> "non-positive int: " + i;
                case Double d                      -> String.format("double: %.2f", d);
                case List<?> list when !list.isEmpty() -> "non-empty list: " + list;
                case null                          -> "null value";
                default                            -> "other: " + obj.getClass().getSimpleName();
            };
            System.out.println("  " + desc);
        }

        // Record patterns (Java 21)
        System.out.println("\n  Record patterns:");
        Object shape = new Rectangle(5.0, 3.0);
        if (shape instanceof Rectangle(double w, double h)) {
            System.out.println("  Rectangle destructured: w=" + w + " h=" + h + " area=" + (w*h));
        }
        System.out.println();
    }

    // -------------------------------------------------------------------------
    static void demonstrateModernStreams() {
        System.out.println("--- Modern Stream Enhancements ---");

        // Stream.toList() — Java 16 (unmodifiable)
        List<Integer> nums = Stream.of(3,1,4,1,5,9,2,6).sorted().distinct().toList();
        System.out.println("  Stream.toList(): " + nums);
        System.out.println("  Unmodifiable:   " + nums.getClass().getSimpleName());

        // Collectors.teeing (Java 12) — apply two collectors, merge results
        var stats = Stream.of(1,2,3,4,5,6,7,8,9,10)
            .collect(Collectors.teeing(
                Collectors.summingInt(Integer::intValue),
                Collectors.counting(),
                (sum, count) -> Map.of("sum", sum, "count", count, "avg", sum/count)));
        System.out.println("  teeing stats: " + stats + "\n");
    }

    // -------------------------------------------------------------------------
    static void demonstrateModernCollections() {
        System.out.println("--- Java 21: SequencedCollection ---");

        // SequencedCollection (Java 21)
        SequencedCollection<String> sc = new ArrayList<>(List.of("b", "c", "d"));
        sc.addFirst("a");
        sc.addLast("e");
        System.out.println("  List: " + sc);
        System.out.println("  first: " + sc.getFirst() + " last: " + sc.getLast());
        System.out.println("  reversed: " + sc.reversed());

        // SequencedMap
        SequencedMap<String, Integer> sm = new LinkedHashMap<>();
        sm.put("one", 1); sm.put("two", 2); sm.put("three", 3);
        System.out.println("  Map: " + sm);
        System.out.println("  firstEntry: " + sm.firstEntry());
        System.out.println("  lastEntry:  " + sm.lastEntry() + "\n");
    }

    // -------------------------------------------------------------------------
    static void demonstrateVirtualThreads() throws Exception {
        System.out.println("--- Java 21: Virtual Threads ---");

        int taskCount = 10_000;
        long start = System.currentTimeMillis();

        try (ExecutorService es = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<?>> futures = new ArrayList<>();
            for (int i = 0; i < taskCount; i++) {
                futures.add(es.submit(() -> {
                    Thread.sleep(Duration.ofMillis(100));  // blocking — but cheap on virtual threads
                    return null;
                }));
            }
            for (Future<?> f : futures) f.get();
        }

        long elapsed = System.currentTimeMillis() - start;
        System.out.printf("  Ran %,d tasks (each sleeping 100ms) in %d ms%n", taskCount, elapsed);
        System.out.println("  (Would take ~100s with fixed platform thread pool of default size)\n");

        // Single virtual thread creation
        Thread vt = Thread.ofVirtual().name("my-virtual").start(() -> {
            System.out.println("  Virtual thread: " + Thread.currentThread().isVirtual());
        });
        vt.join();
        System.out.println();
    }

    // -------------------------------------------------------------------------
    static void demonstrateHttpClient() {
        System.out.println("--- Java 11: HttpClient ---");
        // Use a public test endpoint
        try {
            HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://httpbin.org/json"))
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            String truncated = response.body().length() > 80
                ? response.body().substring(0, 80) + "..."
                : response.body();
            System.out.println("  Status: " + response.statusCode());
            System.out.println("  Body:   " + truncated);
        } catch (Exception e) {
            System.out.println("  (Network unavailable or timed out — expected in offline env)");
            System.out.println("  Error: " + e.getMessage());
        }
        System.out.println();
    }
}
