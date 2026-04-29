// =============================================================================
// Chapter 12 - Generics
// =============================================================================
// Run: javac Generics.java && java Generics
// =============================================================================

import java.util.*;

public class Generics {

    public static void main(String[] args) {
        System.out.println("=== Chapter 12: Generics ===\n");

        demonstrateGenericClass();
        demonstrateGenericMethod();
        demonstrateWildcards();
        demonstrateTypeErasure();
        runChallenges();
    }

    static void demonstrateGenericClass() {
        System.out.println("--- Generic Box<T> ---");
        Box<String>  strBox = new Box<>("Hello");
        Box<Integer> intBox = new Box<>(42);
        Box<List<String>> nested = new Box<>(Arrays.asList("a", "b", "c"));

        System.out.println("String box: " + strBox.get());
        System.out.println("int box:    " + intBox.get());
        System.out.println("nested box: " + nested.get() + "\n");
    }

    static void demonstrateGenericMethod() {
        System.out.println("--- Generic Methods ---");
        System.out.println("max(3, 7) = "       + max(3, 7));
        System.out.println("max('a', 'z') = "   + max('a', 'z'));
        System.out.println("max(\"hello\", \"world\") = " + max("hello", "world"));
        System.out.println();
    }

    static void demonstrateWildcards() {
        System.out.println("--- Wildcards: ?, extends, super ---");

        List<Integer> ints    = Arrays.asList(1, 2, 3, 4, 5);
        List<Double>  doubles = Arrays.asList(1.5, 2.5, 3.5);

        // ? extends Number — PECS Producer: can read as Number, cannot add
        System.out.printf("Sum of ints:    %.1f%n", sumNumbers(ints));
        System.out.printf("Sum of doubles: %.1f%n", sumNumbers(doubles));

        // ? super Integer — PECS Consumer: can add Integer, reads as Object
        List<Number> numbers = new ArrayList<>();
        addIntegers(numbers);
        System.out.println("After addIntegers: " + numbers);

        // Unbounded wildcard
        printAny(Arrays.asList("a", "b", "c"));
        printAny(ints);
        System.out.println();
    }

    // PECS Producer: extends — read from this list
    static double sumNumbers(List<? extends Number> list) {
        return list.stream().mapToDouble(Number::doubleValue).sum();
    }

    // PECS Consumer: super — write to this list
    static void addIntegers(List<? super Integer> list) {
        list.add(1); list.add(2); list.add(3);
    }

    static void printAny(List<?> list) {
        System.out.print("printAny: ");
        for (Object o : list) System.out.print(o + " ");
        System.out.println();
    }

    static void demonstrateTypeErasure() {
        System.out.println("--- Type Erasure ---");
        List<String>  strings = new ArrayList<>();
        List<Integer> ints    = new ArrayList<>();

        System.out.println("List<String>.getClass() == List<Integer>.getClass(): "
            + (strings.getClass() == ints.getClass())); // true! Both are java.util.ArrayList

        // instanceof with generic type is NOT possible
        // if (strings instanceof List<String>) { }  // compile error
        System.out.println("(strings instanceof List): " + (strings instanceof List));
        System.out.println("=> Type parameter erased at runtime. Only raw type visible.\n");
    }

    // =========================================================================
    // CHALLENGES
    // =========================================================================
    static void runChallenges() {
        System.out.println("=== Challenges ===\n");

        // Challenge #1: Pair<A, B>
        System.out.println("Challenge #1: Generic Pair");
        Pair<String, Integer> p = new Pair<>("Alice", 30);
        System.out.println("  Pair: " + p);
        System.out.println("  Swapped: " + p.swap());

        // Challenge #2: Generic Stack<T>
        System.out.println("\nChallenge #2: Generic Stack<T>");
        Stack<String> stack = new Stack<>();
        stack.push("first"); stack.push("second"); stack.push("third");
        System.out.println("  peek: " + stack.peek());
        System.out.println("  pop:  " + stack.pop());
        System.out.println("  pop:  " + stack.pop());
        System.out.println("  size: " + stack.size());

        // Challenge #3: Generic max()
        System.out.println("\nChallenge #3: Generic max()");
        System.out.println("  max(10, 20) = " + max(10, 20));
        System.out.println("  max of [3,1,4,1,5,9] = " + maxInList(Arrays.asList(3,1,4,1,5,9)));

        // Challenge #4: PECS copy
        System.out.println("\nChallenge #4: Generic copy with PECS");
        List<Integer>  src  = Arrays.asList(1, 2, 3);
        List<Number>   dest = new ArrayList<>();
        copy(src, dest);
        System.out.println("  Copied: " + dest);
    }

    // Challenge #3: max using bounded type parameter
    static <T extends Comparable<T>> T max(T a, T b) {
        return a.compareTo(b) >= 0 ? a : b;
    }

    static <T extends Comparable<T>> T maxInList(List<T> list) {
        if (list.isEmpty()) throw new NoSuchElementException();
        T max = list.get(0);
        for (T item : list) if (item.compareTo(max) > 0) max = item;
        return max;
    }

    // Challenge #4: PECS — copy from producer (extends) to consumer (super)
    static <T> void copy(List<? extends T> src, List<? super T> dest) {
        for (T item : src) dest.add(item);
    }
}

// =============================================================================
// Generic Box<T> — Challenge reference class
// =============================================================================
class Box<T> {
    private final T value;
    public Box(T value) { this.value = value; }
    public T get() { return value; }

    public <R> Box<R> map(java.util.function.Function<T, R> fn) {
        return new Box<>(fn.apply(value));
    }
    @Override public String toString() { return "Box[" + value + "]"; }
}

// =============================================================================
// Generic Pair<A, B> — Challenge #1
// =============================================================================
class Pair<A, B> {
    private final A first;
    private final B second;

    public Pair(A first, B second) {
        this.first  = first;
        this.second = second;
    }

    public A getFirst()  { return first; }
    public B getSecond() { return second; }

    public Pair<B, A> swap() { return new Pair<>(second, first); }

    @Override public String toString() { return "(" + first + ", " + second + ")"; }
}

// =============================================================================
// Generic Stack<T> backed by array — Challenge #2
// =============================================================================
class Stack<T> {
    private Object[] data = new Object[16];
    private int    size = 0;

    public void push(T item) {
        ensureCapacity();
        data[size++] = item;
    }

    @SuppressWarnings("unchecked")
    public T pop() {
        if (isEmpty()) throw new EmptyStackException();
        T item = (T) data[--size];
        data[size] = null; // prevent memory leak
        return item;
    }

    @SuppressWarnings("unchecked")
    public T peek() {
        if (isEmpty()) throw new EmptyStackException();
        return (T) data[size - 1];
    }

    public boolean isEmpty() { return size == 0; }
    public int     size()    { return size; }

    private void ensureCapacity() {
        if (size == data.length) {
            data = Arrays.copyOf(data, data.length * 2);
        }
    }
}
