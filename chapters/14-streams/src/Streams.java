// =============================================================================
// Chapter 14 - Streams API
// =============================================================================
// Run: javac Streams.java && java Streams
// =============================================================================

import java.util.*;
import java.util.stream.*;
import java.util.function.*;

public class Streams {

    record Employee(String name, String dept, double salary, int age) {}

    static List<Employee> EMPLOYEES = Arrays.asList(
        new Employee("Alice",   "Engineering", 95000, 30),
        new Employee("Bob",     "Marketing",   70000, 28),
        new Employee("Carol",   "Engineering", 85000, 35),
        new Employee("Dave",    "HR",           60000, 25),
        new Employee("Eve",     "Engineering", 110000, 40),
        new Employee("Frank",   "Marketing",   72000, 32),
        new Employee("Grace",   "HR",           65000, 27),
        new Employee("Heidi",   "Engineering",  88000, 29)
    );

    public static void main(String[] args) {
        System.out.println("=== Chapter 14: Streams API ===\n");

        demonstrateIntermediateOps();
        demonstrateTerminalOps();
        demonstrateCollectors();
        demonstrateFlatMap();
        demonstrateReduce();
        demonstratePrimitiveStreams();
        runChallenges();
    }

    static void demonstrateIntermediateOps() {
        System.out.println("--- Intermediate Operations (Lazy) ---");

        // filter + map + sorted + limit
        List<String> result = EMPLOYEES.stream()
            .filter(e -> e.dept().equals("Engineering"))
            .map(Employee::name)
            .sorted()
            .limit(3)
            .collect(Collectors.toList());
        System.out.println("First 3 Engineering employees: " + result);

        // peek — for debugging, doesn't transform
        long count = EMPLOYEES.stream()
            .filter(e -> e.salary() > 80000)
            .peek(e -> System.out.println("  [DEBUG] High earner: " + e.name()))
            .count();
        System.out.println("High earners (>80k): " + count);

        // distinct + sort
        List<String> uniqueDepts = EMPLOYEES.stream()
            .map(Employee::dept)
            .distinct()
            .sorted()
            .collect(Collectors.toList());
        System.out.println("Unique departments: " + uniqueDepts + "\n");
    }

    static void demonstrateTerminalOps() {
        System.out.println("--- Terminal Operations ---");

        // anyMatch / allMatch / noneMatch
        boolean anyHR       = EMPLOYEES.stream().anyMatch(e -> e.dept().equals("HR"));
        boolean allPositive = EMPLOYEES.stream().allMatch(e -> e.salary() > 0);
        boolean noneNeg     = EMPLOYEES.stream().noneMatch(e -> e.salary() < 0);
        System.out.println("anyMatch HR:       " + anyHR);
        System.out.println("allMatch salary>0: " + allPositive);
        System.out.println("noneMatch salary<0:" + noneNeg);

        // min / max
        Employee highestPaid = EMPLOYEES.stream()
            .max(Comparator.comparingDouble(Employee::salary)).orElseThrow();
        Employee youngest = EMPLOYEES.stream()
            .min(Comparator.comparingInt(Employee::age)).orElseThrow();
        System.out.println("Highest paid: " + highestPaid.name() + " (" + highestPaid.salary() + ")");
        System.out.println("Youngest:     " + youngest.name() + " (age " + youngest.age() + ")");

        // count
        long engineeringCount = EMPLOYEES.stream()
            .filter(e -> e.dept().equals("Engineering")).count();
        System.out.println("Engineering count: " + engineeringCount + "\n");
    }

    static void demonstrateCollectors() {
        System.out.println("--- Collectors ---");

        // groupingBy
        Map<String, List<Employee>> byDept = EMPLOYEES.stream()
            .collect(Collectors.groupingBy(Employee::dept));
        byDept.forEach((dept, emps) ->
            System.out.println(dept + ": " + emps.stream().map(Employee::name).collect(Collectors.joining(", "))));

        // counting per group
        Map<String, Long> countByDept = EMPLOYEES.stream()
            .collect(Collectors.groupingBy(Employee::dept, Collectors.counting()));
        System.out.println("\nCount by dept: " + new TreeMap<>(countByDept));

        // averagingDouble per group
        Map<String, Double> avgSalary = EMPLOYEES.stream()
            .collect(Collectors.groupingBy(Employee::dept,
                     Collectors.averagingDouble(Employee::salary)));
        avgSalary.forEach((d, avg) -> System.out.printf("  %s avg salary: %.0f%n", d, avg));

        // partitioningBy
        Map<Boolean, List<String>> hiLoSalary = EMPLOYEES.stream()
            .collect(Collectors.partitioningBy(
                e -> e.salary() > 80000,
                Collectors.mapping(Employee::name, Collectors.toList())));
        System.out.println("\nHigh salary (>80k): " + hiLoSalary.get(true));
        System.out.println("Low salary (<=80k): " + hiLoSalary.get(false));

        // joining
        String names = EMPLOYEES.stream().map(Employee::name)
            .sorted().collect(Collectors.joining(", ", "[", "]"));
        System.out.println("\nAll employees: " + names + "\n");
    }

    static void demonstrateFlatMap() {
        System.out.println("--- flatMap ---");
        List<String> sentences = Arrays.asList(
            "Hello World Java",
            "Streams Are Powerful",
            "Learn Java Well"
        );

        // Split each sentence into words and flatten into one stream
        List<String> allWords = sentences.stream()
            .flatMap(s -> Arrays.stream(s.split(" ")))
            .map(String::toLowerCase)
            .distinct()
            .sorted()
            .collect(Collectors.toList());
        System.out.println("All unique words: " + allWords);

        // optionals flatMap — filter out empty optionals
        List<Optional<String>> optionals = Arrays.asList(
            Optional.of("hello"), Optional.empty(), Optional.of("world"), Optional.empty());
        List<String> present = optionals.stream()
            .flatMap(Optional::stream)  // Java 9+: Optional.stream()
            .collect(Collectors.toList());
        System.out.println("Present optionals: " + present + "\n");
    }

    static void demonstrateReduce() {
        System.out.println("--- reduce ---");
        List<Integer> nums = IntStream.rangeClosed(1, 10).boxed().collect(Collectors.toList());

        int sum     = nums.stream().reduce(0, Integer::sum);
        int product = nums.stream().reduce(1, (a, b) -> a * b);
        Optional<Integer> max = nums.stream().reduce(Integer::max);

        System.out.println("Sum of 1-10:     " + sum);
        System.out.println("Product of 1-10: " + product);
        System.out.println("Max:             " + max.orElse(-1) + "\n");
    }

    static void demonstratePrimitiveStreams() {
        System.out.println("--- Primitive Streams (IntStream, LongStream, DoubleStream) ---");

        // IntStream.range / rangeClosed
        int sum = IntStream.rangeClosed(1, 100).sum();
        System.out.println("Sum 1-100: " + sum);

        // Statistics
        IntSummaryStatistics stats = EMPLOYEES.stream()
            .mapToInt(Employee::age)
            .summaryStatistics();
        System.out.printf("Age stats: min=%d, max=%d, avg=%.1f, count=%d%n",
            stats.getMin(), stats.getMax(), stats.getAverage(), stats.getCount());

        // mapToInt avoids boxing
        int totalNameLength = EMPLOYEES.stream().mapToInt(e -> e.name().length()).sum();
        System.out.println("Total name length: " + totalNameLength + "\n");
    }

    // =========================================================================
    // CHALLENGES
    // =========================================================================
    static void runChallenges() {
        System.out.println("=== Challenges ===\n");

        // Challenge #1: Average salary per department
        System.out.println("Challenge #1: Average salary per department");
        EMPLOYEES.stream()
            .collect(Collectors.groupingBy(Employee::dept, Collectors.averagingDouble(Employee::salary)))
            .entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .forEach(e -> System.out.printf("  %-15s %.0f%n", e.getKey(), e.getValue()));

        // Challenge #2: Top 3 highest-paid
        System.out.println("\nChallenge #2: Top 3 highest-paid");
        EMPLOYEES.stream()
            .sorted(Comparator.comparingDouble(Employee::salary).reversed())
            .limit(3)
            .forEach(e -> System.out.printf("  %-8s %.0f%n", e.name(), e.salary()));

        // Challenge #3: Flatten and count characters
        System.out.println("\nChallenge #3: Total character count");
        List<String> words = EMPLOYEES.stream().map(Employee::name).collect(Collectors.toList());
        long totalChars = words.stream().flatMap(n -> n.chars().mapToObj(c -> (char)c))
                               .count();
        System.out.println("  Names: " + words);
        System.out.println("  Total chars: " + totalChars);

        // Challenge #4: Word frequency
        System.out.println("\nChallenge #4: Word frequency map");
        String text = "the quick brown fox jumps over the lazy dog the fox";
        Map<String, Long> freq = Arrays.stream(text.split(" "))
            .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        freq.entrySet().stream()
            .filter(e -> e.getValue() > 1)
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .forEach(e -> System.out.println("  " + e.getKey() + ": " + e.getValue()));

        // Challenge #5: Distinct long words
        System.out.println("\nChallenge #5: Distinct words > 4 chars");
        String multiLine = "Hello World java streams are powerful\nLambdas make code cleaner\nJava interview prep";
        List<String> longWords = Arrays.stream(multiLine.split("[\\s\\n]+"))
            .map(String::toLowerCase)
            .filter(w -> w.length() > 4)
            .distinct()
            .sorted()
            .collect(Collectors.toList());
        System.out.println("  " + longWords);

        // Challenge #7: Sequential vs Parallel benchmark
        System.out.println("\nChallenge #7: Sequential vs Parallel benchmark");
        List<Integer> bigList = IntStream.rangeClosed(1, 1_000_000).boxed().collect(Collectors.toList());

        long t1 = System.currentTimeMillis();
        long seqCount = bigList.stream().filter(n -> isPrime(n)).count();
        long seqTime = System.currentTimeMillis() - t1;

        long t2 = System.currentTimeMillis();
        long parCount = bigList.parallelStream().filter(n -> isPrime(n)).count();
        long parTime = System.currentTimeMillis() - t2;

        System.out.printf("  Sequential: %d primes in %d ms%n", seqCount, seqTime);
        System.out.printf("  Parallel:   %d primes in %d ms%n", parCount, parTime);
        System.out.printf("  Speedup:    %.1fx%n", Math.max(1.0, (double)seqTime / Math.max(1, parTime)));
    }

    static boolean isPrime(int n) {
        if (n < 2) return false;
        for (int i = 2; i * i <= n; i++) if (n % i == 0) return false;
        return true;
    }
}
