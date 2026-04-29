# Chapter 24 — Interview Q&A Master Sheet

> The ultimate quick-reference for Java technical interviews. Each answer is short enough to say aloud in < 60 seconds but comprehensive enough to show depth.

---

## Java Fundamentals

**Q: What is the difference between JDK, JRE, and JVM?**
> JVM executes bytecode. JRE = JVM + standard libraries. JDK = JRE + compiler and dev tools. Since Java 11, JRE is no longer separately distributed — the JDK includes everything.

**Q: Is Java pass-by-value or pass-by-reference?**
> Always pass-by-value. For primitives, the value itself is copied. For objects, the *reference* value is copied — so the callee can mutate the object's state but cannot make the caller's variable point to a different object.

**Q: What is autoboxing and when does it cause issues?**
> Autoboxing is automatic conversion between primitives and wrapper types (`int` ↔ `Integer`). Issues: unexpected NullPointerException when unboxing null; performance overhead in hot loops; `==` comparing Integer objects compares references (not values) outside the `-128` to `127` cache range.

**Q: What is the difference between `==` and `equals()`?**
> `==` compares memory addresses (reference equality). `equals()` compares logical content (unless not overridden, in which case it falls back to `==`). Always use `equals()` for object comparison; use `==` only for primitives and `null` checks.

**Q: What are the 8 primitive types?**
> `byte` (8b), `short` (16b), `int` (32b), `long` (64b), `float` (32b), `double` (64b), `char` (16b, Unicode), `boolean`.

**Q: What is the String pool?**
> An area in the heap where string literals are interned. `"hello" == "hello"` is true because both reference the same pool entry. `new String("hello")` creates a new heap object. Call `.intern()` to add to the pool explicitly.

---

## OOP

**Q: What are the four OOP pillars?**
> **Encapsulation** (bundling data + methods, restricting access via modifiers), **Inheritance** (subclass extends parent), **Polymorphism** (one interface, many implementations; method overriding and overloading), **Abstraction** (hiding implementation details via abstract classes and interfaces).

**Q: Abstract class vs Interface?**
> Abstract class can have state (fields), constructors, and method implementations. A class can extend only one abstract class. Interface is a pure contract (default/static methods allowed since Java 8). A class can implement multiple interfaces. Rule of thumb: use abstract class for IS-A with shared behavior; use interface for capability contracts.

**Q: What is method overloading vs overriding?**
> Overloading: same name, different parameter types — resolved at compile time (static dispatch). Overriding: subclass provides different implementation of a parent method — resolved at runtime (dynamic dispatch, polymorphism).

**Q: What is covariant return type?**
> Java allows an overriding method to return a more specific type than the parent method. E.g., parent returns `Animal`, child can return `Dog`. Useful for builder methods.

**Q: What is a marker interface?**
> An interface with no methods, used as a tag. E.g., `Serializable`, `Cloneable`, `RandomAccess`. Modern approach: use annotations for this purpose.

---

## Collections

**Q: ArrayList vs LinkedList?**
> ArrayList: backed by array — O(1) random access, O(n) insert/remove in middle. LinkedList: doubly-linked — O(1) add/remove at ends, O(n) random access. In practice ArrayList is almost always faster due to cache locality, even for inserts.

**Q: HashMap internal structure and complexity?**
> Hash table with array of buckets + linked list/red-black tree per bucket (tree threshold = 8, Java 8+). Average O(1) get/put. Worst case O(n) with all keys in one bucket (poor hash), or O(log n) with tree. Resizes (rehash) at 75% capacity by default.

**Q: HashMap vs LinkedHashMap vs TreeMap?**
> HashMap: unordered, O(1). LinkedHashMap: insertion-order (or access-order) iteration, slightly more overhead. TreeMap: sorted by key, O(log n) all operations, requires `Comparable` keys or a `Comparator`.

**Q: HashSet vs TreeSet vs LinkedHashSet?**
> Same as their Map counterparts (backed by maps internally). HashSet: unordered O(1). TreeSet: sorted O(log n). LinkedHashSet: insertion-ordered O(1).

**Q: What is the contract between `equals()` and `hashCode()`?**
> If `a.equals(b)` then `a.hashCode() == b.hashCode()`. The reverse is not required (hash collisions are OK). If you override one, always override both. Violating this breaks HashMap, HashSet, and all hash-based collections.

**Q: `Comparable` vs `Comparator`?**
> `Comparable.compareTo()` is natural ordering built into the class. `Comparator.compare()` is an external strategy — allows multiple orderings, doesn't require modifying the class. Use `Comparator` via lambda for ad-hoc sorting.

**Q: Fail-fast vs fail-safe iterators?**
> Fail-fast: throw `ConcurrentModificationException` on structural modification during iteration (`ArrayList`, `HashMap`). Fail-safe: iterate over a copy (`CopyOnWriteArrayList`, `ConcurrentHashMap`'s iterators) — no exception, may see stale data.

---

## Generics

**Q: What is type erasure?**
> Generic type parameters are removed at compile time — at runtime, `List<String>` and `List<Integer>` are both just `List`. This ensures backward compatibility but means you can't do `new T()` or `instanceof List<String>`.

**Q: What is the difference between `? extends T` and `? super T`?**
> Producer Extends, Consumer Super (PECS). `? extends T` (upper-bounded): read from it but can't add to it — producer. `? super T` (lower-bounded): add `T` or subtypes; reading returns `Object` — consumer. E.g., `copy(List<? extends T> src, List<? super T> dst)`.

---

## Functional & Streams

**Q: What is a functional interface?**
> An interface with exactly one abstract method. Examples: `Runnable`, `Callable`, `Comparator`, `Predicate<T>`, `Function<T,R>`, `Consumer<T>`, `Supplier<T>`. Can use lambdas or method references wherever one is expected.

**Q: What are method references?**
```
ClassName::staticMethod     Type::instanceMethod     instance::instanceMethod    ClassName::new
```
They are shorthand lambdas — `str -> str.toUpperCase()` becomes `String::toUpperCase`.

**Q: What is the difference between `map` and `flatMap`?**
> `map(f)` applies `f` to each element — 1:1 transformation. `flatMap(f)` expects `f` to return a stream, and flattens all those streams into one. Use when one element should produce multiple elements (e.g., split sentence into words).

**Q: `findFirst` vs `findAny`?**
> Both return an `Optional`. `findFirst` always returns the first element (stable). `findAny` may return any element — but in parallel streams avoids coordination overhead. Prefer `findAny` in parallel streams when order doesn't matter.

**Q: When does stream evaluation happen?**
> Streams are lazy. Intermediate operations (`map`, `filter`, `sorted`) build a pipeline but execute nothing. Terminal operations (`collect`, `count`, `forEach`) trigger the pipeline. A stream is single-use — reusing throws `IllegalStateException`.

---

## Concurrency

**Q: What is a race condition?**
> When the outcome depends on the order of thread scheduling. Typically a read-modify-write sequence on shared state without synchronization. Fix: `synchronized`, `AtomicInteger`, or immutable data.

**Q: `synchronized` vs `ReentrantLock`?**
> `synchronized` is simpler, automatically releases on exit/exception. `ReentrantLock` adds: `tryLock()` (avoid deadlock), `lockInterruptibly()`, fair ordering, `Condition` objects. Use `synchronized` by default; use `ReentrantLock` for advanced scenarios.

**Q: Deadlock, livelock, starvation?**
> **Deadlock**: threads permanently block each other (circular lock dependency). **Livelock**: threads keep responding to each other but make no progress. **Starvation**: a thread never gets CPU because others always take priority.

**Q: `volatile` vs `AtomicInteger`?**
> `volatile` ensures visibility (reads/writes from main memory) but not atomicity. `AtomicInteger.incrementAndGet()` is both visible AND atomic (uses CAS hardware instruction). Use `volatile` for a single flag; use `Atomic*` for counters.

**Q: What is `CompletableFuture`?**
> A composable async computation. Chain with `thenApply` (transform), `thenCompose` (flatMap), `thenCombine` (merge two futures). Handle errors with `exceptionally`. `allOf`/`anyOf` for multiple futures. Prefer over `Future` for non-blocking composition.

**Q: Platform threads vs Virtual threads?**
> Platform threads map 1:1 to OS threads (~1MB stack, expensive). Virtual threads (Java 21) are JVM-managed, multiplexed on carrier threads. Blocking a virtual thread doesn't block a carrier thread. Use `Executors.newVirtualThreadPerTaskExecutor()` for high-concurrency I/O workloads.

**Q: What is `ExecutorService.shutdown()` vs `shutdownNow()`?**
> `shutdown()` stops accepting new tasks, lets queued ones finish. `shutdownNow()` attempts to interrupt all running tasks and returns the unstarted ones.

---

## Exceptions

**Q: Checked vs unchecked exceptions?**
> Checked (extend `Exception` not `RuntimeException`): must be declared in `throws` or caught — e.g., `IOException`, `SQLException`. Unchecked (extend `RuntimeException`): programming errors, not required to declare — e.g., `NullPointerException`, `IllegalArgumentException`.

**Q: What is `try-with-resources`?**
> Automatically closes `AutoCloseable` resources at block exit (even if exception thrown). Multiple resources closed in reverse declaration order. Replaces verbose try-finally patterns.

**Q: Can finally block swallow exceptions?**
> Yes! If the `finally` block throws an exception (or returns), it *replaces* the original exception from `try` or `catch`. This is a subtle bug — be careful with `return` and throwing in `finally`.

---

## Java Memory & GC

**Q: What is the heap structure in Java?**
> Young Generation (Eden + Survivor S0/S1) + Old (Tenured) Generation. Objects start in Eden; surviving minor GCs move to Survivor; after N GCs they're promoted to Old. Metaspace holds class metadata (not on the heap proper).

**Q: What causes OutOfMemoryError?**
> `Java heap space`: heap full/leak. `GC overhead limit exceeded`: GC overwhelmed. `Metaspace`: class loader leak. `Direct buffer memory`: too many direct `ByteBuffer`s. `StackOverflow` is not OOM but indicates infinite recursion.

**Q: How do you find a memory leak?**
> 1. Monitor heap growth with JVisualVM/GCEasy. 2. Take heap dump (`-XX:+HeapDumpOnOutOfMemoryError`). 3. Analyze with Eclipse MAT — look for large retained heaps, unexpected object counts.

---

## Modern Java

**Q: What are records?**
> Immutable data carriers (Java 16). Auto-generate canonical constructor, accessors (`.field()`), `equals`, `hashCode`, `toString`. Can add custom methods. Cannot extend other classes. Perfect for DTOs and value types.

**Q: What are sealed classes?**
> Classes/interfaces that restrict which types can extend/implement them (`permits` clause). Enables exhaustive `switch` — compiler verifies all subtypes are handled, no `default` needed. Java 17+.

**Q: What are text blocks?**
> Multi-line string literals (Java 15). Delimited by `"""`. The compiler strips common leading whitespace. Use `\` at end of line to suppress newline. Great for SQL, JSON, HTML in code.

---

## Design & Architecture

**Q: What is dependency injection?**
> Instead of a class creating its own dependencies, they are passed in (via constructor or setter). Benefits: easier testing (inject mocks), looser coupling, single responsibility. Spring IoC container automates this.

**Q: What is SOLID?**
> **S**ingle Responsibility (one reason to change), **O**pen/Closed (open for extension, closed for modification), **L**iskov Substitution (subtypes substitutable for supertypes), **I**nterface Segregation (prefer many specific interfaces), **D**ependency Inversion (depend on abstractions, not concretions).

**Q: How does Spring Bean lifecycle work?**
> 1. Instantiate (via constructor reflection). 2. Inject dependencies. 3. `BeanNameAware.setBeanName()`. 4. `@PostConstruct` / `InitializingBean.afterPropertiesSet()`. 5. Bean ready for use. 6. `@PreDestroy` / `DisposableBean.destroy()` on shutdown.

---

## Quick Reference Table

| Topic | Key Classes | Key Concepts |
|-------|------------|-------------|
| Collections | ArrayList, HashMap, TreeMap, LinkedHashMap, ArrayDeque | equals/hashCode contract, fail-fast |
| Generics | `<T>`, `<? extends T>`, `<? super T>` | type erasure, PECS, bounded wildcards |
| Functional | `Function`, `Predicate`, `Consumer`, `Supplier` | method references, composition |
| Streams | `Stream`, `Collectors`, `Optional` | lazy eval, flatMap, reduce, groupingBy |
| Concurrency | `synchronized`, `volatile`, `ReentrantLock`, `AtomicInteger` | happens-before, race condition, deadlock |
| Executors | `ExecutorService`, `CompletableFuture`, `ForkJoinPool` | thread pools, async chaining |
| I/O | `BufferedReader`, `Files`, `Path`, `FileChannel` | try-with-resources, NIO, blocking |
| GC | Young/Old Gen, G1, ZGC | stop-the-world, minor/major GC, OOM |
| Modern | `record`, `sealed`, text block, virtual thread | Java 16-21 features |
| Patterns | Builder, Factory, Singleton, Observer, Strategy | GoF, SOLID |

---

## Common Interview Pitfalls

1. Modifying a list while iterating without using `Iterator.remove()` → `ConcurrentModificationException`
2. Using `==` to compare strings
3. Forgetting to call `thread.start()` instead of `thread.run()`
4. Not shutting down `ExecutorService` → JVM won't exit
5. Using `HashMap` where sorted order is needed (use `TreeMap`)
6. `Optional.get()` without `isPresent()` check
7. Ignoring `InterruptedException` without restoring the interrupt flag
8. `static synchronized` vs instance `synchronized` — different locks
9. `equals()` overridden without `hashCode()` → broken in collections
10. `double` comparison with `==` — use `Math.abs(a-b) < epsilon` or `BigDecimal`
11. Forgetting `break` in `switch` statements (pre-Java 14 `switch` expressions)
12. `ConcurrentHashMap` doesn't allow null keys/values; `HashMap` does
