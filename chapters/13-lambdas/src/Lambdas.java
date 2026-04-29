// =============================================================================
// Chapter 13 - Lambdas & Functional Interfaces
// =============================================================================
// Run: javac Lambdas.java && java Lambdas
// =============================================================================

import java.util.*;
import java.util.function.*;

public class Lambdas {

    public static void main(String[] args) {
        System.out.println("=== Chapter 13: Lambdas & Functional Interfaces ===\n");

        demonstrateCoreFunctionalInterfaces();
        demonstrateMethodReferences();
        demonstrateFunctionComposition();
        demonstratePredicateComposition();
        runChallenges();
    }

    static void demonstrateCoreFunctionalInterfaces() {
        System.out.println("--- Core Functional Interfaces ---");

        // Supplier<T> — produces a value
        Supplier<String> greeting = () -> "Hello, World!";
        System.out.println("Supplier: " + greeting.get());

        // Consumer<T> — consumes a value, returns void
        Consumer<String> printer = s -> System.out.println("Consumer: " + s);
        printer.accept("Learning Lambdas");

        // BiConsumer<T, U> — consumes two values
        BiConsumer<String, Integer> repeat = (s, n) -> System.out.println("BiConsumer: " + s.repeat(n));
        repeat.accept("Java! ", 3);

        // Function<T, R> — maps T to R
        Function<String, Integer> length = String::length;
        System.out.println("Function String::length: " + length.apply("interview"));

        // BiFunction<T, U, R> — maps (T, U) to R
        BiFunction<String, Integer, String> repeat2 = (s, n) -> s.repeat(n);
        System.out.println("BiFunction repeat: " + repeat2.apply("go! ", 3));

        // Predicate<T> — returns boolean
        Predicate<String> isLong = s -> s.length() > 5;
        System.out.println("Predicate 'isLong' for 'interview': " + isLong.test("interview"));

        // UnaryOperator<T> — Function<T,T>
        UnaryOperator<String> trim = String::trim;
        System.out.println("UnaryOperator trim: '" + trim.apply("  hello  ") + "'");

        // BinaryOperator<T> — BiFunction<T,T,T>
        BinaryOperator<Integer> sum = Integer::sum;
        System.out.println("BinaryOperator sum(3,4): " + sum.apply(3, 4) + "\n");
    }

    static void demonstrateMethodReferences() {
        System.out.println("--- Method References ---");
        List<String> words = Arrays.asList("hello", "java", "lambda", "world");

        // Static method reference
        // s -> Integer.parseInt(s)
        Function<String, Integer> parse = Integer::parseInt;
        System.out.println("parseInt('42') = " + parse.apply("42"));

        // Unbound instance method: first param = receiver
        // s -> s.toUpperCase()
        words.stream().map(String::toUpperCase).forEach(System.out::println);

        // Bound instance method: fixed receiver
        String prefix = "hel";
        Predicate<String> startsWith = prefix::startsWith;  // "hel".startsWith(s) — reversed!
        // NOTE: s -> s.startsWith(prefix) is more readable for filtering
        Predicate<String> startsWithHel = s -> s.startsWith(prefix);
        words.stream().filter(startsWithHel)
             .forEach(w -> System.out.println(w + " starts with '" + prefix + "'"));

        // Constructor reference
        Function<String, StringBuilder> sbFactory = StringBuilder::new;
        StringBuilder sb = sbFactory.apply("initial");
        System.out.println("Constructor ref: " + sb + "\n");
    }

    static void demonstrateFunctionComposition() {
        System.out.println("--- Function Composition ---");

        // andThen: f.andThen(g) = g(f(x))
        Function<String, String> trim  = String::trim;
        Function<String, String> lower = String::toLowerCase;
        Function<String, String> clean = trim.andThen(lower);

        System.out.println("clean('  HELLO  ') = '" + clean.apply("  HELLO  ") + "'");

        // compose: f.compose(g) = f(g(x)) — reverse order
        Function<Integer, Integer> times2 = x -> x * 2;
        Function<Integer, Integer> plus3  = x -> x + 3;
        Function<Integer, Integer> thenTimes = plus3.compose(times2); // times2 first
        System.out.println("(x+3).compose(x*2) at x=5: " + thenTimes.apply(5)); // (5*2)+3 = 13

        // Chain multiple transformations
        Function<String, String> pipeline = ((Function<String, String>) String::trim)
            .andThen(String::toLowerCase)
            .andThen(s -> s.replaceAll("\\s+", "_"));
        System.out.println("Pipeline '  Hello World  ': " + pipeline.apply("  Hello World  ") + "\n");
    }

    static void demonstratePredicateComposition() {
        System.out.println("--- Predicate Composition ---");

        Predicate<String> notNull  = Objects::nonNull;
        Predicate<String> notBlank = s -> !s.isBlank();
        Predicate<String> longWord = s -> s.length() > 4;

        Predicate<String> valid = notNull.and(notBlank).and(longWord);
        Predicate<String> either = notBlank.or(longWord);
        Predicate<String> notLong = longWord.negate();

        List<String> inputs = Arrays.asList("hi", "hello", "", "   ", null, "java", "world");
        System.out.println("Valid (not-null, not-blank, length>4):");
        inputs.stream().filter(notNull).filter(valid)
              .forEach(s -> System.out.println("  ✓ '" + s + "'"));
        System.out.println();
    }

    // =========================================================================
    // CHALLENGES
    // =========================================================================
    static void runChallenges() {
        System.out.println("=== Challenges ===\n");

        // Challenge #1: Predicate filtering
        System.out.println("Challenge #1: Filter employees");
        List<Employee> employees = Arrays.asList(
            new Employee("Alice", "Engineering", 95000),
            new Employee("Bob",   "Marketing",   70000),
            new Employee("Carol", "Engineering", 80000),
            new Employee("Dave",  "HR",           60000)
        );
        Predicate<Employee> inEngineering = e -> e.dept().equals("Engineering");
        Predicate<Employee> highSalary    = e -> e.salary() > 80000;

        System.out.println("  Engineering AND salary > 80k:");
        employees.stream()
                 .filter(inEngineering.and(highSalary))
                 .forEach(e -> System.out.println("    " + e));

        // Challenge #2: Function pipeline
        System.out.println("\nChallenge #2: Text normalization pipeline");
        Function<String, String> normalize = ((Function<String, String>) String::trim)
            .andThen(String::toLowerCase)
            .andThen(s -> s.replaceAll("[^a-z0-9 ]", ""))
            .andThen(s -> s.replaceAll("\\s+", " "));

        List<String> raw = Arrays.asList("  Hello, World! ", " JAVA  8   ", "  Lambdas!! ");
        raw.forEach(s -> System.out.println("  '" + s + "' → '" + normalize.apply(s) + "'"));

        // Challenge #3: Memoization
        System.out.println("\nChallenge #3: Memoized Fibonacci");
        Function<Integer, Long> fib = memoize(n -> fibonacci(n));
        System.out.println("  fib(10) = " + fib.apply(10));
        System.out.println("  fib(40) = " + fib.apply(40));

        // Challenge #4: Configurable validator
        System.out.println("\nChallenge #4: Validator composition");
        Validator<String> passwordValidator = Validator.<String>of()
            .check(s -> s.length() >= 8, "Too short (min 8 chars)")
            .check(s -> s.chars().anyMatch(Character::isUpperCase), "Needs uppercase")
            .check(s -> s.chars().anyMatch(Character::isDigit), "Needs a digit");

        List<String> passwords = Arrays.asList("abc", "abcdefgh", "Abcdefgh", "Abcdef1h");
        for (String pw : passwords) {
            List<String> errors = passwordValidator.validate(pw);
            System.out.printf("  %-12s → %s%n", pw, errors.isEmpty() ? "VALID" : errors);
        }

        // Challenge #5: Manual map/filter/reduce
        System.out.println("\nChallenge #5: Manual map/filter/reduce");
        List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        List<Integer> mapped   = map(numbers, x -> x * x);
        List<Integer> filtered = filter(mapped, x -> x > 25);
        int total              = reduce(filtered, 0, Integer::sum);
        System.out.println("  squares of 1-10: " + mapped);
        System.out.println("  > 25: " + filtered);
        System.out.println("  sum:  " + total);
    }

    // Challenge #3: Memoization wrapper
    static <T, R> Function<T, R> memoize(Function<T, R> fn) {
        Map<T, R> cache = new HashMap<>();
        return input -> cache.computeIfAbsent(input, fn);
    }

    static long fibonacci(int n) {
        if (n <= 1) return n;
        return fibonacci(n - 1) + fibonacci(n - 2);
    }

    // Challenge #5: Manual implementations
    static <T, R> List<R> map(List<T> list, Function<T, R> fn) {
        List<R> result = new ArrayList<>();
        for (T item : list) result.add(fn.apply(item));
        return result;
    }

    static <T> List<T> filter(List<T> list, Predicate<T> pred) {
        List<T> result = new ArrayList<>();
        for (T item : list) if (pred.test(item)) result.add(item);
        return result;
    }

    static <T> T reduce(List<T> list, T identity, BinaryOperator<T> op) {
        T result = identity;
        for (T item : list) result = op.apply(result, item);
        return result;
    }

    record Employee(String name, String dept, double salary) {}

    // Challenge #4: Validator builder
    static class Validator<T> {
        private final List<Map.Entry<Predicate<T>, String>> checks = new ArrayList<>();

        static <T> Validator<T> of() { return new Validator<>(); }

        Validator<T> check(Predicate<T> predicate, String errorMessage) {
            checks.add(Map.entry(predicate, errorMessage));
            return this;
        }

        List<String> validate(T value) {
            List<String> errors = new ArrayList<>();
            for (Map.Entry<Predicate<T>, String> entry : checks) {
                if (!entry.getKey().test(value)) errors.add(entry.getValue());
            }
            return errors;
        }
    }
}
