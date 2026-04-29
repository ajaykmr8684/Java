# Chapter 01 — Java Fundamentals & the JVM

---

## ELI5 — Explain Like You're 10

Imagine you write a letter in English. Your friend in France and your friend in Japan both can't read it. You'd have to translate the letter for every country separately — exhausting!

Java solved this. Instead of translating your code for every computer type, Java translates your code into a **special "middle language" called bytecode** — like an international symbol language. Then every computer has a **special reader called the JVM** that understands those symbols and translates them into that computer's own language locally.

**Write once → translate to bytecode once → run everywhere that has a JVM.**

That's the entire magic of Java.

---

## Background & History

| Year | Version | Key Features |
|------|---------|-------------|
| 1991 | Project Green | James Gosling at Sun Microsystems — originally for embedded devices |
| 1995 | Java 1.0 | Public release; "Write Once, Run Anywhere" |
| 1997 | Java 1.1 | Inner classes, JDBC, RMI, reflection |
| 2004 | Java 5 | Generics, enums, autoboxing, varargs, enhanced for-loop |
| 2006 | Java 6 | Scripting API, performance improvements |
| 2011 | Java 7 | try-with-resources, diamond `<>`, NIO.2, switch on strings |
| 2014 | Java 8 | Lambdas, Streams, Optional, default methods — most impactful release |
| 2017 | Java 9 | Modules (Jigsaw), jshell REPL, private interface methods |
| 2018 | Java 10/11 | var, HttpClient, no standalone JRE anymore |
| 2021 | Java 17 (LTS) | Sealed classes, records, pattern matching instanceof |
| 2023 | Java 21 (LTS) | Virtual threads, record patterns, sequenced collections |
| 2025 | Java 25 (LTS) | Primitive patterns and more finalized features |

> **Interview tip:** "Which Java version introduced X?" is extremely common. Know the table.

---

## Core Concepts

### 1. JDK vs JRE vs JVM

```
JDK (Java Development Kit)
├── JRE (Java Runtime Environment)
│   ├── JVM (Java Virtual Machine)  ← executes bytecode
│   └── Standard Libraries (java.lang, java.util, java.io, ...)
├── javac    — compiler (.java to .class)
├── java     — JVM launcher
├── jar      — archive tool
├── javadoc  — documentation generator
├── jdb      — debugger
├── jmap     — heap dump tool
├── jstack   — thread dump tool
├── jstat    — GC statistics
├── jconsole — monitoring GUI
└── jshell   — REPL (Java 9+)
```

- **JVM** — abstract machine. Implementations: HotSpot (OpenJDK), GraalVM, IBM J9, Azul Zing, Android ART.
- **JRE** — JVM + standard libraries. Enough to *run* Java programs. (Standalone JRE dropped in Java 11.)
- **JDK** — everything needed to *develop* Java.

> **Tricky Q:** Can you run Java without installing JDK?
> **A:** Yes — you only need a JVM/JRE. JDK is for development, not execution.

---

### 2. The Compilation Pipeline

```
Source.java (human-readable)
     |
     v  javac (compiler — runs on your OS, NOT inside JVM)
Source.class (bytecode — platform-independent)
     |
     v  ClassLoader (finds and loads .class into JVM memory)
     |
     v  Bytecode Verifier (checks type safety, no illegal jumps)
     |
     v  Execution Engine
        |-- Interpreter (line-by-line — fast startup, slower throughput)
        +-- JIT Compiler (compiles hot methods to native — fast throughput)
     |
     v  Native machine code → CPU
```

```bash
javac Hello.java    # produces Hello.class
java Hello          # launches JVM, loads Hello.class, runs main()
java Hello.java     # Java 11+: single-file programs (compiles in-memory)
```

---

### 3. JIT Compilation — The Performance Secret

JVM interprets bytecode initially (slow). It monitors which methods run frequently ("hot spots") and compiles those to native code at runtime.

**HotSpot Tiered Compilation:**

| Tier | Description |
|------|-------------|
| 0 | Pure interpreter |
| 1 | C1 fast compile — no profiling |
| 2 | C1 + invocation/back-edge counters |
| 3 | C1 + full profiling counters |
| 4 | C2 — aggressive optimization, slow compile |

**JIT Optimizations:**
- **Method inlining** — replaces call site with callee body (biggest speedup). Threshold: ~35 bytecodes.
- **Escape analysis** — if object doesn't escape its creating method, allocate on stack (zero GC). `-XX:+DoEscapeAnalysis` (on by default).
- **Scalar replacement** — instead of stack-allocating an object, replace its fields with primitive locals.
- **Dead code elimination** — removes code that can never execute.
- **Constant folding** — evaluates constant expressions at compile time.
- **Devirtualization** — if a virtual call always goes to one type, replaces vtable lookup with direct/inlined call.
- **Lock elision** — removes synchronized on objects that can't be shared.
- **Loop unrolling** — copies loop body to reduce branch overhead.

> **Tricky Q:** Is Java interpreted or compiled?
> **A:** Both. javac does ahead-of-time compilation (source → bytecode). JVM interprets bytecode, then JIT compiles hot paths to native. Java is mixed-mode.

> **Tricky Q:** Why does a Java app sometimes get faster over time?
> **A:** JVM warm-up. JIT needs time to identify hot methods and compile them. After warm-up, they run as optimized native code. This is why pre-warming matters in production.

---

### 4. Java Memory Architecture

```
+----------------------------------------------------------+
|                        JVM Memory                        |
|                                                          |
|  Thread Stack (one per thread)                           |
|  - Stack frames (local vars, operand stack)              |
|  - Private to each thread — inherently thread-safe       |
|                                                          |
|  Heap (shared across threads)                            |
|  - Young Generation: Eden + Survivor0 + Survivor1        |
|  - Old Generation (Tenured): long-lived objects          |
|  - Managed by Garbage Collector                          |
|                                                          |
|  Metaspace (native memory, Java 8+)                      |
|  - Class metadata, bytecode, method data, annotations    |
|  - Dynamic size — replaced fixed PermGen                 |
|                                                          |
|  Code Cache                                              |
|  - JIT-compiled native code                              |
|                                                          |
|  PC Register (one per thread)                            |
|  - Tracks current bytecode instruction                   |
+----------------------------------------------------------+
```

> **Tricky Q:** Where are static variables stored?
> **A:** In Metaspace (as part of the class structure). Objects *referenced* by static fields live on the heap.

> **Tricky Q:** Where are local variables stored?
> **A:** On the thread's stack frame. Primitives by value; references by address (the object is on the heap).

> **Tricky Q:** Where are instance variables stored?
> **A:** On the heap, inside the object.

---

### 5. ClassLoader Subsystem — How Classes Are Found

**Parent-first delegation model:**

```
Bootstrap ClassLoader   <- Written in C/C++. Loads java.lang.*, core modules.
       ^ parent-first
Platform ClassLoader    <- Loads JDK extension modules (java.sql, java.xml, ...)
       ^ parent-first
Application ClassLoader <- Loads your app's classpath classes
       ^ parent-first
Custom ClassLoader      <- Frameworks (Spring, Tomcat) load plugins dynamically
```

**Before loading, always ask parent first.** This ensures:
1. Core Java classes always come from Bootstrap (you can't spoof java.lang.String).
2. No duplicate loading.

**Class Lifecycle:**
1. Loading — read .class bytes
2. Verification — type safety, no illegal bytecode
3. Preparation — allocate statics, assign JVM defaults (0, null, false)
4. Resolution — resolve symbolic references to direct references
5. Initialization — run static blocks + static field assignments

> **Tricky Q:** Can the same class be loaded twice?
> **A:** Yes — by two different ClassLoaders. JVM identifies by (ClassLoader + package + name). This causes ClassCastException even for the same class name. Common in app servers.

> **Tricky Q:** What triggers class initialization (not just loading)?
> **A:** First active use: (1) new MyClass(), (2) MyClass.staticMethod(), (3) MyClass.STATIC_FIELD (non-compile-time-constant), (4) Class.forName("MyClass"), (5) initializing a subclass. Reading compile-time constants (static final primitives) does NOT trigger initialization.

---

### 6. Initialization Order — Exact Sequence

```java
class Parent {
    static int x = 10;                         // (1) parent static fields
    static { System.out.println("P static"); } // (2) parent static blocks

    int y = 20;                                // (3) parent instance fields (per object)
    { System.out.println("P instance"); }      // (4) parent instance blocks

    Parent() { System.out.println("P()"); }    // (5) parent constructor
}

class Child extends Parent {
    static { System.out.println("C static"); } // (2b) child static blocks
    { System.out.println("C instance"); }      // (5b) child instance blocks
    Child() { System.out.println("C()"); }     // (6) child constructor
}

// new Child() outputs:
// P static   <- parent static fields + blocks first
// C static   <- then child static fields + blocks
// P instance <- then parent instance fields + blocks (per object)
// P()        <- then parent constructor
// C instance <- then child instance fields + blocks
// C()        <- then child constructor
```

**Rule:** Static initialization (once, on class load) before instance initialization (every object). Parent before child. Fields and blocks in textual order.

> **Tricky Q:** What if a static initializer throws an exception?
> **A:** JVM wraps it in ExceptionInInitializerError. Class is permanently failed. Every subsequent use throws NoClassDefFoundError. Cannot recover without JVM restart.

---

### 7. The `main` Method — Every Detail

```java
public static void main(String[] args) { }
```

| Part | Why Required |
|------|-------------|
| `public` | JVM (external caller) must access it |
| `static` | Called before any object exists; no instance to call on |
| `void` | JVM doesn't use return value; use System.exit(code) to return OS exit code |
| `String[] args` | Command-line arguments (also valid as `String... args`) |

**Valid variants:**
```java
public static void main(String... args) { }      // varargs - valid
static public void main(String[] args) { }      // modifier order irrelevant
public static final void main(String[] args) { } // final - valid but pointless
```

**Invalid (JVM won't find them):**
```java
public void main(String[] args) { }             // missing static
public static int main(String[] args) { }      // wrong return type
public static void main() { }                  // wrong params
private static void main(String[] args) { }    // not public
```

---

## Common Pitfalls

| Pitfall | Detail |
|---------|--------|
| `NoClassDefFoundError` | Class compiled OK, missing from classpath at runtime |
| `ClassNotFoundException` | Class.forName("X") — X not on classpath |
| JVM warm-up misread as bug | Slow first requests are normal — JIT hasn't compiled yet |
| `OutOfMemoryError: Metaspace` | Too many classes loaded (hot-deploy, class generation) |
| Two ClassLoaders same class | ClassCastException despite same class name |
| Static initializer exception | ExceptionInInitializerError — class permanently broken |
| Code Cache full | JIT stops compiling; logs "CodeCache is full" |
| `-Xmx` too small | `OutOfMemoryError: Java heap space` |

---

## Interview Questions

### Basic

**Q1: What is the difference between JDK, JRE, and JVM?**
JVM executes bytecode (platform-specific). JRE = JVM + standard libraries (enough to run). JDK = JRE + compiler + dev tools (needed to develop). Since Java 11, no standalone JRE.

**Q2: What does "Write Once, Run Anywhere" mean?**
Java source compiles to platform-neutral bytecode (.class). Any OS with a JVM runs it without recompilation. JVM is platform-specific; bytecode isn't.

**Q3: What is bytecode?**
Compact, platform-neutral instruction set — halfway between Java source and native code. Stored in .class files. The JVM translates it to native via interpreter or JIT.

**Q4: Why is `main` declared `static`?**
JVM calls it before any object exists. Without static, JVM would need to instantiate the class first — impossible since it needs main() to start.

**Q5: What happens when you run `java Hello`?**
(1) JVM starts. (2) Bootstrap CL loads core Java classes. (3) App CL loads Hello.class. (4) Bytecode verifier validates it. (5) Static initializers run. (6) main(String[]) executes.

### Intermediate

**Q6: What is JIT compilation and why does it help?**
JIT identifies frequently run ("hot") methods, compiles them to native machine code at runtime. Compiled code runs without per-instruction interpretation overhead. JIT can also apply profile-guided optimizations unavailable to AOT compilers.

**Q7: What is Metaspace vs PermGen?**
Metaspace (Java 8+) stores class metadata in native memory. PermGen was a fixed-size heap region prone to OutOfMemoryError: PermGen space. Metaspace grows dynamically — only OOMs if native memory exhausts.

**Q8: Explain Parent Delegation Model.**
Each ClassLoader asks its parent before loading. Ensures core classes always from Bootstrap (can't spoof java.lang.String). Prevents duplicate loading.

**Q9: What is escape analysis?**
JIT determines if an object "escapes" its creating method (returned, stored in field, passed to another thread). If it doesn't escape, JVM stack-allocates or scalar-replaces it — zero heap/GC pressure.

**Q10: Difference between class loading and initialization?**
Loading reads .class bytes into memory. Initialization runs static blocks/fields. A class can be loaded without being initialized. Initialization only on first active use.

### Advanced / Tricky

**Q11: Can two classes with the same name exist in one JVM?**
Yes — if loaded by different ClassLoaders. JVM identifies by (ClassLoader, package, name). Assigning across ClassLoaders causes ClassCastException. Used in app servers for webapp isolation.

**Q12: Is Java 100% object-oriented?**
No. Primitives (int, boolean, etc.) are not objects. Static members belong to classes, not objects. Operators aren't methods. Smalltalk/Ruby are more purely OO.

**Q13: What happens if a static initializer throws?**
ExceptionInInitializerError is thrown. Class is permanently failed. Every subsequent use throws NoClassDefFoundError. Cannot recover without JVM restart.

**Q14: What is scalar replacement?**
When escape analysis confirms an object doesn't escape, JIT replaces the object's fields with individual primitive local variables — even cheaper than stack allocation because no object header is needed.

**Q15: What is `-XX:+PrintCompilation`?**
Shows which methods JIT compiles and at which tier. Format: timestamp compile-id flags tier class::method bytecodes. Essential for understanding JVM warm-up.

**Q16: What triggers class initialization vs just loading?**
Loading: accessing MyClass.class, creating arrays new MyClass[5].
Initialization (active use): new MyClass(), MyClass.staticMethod(), MyClass.field (non-constant), Class.forName().
Reading compile-time constants (static final primitive) does NOT trigger initialization.

**Q17: Difference between `System.exit(0)` and returning from `main`?**
Both terminate the program normally. System.exit(code) runs shutdown hooks then halts immediately. Returning from main also runs shutdown hooks (JVM shuts down when all non-daemon threads finish). System.exit sets the OS exit code.

**Q18: What is GraalVM Native Image?**
AOT compiles Java to a standalone native executable — no JVM at runtime. Benefits: fast startup (milliseconds), low memory, small footprint. Tradeoffs: longer build time, limited dynamic reflection, no JIT optimization at runtime. Good for: CLI tools, serverless functions, microservices.

**Q19: What does the bytecode verifier check?**
Type safety, no stack overflow/underflow, locals initialized before use, no illegal jumps, correct access modifiers. Prevents malicious bytecode from exploiting the JVM.

**Q20: What is a daemon thread?**
A background thread (e.g., GC, Finalizer). JVM shuts down when all non-daemon (user) threads finish — it doesn't wait for daemon threads. Set with thread.setDaemon(true) before start(). Main thread is non-daemon.

**Q21: What is the Code Cache?**
Stores JIT-compiled native code. Default ~240MB. When full, JIT stops compiling new methods, perf degrades. Logs "CodeCache is full. Compiler has been disabled." Fix: -XX:ReservedCodeCacheSize=512m.

**Q22: What is `-XX:+HeapDumpOnOutOfMemoryError`?**
Automatically captures heap dump (.hprof) when OutOfMemoryError occurs. Essential for production memory leak debugging. Analyze with Eclipse MAT or VisualVM.

**Q23: Difference between `javac Hello.java` and running `java Hello.java` (Java 11+)?**
javac explicitly produces Hello.class. java Hello.java compiles in-memory (no .class file produced) then runs immediately. Useful for single-file programs and scripts.

**Q24: What are shutdown hooks?**
Threads registered with Runtime.getRuntime().addShutdownHook(thread). They run when JVM shuts down normally (main exits, System.exit called, SIGTERM). NOT run on SIGKILL (-9). Used for cleanup (closing connections, flushing logs).

---

## Quick Reference Card

| Topic | Key Fact |
|-------|----------|
| JDK > JRE > JVM | JVM executes, JRE runs, JDK develops |
| Bytecode | .class, platform-neutral |
| JIT tiers | 0=Interpreter, 1-3=C1, 4=C2 |
| Metaspace | Native memory, dynamic, replaced PermGen (Java 8) |
| ClassLoader delegation | Bootstrap <- Platform <- Application (parent-first) |
| Active use triggers init | new, static method/field, Class.forName(), subclass init |
| main signature | public static void main(String[] args) |
| Stack | Per-thread; frames with local vars; thread-safe |
| Heap | Shared across threads; GC-managed |
| Escape analysis | Stack/scalar allocates non-escaping objects |
| ClassNotFoundException | Dynamic load failure (checked) |
| NoClassDefFoundError | Compiled fine, missing at runtime |
| Daemon thread | JVM exits when all non-daemon threads finish |
| -Xms/-Xmx | Initial/max heap size |
| String pool | On heap (Java 7+), was PermGen |
| GraalVM native | AOT compilation, no JVM at runtime |
