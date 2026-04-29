# Chapter 12 — Generics

---

## ELI5 — Explain Like You're 10

Imagine a box. A **generic box** can be declared "this is a box for apples" or "this is a box for toys." You put the type label on the box when you make it. Now the box knows what's inside, so when you reach in, you KNOW you're getting an apple (or a toy) — you don't have to guess.

Before generics, Java's boxes held "anything" (Object), and you had to check what you got out and do a cast. With generics, the compiler checks for you!

---

## Background

Generics were introduced in Java 5. Before generics: collections held `Object`, requiring casts everywhere, with runtime `ClassCastException` possible. Generics move these errors to compile time.

**Key insight:** Generics are COMPILE-TIME ONLY. At runtime, generic types are erased (type erasure) — `List<String>` becomes `List` at runtime. This maintains backward compatibility with pre-generics code.

---

## Basic Generic Classes and Methods

```java
// Generic class:
public class Box<T> {    // T is a type parameter (convention: T, E, K, V, R, N)
    private T value;

    public Box(T value) { this.value = value; }
    public T getValue() { return value; }
    public void setValue(T value) { this.value = value; }

    @Override public String toString() { return "Box[" + value + "]"; }
}

Box<String> strBox = new Box<>("hello");
String s = strBox.getValue();  // no cast needed!
// strBox.setValue(42);  // compile error — type safety!

Box<Integer> intBox = new Box<>(42);
int n = intBox.getValue();  // autoboxed to int

// Java 7+ diamond operator — type inferred:
Box<String> box = new Box<>("hello");  // <> infers String from declaration
```

---

## Generic Methods

```java
// Generic method — type parameter BEFORE return type:
public static <T> T getFirst(List<T> list) {
    if (list.isEmpty()) return null;
    return list.get(0);
}

// Multiple type parameters:
public static <K, V> Map<V, K> invertMap(Map<K, V> original) {
    Map<V, K> result = new HashMap<>();
    original.forEach((k, v) -> result.put(v, k));
    return result;
}

// Generic method in a generic class:
public class Pair<A, B> {
    private A first;
    private B second;

    public Pair(A first, B second) {
        this.first = first;
        this.second = second;
    }

    public A getFirst() { return first; }
    public B getSecond() { return second; }

    // Static generic method:
    public static <X, Y> Pair<X, Y> of(X x, Y y) {
        return new Pair<>(x, y);
    }

    // Swap returns Pair<B, A>:
    public Pair<B, A> swap() {
        return new Pair<>(second, first);
    }
}

Pair<String, Integer> p = Pair.of("hello", 42);  // type inferred
```

---

## Bounded Type Parameters

```java
// Upper bound — T must be Number or a subtype:
public static <T extends Number> double sum(List<T> list) {
    double total = 0;
    for (T item : list) {
        total += item.doubleValue();  // can call Number methods!
    }
    return total;
}

sum(List.of(1, 2, 3));           // works: Integer extends Number
sum(List.of(1.5, 2.5));          // works: Double extends Number
// sum(List.of("hello"));         // compile error: String not a Number

// Multiple bounds — T must be Comparable AND Serializable:
public <T extends Comparable<T> & Serializable> T findMax(List<T> list) {
    return list.stream().max(Comparator.naturalOrder()).orElse(null);
}

// Class bound must come FIRST (only one class allowed), interfaces after:
<T extends AbstractBase & Interface1 & Interface2>  // OK
// <T extends Interface1 & AbstractBase>            // compile error: class must be first
```

---

## Wildcards — The Tricky Part

### Upper Bounded Wildcard — `? extends T`

```java
// ? extends Number — "some subtype of Number" (read-only pattern):
public static double sumList(List<? extends Number> list) {
    double sum = 0;
    for (Number n : list) sum += n.doubleValue();
    return sum;
}

sumList(new ArrayList<Integer>());  // OK
sumList(new ArrayList<Double>());   // OK
sumList(new ArrayList<Number>());   // OK

// WHY you can't add to List<? extends Number>:
List<? extends Number> list = new ArrayList<Integer>();
// list.add(3.14);   // compile error! Could be a List<Integer>
// list.add(42);     // compile error! same reason
// (You CAN read from it — guaranteed to get a Number)
```

### Lower Bounded Wildcard — `? super T`

```java
// ? super Integer — "Integer or any supertype" (write-only pattern):
public static void addNumbers(List<? super Integer> list) {
    list.add(1);   // OK — adding Integer to any list of Integer or supertype
    list.add(42);  // OK
}

addNumbers(new ArrayList<Integer>());  // OK
addNumbers(new ArrayList<Number>());   // OK
addNumbers(new ArrayList<Object>());   // OK

// WHY reading from List<? super Integer> gives Object:
List<? super Integer> list = new ArrayList<Object>();
Object o = list.get(0);  // only safe return type is Object
// Integer i = list.get(0);  // compile error — might be Object, not Integer
```

### Unbounded Wildcard — `?`

```java
// Use when the type doesn't matter:
public static void printList(List<?> list) {
    for (Object o : list) System.out.println(o);
}

// List<?> is NOT the same as List<Object>:
List<Integer> ints = List.of(1, 2, 3);
printList(ints);             // OK — List<?> accepts List<Integer>
// List<Object> objs = ints; // compile error — List<Integer> is NOT a List<Object>
```

---

## PECS — Producer Extends, Consumer Super

**Mnemonic:** If the collection **produces** elements for you to read → use `? extends T`. If the collection **consumes** elements you write to it → use `? super T`.

```java
// Copy elements from src to dst:
public static <T> void copy(List<? extends T> src, List<? super T> dst) {
    for (T item : src) {   // src produces T — extends
        dst.add(item);     // dst consumes T — super
    }
}

List<Integer> src = List.of(1, 2, 3);
List<Number> dst = new ArrayList<>();
copy(src, dst);  // T inferred as Integer (or Number)
```

---

## Type Erasure — What Happens at Runtime

```java
// Compile time:
List<String> list = new ArrayList<String>();
String s = list.get(0);

// After type erasure (what bytecode looks like):
List list = new ArrayList();
String s = (String) list.get(0);  // compiler inserts cast!

// Consequences of type erasure:
// 1. Cannot use instanceof with generic type:
if (list instanceof List<String>) { }  // compile error!
if (list instanceof List<?>) { }       // OK — wildcard erasure

// 2. Cannot create generic arrays:
T[] arr = new T[10];    // compile error!
T[] arr = (T[]) new Object[10];  // workaround (unchecked)

// 3. Cannot instantiate generic type:
T obj = new T();  // compile error — T is unknown at runtime

// 4. Static fields/methods can't use class type parameter:
class Box<T> {
    static T instance;  // compile error — T doesn't exist at class level for static
}

// 5. Overloading by generic type only fails:
void process(List<String> list) { }
void process(List<Integer> list) { }  // compile error — same erasure! List, List
```

---

## Generic Interfaces and Inheritance

```java
// Interface with generics:
public interface Repository<T, ID> {
    Optional<T> findById(ID id);
    List<T> findAll();
    T save(T entity);
    void deleteById(ID id);
}

// Implementation — specify type arguments:
public class UserRepository implements Repository<User, Long> {
    @Override
    public Optional<User> findById(Long id) { ... }
    // ...
}

// Generic interface extending generic interface:
interface CrudRepository<T, ID> extends Repository<T, ID> {
    long count();
    boolean existsById(ID id);
}

// Inheritance with generics:
class NumberBox<T extends Number> extends Box<T> {
    NumberBox(T value) { super(value); }
    double doubleValue() { return getValue().doubleValue(); }
}
```

---

## Common Pitfalls

| Pitfall | Detail |
|---------|--------|
| `List<Object>` ≠ `List<String>` | Generics are NOT covariant (unlike arrays) |
| Cannot add to `? extends T` | Compiler doesn't know exact type — could violate type safety |
| Type erasure runtime checks | `instanceof List<String>` compile error |
| Generic array creation | `new T[10]` compile error — use `new Object[10]` with cast |
| Heap pollution | Mixing generics and raw types can cause ClassCastException at unexpected points |
| @SuppressWarnings("unchecked") | Only suppress when you've manually verified type safety |

---

## Interview Questions

### Basic

**Q1: What are generics in Java?**
A compile-time mechanism allowing types to be parameterized. `List<String>` is a list that holds only Strings — enforced by the compiler. Eliminates runtime ClassCastExceptions and removes the need for explicit casts. Introduced in Java 5.

**Q2: What is type erasure?**
Generic type information is removed at compile time. `List<String>` becomes `List` at runtime. The compiler inserts appropriate casts. Reason: backward compatibility with pre-Java-5 code. Consequence: can't use `instanceof List<String>`, can't create `new T[]`.

**Q3: What is the diamond operator `<>`?**
Java 7+ shorthand. Instead of `Box<String> b = new Box<String>("hello")`, write `Box<String> b = new Box<>("hello")`. The compiler infers the type argument from the variable's declared type.

**Q4: What is an upper bounded wildcard?**
`List<? extends Number>` — accepts a List of Number or any subtype (Integer, Double, etc.). You can read from it as Number. You cannot add to it (would violate type safety). Used when the list is a producer (you read from it).

**Q5: What is a lower bounded wildcard?**
`List<? super Integer>` — accepts a List of Integer or any supertype (Number, Object). You can add Integer (and its subtypes) to it. Reading gives Object (only safe type). Used when the list is a consumer (you write to it).

### Intermediate

**Q6: Why is `List<Integer>` not a subtype of `List<Number>` even though Integer extends Number?**
Generics are INVARIANT (unlike arrays which are covariant). If `List<Integer>` were a `List<Number>`, you could add a `Double` to it (Double is a Number), violating type safety. Arrays are covariant and this IS a bug in Java — `Integer[]` IS an `Object[]`, and adding a String to `Object[]` that's actually `Integer[]` gives `ArrayStoreException` at runtime.

**Q7: What is PECS?**
Producer Extends, Consumer Super. When a generic collection produces elements for you to consume → `? extends T`. When a collection consumes elements you provide → `? super T`. See `Collections.copy(List<? super T> dest, List<? extends T> src)`.

**Q8: Can you create an instance of a type parameter?**
No — `new T()` is a compile error (type erasure, T unknown at runtime). Workarounds: (1) Pass a `Class<T>` argument: `Class<T> clazz; clazz.newInstance()`. (2) Pass a `Supplier<T>`: `Supplier<T> factory; factory.get()`. (3) Reflection.

**Q9: Can you overload methods that differ only by generic type?**
No. Due to type erasure, `void process(List<String>)` and `void process(List<Integer>)` both erase to `void process(List)` — same signature → compile error.

**Q10: What is heap pollution?**
When a variable of a parameterized type refers to an object that is not of that type. Caused by mixing raw types and generics, or unchecked casts. Can cause `ClassCastException` at a point in code that doesn't appear to do any cast.

### Advanced / Tricky

**Q11: What is `Class<T>` used for in generics?**
Passes a runtime type token to generic code. Since `T` is erased, code that needs to know T at runtime (e.g., JSON deserializer, reflection) needs `Class<T>` passed in: `ObjectMapper.readValue(json, MyClass.class)`. Also used with `clazz.cast(obj)` for safe casts.

**Q12: What is a reifiable type?**
A type whose information is fully available at runtime (not erased). `List<?>`, `int[]`, `String`, raw `List` are reifiable. `List<String>` is NOT reifiable (type parameter erased). Only reifiable types can be used in `instanceof` and array creation.

**Q13: What is the difference between `T extends Comparable<T>` and `T extends Comparable<? super T>`?**
`Comparable<T>`: T must compare to itself. `Comparable<? super T>`: T must compare to itself OR a supertype. The second is more flexible — e.g., if `Fruit implements Comparable<Fruit>`, then `Apple extends Fruit` and Apple doesn't implement Comparable directly, but `T extends Comparable<? super T>` allows it because Apple's supertype (Fruit) does.

**Q14: How does `Collections.sort()` use generics?**
Signature: `public static <T extends Comparable<? super T>> void sort(List<T> list)`. T must implement Comparable for itself or a supertype (PECS in action). This allows you to sort a `List<Apple>` if `Fruit implements Comparable<Fruit>`.

**Q15: Can a generic class extend a non-generic class?**
Yes. `class Box<T> extends AbstractBase { }` — the class is generic but extends a concrete (non-generic) class. Similarly, a generic class can implement non-generic interfaces. And a non-generic class can extend a generic class with fixed type: `class StringBox extends Box<String>`.

---

## Quick Reference

| Concept | Syntax | Meaning |
|---------|--------|---------|
| Generic class | `class Box<T>` | T is a type parameter |
| Generic method | `<T> T method()` | Method-level type param |
| Upper bound | `<T extends Number>` | T must be Number or subtype |
| Multiple bounds | `<T extends A & B & C>` | Class first, then interfaces |
| Upper wildcard | `List<? extends Number>` | Number or subtype (read-only) |
| Lower wildcard | `List<? super Integer>` | Integer or supertype (write-only) |
| Unbounded wildcard | `List<?>` | Any type (read as Object) |
| PECS | Producer Extends, Consumer Super | |
| Diamond | `new Box<>()` | Type inferred from declaration |
| Type erasure | `List<String>` → `List` | Compile-time only; no runtime info |
| No `new T()` | Type unknown at runtime | Pass Class<T> or Supplier<T> instead |
| No generic arrays | `new T[n]` is error | Use `(T[]) new Object[n]` |
