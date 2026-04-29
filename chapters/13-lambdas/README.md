# Chapter 13 — Lambdas & Functional Programming

---

## ELI5 — Explain Like You're 10

A **lambda** is a tiny function you can write inline without giving it a name. Instead of:
```java
// Old way — create a whole class just to say "add x + y":
Adder a = new Adder() {
    public int add(int x, int y) { return x + y; }
};
```
You write:
```java
// Lambda — same thing, much shorter:
Adder a = (x, y) -> x + y;
```
Lambdas are like sticky notes with instructions. You write the note, hand it to someone, and they follow it later.

---

## Background

Java 8 (2014) introduced lambdas — the biggest language change since generics. Combined with Streams, they enable a **functional programming style**:
- Functions as first-class values (pass functions as arguments)
- Less boilerplate
- Easier parallelism via Streams

A lambda can only be used where a **functional interface** is expected (one abstract method).

---

## Lambda Syntax

```java
// Full form:
(int x, int y) -> { return x + y; }

// Type inference (compiler knows types from context):
(x, y) -> { return x + y; }

// Expression body (single expression — no braces, no return):
(x, y) -> x + y

// Single parameter — parentheses optional:
x -> x * 2
(x) -> x * 2  // same

// No parameters:
() -> System.out.println("hello")
() -> { System.out.println("hello"); return 42; }

// With exception:
() -> { try { Thread.sleep(1000); } catch (InterruptedException e) { throw new RuntimeException(e); } }
```

---

## Functional Interfaces

```java
// @FunctionalInterface ensures exactly one abstract method:
@FunctionalInterface
interface Transformer<T, R> {
    R transform(T input);
    // Can have default methods — still functional:
    default Transformer<T, R> andLog() {
        return input -> {
            R result = transform(input);
            System.out.println("Input: " + input + " → Output: " + result);
            return result;
        };
    }
}

Transformer<String, Integer> lengthOf = s -> s.length();
System.out.println(lengthOf.transform("hello"));  // 5
```

---

## Built-in Functional Interfaces — java.util.function

```java
import java.util.function.*;

// Predicate<T> — T → boolean (test a condition):
Predicate<String> isLong = s -> s.length() > 5;
isLong.test("hello");    // false
isLong.test("goodbye");  // true
isLong.negate();         // Predicate that reverses result
isLong.and(s -> s.startsWith("g"));  // both conditions
isLong.or(s -> s.isEmpty());         // either condition

// Function<T, R> — T → R (transform):
Function<String, Integer> length = String::length;
Function<Integer, String> intToStr = i -> "Number: " + i;
length.apply("hello");           // 5
length.andThen(intToStr).apply("hello");  // "Number: 5" (compose)
length.compose(s -> s.toUpperCase()).apply("hello");  // 5 (run UPPER first, then length)

// BiFunction<T, U, R> — (T, U) → R:
BiFunction<String, Integer, String> repeat = (s, n) -> s.repeat(n);
repeat.apply("ab", 3);  // "ababab"

// Consumer<T> — T → void (side effect only):
Consumer<String> printer = System.out::println;
printer.accept("hello");  // prints "hello"
Consumer<String> logger = s -> System.err.println("[LOG] " + s);
printer.andThen(logger).accept("msg");  // prints then logs

// BiConsumer<T, U> — (T, U) → void:
BiConsumer<String, Integer> print = (s, n) -> System.out.println(s + ": " + n);

// Supplier<T> — () → T (provide a value):
Supplier<String> greeting = () -> "Hello, World!";
greeting.get();  // "Hello, World!"

// UnaryOperator<T> — T → T (same type in/out):
UnaryOperator<String> toUpper = String::toUpperCase;
toUpper.apply("hello");  // "HELLO"

// BinaryOperator<T> — (T, T) → T:
BinaryOperator<Integer> add = Integer::sum;
add.apply(3, 4);  // 7

// Primitive specializations (avoid autoboxing):
IntPredicate isEven = n -> n % 2 == 0;
IntFunction<String> intToString = i -> "val=" + i;
IntUnaryOperator doubleIt = n -> n * 2;
IntBinaryOperator max = Math::max;
IntSupplier random = () -> (int)(Math.random() * 100);
IntConsumer print = System.out::println;
ToIntFunction<String> strLen = String::length;
```

---

## Method References — Shorthand for Lambdas

```java
// Four types of method references:

// 1. Static method reference:
Function<String, Integer> parser = Integer::parseInt;
// Same as: s -> Integer.parseInt(s)

// 2. Instance method reference on a particular instance:
String prefix = "Hello: ";
Function<String, String> addPrefix = prefix::concat;
// Same as: s -> prefix.concat(s)

// 3. Instance method reference on an arbitrary instance of a type:
Function<String, String> toUpper = String::toUpperCase;
// Same as: s -> s.toUpperCase()
// The first argument becomes the receiver

// 4. Constructor reference:
Supplier<ArrayList<String>> listMaker = ArrayList::new;
// Same as: () -> new ArrayList<String>()
Function<Integer, int[]> arrayMaker = int[]::new;
// Same as: n -> new int[n]

// When to use method reference vs lambda:
// Method reference — when lambda just calls one method, no transformation needed
// Lambda — when you need custom logic, combining multiple calls, or the syntax is clearer

// Examples:
List<String> names = List.of("Charlie", "Alice", "Bob");
names.stream()
    .sorted(String::compareTo)    // method ref — clear and concise
    .forEach(System.out::println) // method ref — common idiom
```

---

## Variable Capture — Effectively Final

```java
// Lambdas can capture local variables from enclosing scope:
int multiplier = 3;  // must be effectively final (not reassigned)
Function<Integer, Integer> triple = x -> x * multiplier;

// ILLEGAL — reassigning a captured variable:
int count = 0;
Runnable r = () -> count++;  // compile error! count is not effectively final

// Workaround for mutation — use an array or AtomicInteger:
int[] countArr = {0};
Runnable r2 = () -> countArr[0]++;  // OK — array reference is final, not its contents
AtomicInteger atomicCount = new AtomicInteger(0);
Runnable r3 = () -> atomicCount.incrementAndGet();  // OK

// Instance fields and static fields CAN be mutated in lambdas:
class Counter {
    int count = 0;  // instance field
    Runnable increment = () -> count++;  // OK — captures 'this', not count directly
}
```

---

## Composing Functions

```java
// Function composition:
Function<Integer, Integer> times2 = x -> x * 2;
Function<Integer, Integer> plus3 = x -> x + 3;

// andThen: f.andThen(g) = g(f(x))
Function<Integer, Integer> times2ThenPlus3 = times2.andThen(plus3);
times2ThenPlus3.apply(5);  // (5*2)+3 = 13

// compose: f.compose(g) = f(g(x)) — opposite order
Function<Integer, Integer> plus3ThenTimes2 = times2.compose(plus3);
plus3ThenTimes2.apply(5);  // (5+3)*2 = 16

// Predicate composition:
Predicate<Integer> isEven = n -> n % 2 == 0;
Predicate<Integer> isPositive = n -> n > 0;
Predicate<Integer> isEvenAndPositive = isEven.and(isPositive);
Predicate<Integer> isEvenOrPositive = isEven.or(isPositive);
Predicate<Integer> isOdd = isEven.negate();
```

---

## Common Lambda Patterns

```java
// Sort with lambda:
List<String> names = new ArrayList<>(List.of("Charlie", "Alice", "Bob"));
names.sort((a, b) -> a.compareTo(b));           // ascending
names.sort(Comparator.naturalOrder());           // cleaner
names.sort(Comparator.reverseOrder());           // descending
names.sort(Comparator.comparingInt(String::length)); // by length
names.sort(Comparator.comparingInt(String::length)
           .thenComparing(Comparator.naturalOrder())); // by length, then alphabetical

// Runnable as lambda:
Thread t = new Thread(() -> System.out.println("Running"));

// Callable as lambda:
Callable<String> task = () -> "result";

// Comparator as lambda:
Comparator<Person> byAge = (p1, p2) -> p1.getAge() - p2.getAge();
Comparator<Person> byName = Comparator.comparing(Person::getName);
Comparator<Person> byAgeThenName = byAge.thenComparing(byName);
```

---

## Closures and Lexical Scoping

Java lambdas are closures — they close over variables in their enclosing scope. However, Java only allows capturing **effectively final** variables (to prevent data races in concurrent code).

```java
// Lambda remembers variables from the outer scope:
String greeting = "Hello";
Consumer<String> greeter = name -> System.out.println(greeting + ", " + name);
greeter.accept("Alice");  // "Hello, Alice" — greeting captured

// Lambda capturing in a loop — common bug pattern:
List<Runnable> tasks = new ArrayList<>();
for (int i = 0; i < 5; i++) {
    final int fi = i;  // must be effectively final
    tasks.add(() -> System.out.println(fi));  // captures fi, not i
}
// Each task prints 0, 1, 2, 3, 4 respectively
```

---

## Interview Questions

### Basic

**Q1: What is a lambda expression?**
A concise way to represent an anonymous function (a block of code) that can be passed as an argument or stored in a variable. Syntax: `(params) -> body`. Can only be used where a functional interface is expected.

**Q2: What is a functional interface?**
An interface with exactly one abstract method. Annotated with `@FunctionalInterface` (optional but recommended). Examples: Runnable, Callable, Comparator, Function, Predicate, Consumer, Supplier.

**Q3: What is the difference between a lambda and an anonymous class?**
Lambda: concise, no new class created (uses invokedynamic bytecode), `this` refers to enclosing class. Anonymous class: always creates a new class file, `this` refers to the anonymous class instance, can have state and multiple methods.

**Q4: What are the four types of method references?**
(1) Static: `ClassName::staticMethod`. (2) Instance on specific object: `instance::method`. (3) Instance on arbitrary instance of type: `ClassName::instanceMethod`. (4) Constructor: `ClassName::new`.

**Q5: What does "effectively final" mean?**
A variable that is not declared `final` but is never assigned a value after initialization. Lambdas can only capture variables that are effectively final. Java enforces this to prevent concurrency issues where a lambda might outlive the scope and find a changed variable.

### Intermediate

**Q6: What is the difference between `Function.andThen()` and `Function.compose()`?**
`f.andThen(g)` applies f first, then g: result is `g(f(x))`. `f.compose(g)` applies g first, then f: result is `f(g(x))`. Both produce a new composed Function.

**Q7: How do Predicate's `and()`, `or()`, and `negate()` work?**
`and(other)`: returns Predicate that is true only when both are true (short-circuit AND). `or(other)`: true when either is true (short-circuit OR). `negate()`: reverses the result. These enable building complex predicates from simpler ones.

**Q8: What are the primitive functional interfaces and why use them?**
`IntPredicate`, `LongFunction`, `DoubleSupplier`, etc. — avoid autoboxing/unboxing overhead. `IntPredicate.test(5)` avoids boxing 5 into Integer. Important for performance-sensitive code with many elements.

**Q9: Can a lambda throw a checked exception?**
Not easily. The functional interface's abstract method must declare the checked exception in its `throws` clause. Standard interfaces (Function, Predicate) don't. Workaround: wrap in unchecked exception, or define a custom functional interface that declares the exception.

**Q10: What is `Consumer.andThen()`?**
Chains two consumers: first runs this consumer, then the other. Both receive the same input. Used to perform multiple side effects without explicitly calling each one.

### Advanced / Tricky

**Q11: How are lambdas implemented in bytecode? Is a new class created?**
Lambdas use `invokedynamic` bytecode instruction (added in Java 7). At runtime, a lambda factory creates an object implementing the functional interface. Unlike anonymous classes, no `.class` file is generated at compile time — the implementation is created dynamically. This is faster class loading and allows JVM to optimize.

**Q12: What is the difference between `this` in a lambda and in an anonymous class?**
In a lambda: `this` refers to the enclosing class (not the lambda). Lambdas don't have their own `this`. In an anonymous class: `this` refers to the anonymous class instance. Outer class accessed with `OuterClass.this`.

**Q13: What is a closure? Is a Java lambda a closure?**
A closure is a function that captures variables from its enclosing scope. Java lambdas are closures — they capture effectively final variables. Unlike closures in some languages (JavaScript), Java lambdas cannot capture mutable local variables (only effectively final). They CAN capture mutable state via objects (arrays, AtomicInteger, fields).

**Q14: Can you serialize a lambda?**
Yes — if the functional interface extends Serializable. But it's not recommended: serialized lambdas are brittle (tied to implementation details), and deserialization may fail if the class changes. Better to serialize data, not behavior.

**Q15: What is `Comparator.comparing()` and how does it use lambdas/method references?**
`Comparator.comparing(keyExtractor)` creates a Comparator that extracts a key and compares by it. Example: `Comparator.comparing(Person::getName)` creates a Comparator that extracts the name and uses String's natural order. Chain with `.thenComparing()` for secondary sort. Can use `.reversed()` for descending order.

---

## Quick Reference

| Syntax | Meaning |
|--------|---------|
| `(x, y) -> x + y` | Lambda with two params |
| `x -> x * 2` | Single param, expression body |
| `() -> "hello"` | No params |
| `ClassName::staticMethod` | Static method ref |
| `instance::method` | Instance method ref on specific object |
| `ClassName::instanceMethod` | Instance method ref on arbitrary instance |
| `ClassName::new` | Constructor reference |
| `Predicate.and/or/negate` | Combine predicates |
| `Function.andThen/compose` | Compose functions |
| `Consumer.andThen` | Chain consumers |
| Effectively final | Local var never reassigned after init |
| invokedynamic | How JVM implements lambdas |
