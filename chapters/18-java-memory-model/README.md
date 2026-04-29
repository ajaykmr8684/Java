# Chapter 18 — Java Memory Model & JVM Internals

---

## ELI5 — Explain Like You're 10

The JVM is like a company. It has:
- **Stack** — each employee's (thread's) personal desk. Only they use it.
- **Heap** — the shared office storage room. Everyone can put boxes (objects) there.
- **Metaspace** — the filing cabinet with company rulebooks (class definitions).
- **GC** — the janitor who cleans up boxes nobody is using anymore.
- **JIT Compiler** — an efficiency expert who learns which tasks you do most and automates them.

---

## JVM Architecture

```
┌─────────────────────────────────────────────────────────┐
│                     JVM ARCHITECTURE                     │
│                                                          │
│  ┌─────────┐  ┌─────────┐  ┌─────────┐                 │
│  │ Thread 1│  │ Thread 2│  │ Thread 3│                 │
│  │  Stack  │  │  Stack  │  │  Stack  │                 │
│  │  PC Reg │  │  PC Reg │  │  PC Reg │                 │
│  └────┬────┘  └────┬────┘  └────┬────┘                 │
│       │             │             │                       │
│  ┌────┴─────────────┴─────────────┴────────────────┐    │
│  │                    HEAP                          │    │
│  │  ┌─────────────────────────────┐                │    │
│  │  │    Young Generation         │                │    │
│  │  │  ┌─────────┐  ┌──────────┐ │                │    │
│  │  │  │  Eden   │  │Survivor  │ │                │    │
│  │  │  │  Space  │  │S0 and S1 │ │                │    │
│  │  │  └─────────┘  └──────────┘ │                │    │
│  │  └─────────────────────────────┘                │    │
│  │  ┌─────────────────────────────┐                │    │
│  │  │    Old Generation           │                │    │
│  │  │    (Tenured Space)          │                │    │
│  │  └─────────────────────────────┘                │    │
│  └──────────────────────────────────────────────────┘    │
│                                                          │
│  ┌────────────────────────┐  ┌────────────────────┐     │
│  │    Metaspace           │  │   Code Cache       │     │
│  │   (class metadata)     │  │  (JIT compiled)    │     │
│  └────────────────────────┘  └────────────────────┘     │
└─────────────────────────────────────────────────────────┘
```

---

## Memory Areas

### Stack (per thread)
- Stores: stack frames (local variables, operand stack, method reference)
- Each method call creates a new frame; return removes it
- Thread-private: no sharing, no synchronization needed
- Fast allocation/deallocation (pointer increment/decrement)
- Stack overflow → StackOverflowError (infinite/deep recursion)

```java
void method() {
    int x = 5;        // x on stack
    String s = "hi";  // s (reference) on stack; "hi" object in heap (String Pool)
    Object obj = new Object();  // obj reference on stack; object on heap
}
// When method returns, frame is popped — x, s, obj references gone
// But the Object on heap remains until GC if no other references
```

### Heap (shared)
- Stores: all object instances and arrays
- All threads share; requires GC and synchronization
- Divided into generations for GC efficiency

### Metaspace (Java 8+; was PermGen)
- Stores: class metadata (method bytecode, field names, constant pool, etc.)
- NOT in the Java heap — uses native memory
- Grows dynamically (no fixed size limit by default — can grow until system memory exhausted)
- Set with: `-XX:MaxMetaspaceSize=256m`

### PC Register and Native Method Stack
- PC (Program Counter): address of current bytecode instruction being executed
- Native Method Stack: for native (C/C++) method calls via JNI

---

## Garbage Collection

### Generational Hypothesis
Most objects die young (short-lived temporaries). Young objects are collected frequently and cheaply; old objects are collected rarely.

### Heap Generations

**Young Generation:**
- Eden space: all new objects allocated here
- Survivor 0 (S0) and Survivor 1 (S1): objects that survived at least one GC

**Minor GC (Young Generation GC):**
1. Live objects in Eden → copied to S0 (or S1)
2. Live objects in filled survivor → copied to other survivor (S0↔S1 swap)
3. Objects that have survived N times (tenuring threshold, default 15) → promoted to Old Gen
4. Eden + used survivor cleared → fast!
5. Minor GC is a "stop-the-world" pause (very short)

**Old Generation (Tenured):**
- Long-lived objects that survived multiple minor GCs
- Major GC / Full GC: collect Old Gen — slower, larger pause

**Full GC:** Young + Old Gen + Metaspace — longest pause; triggered by: old gen full, explicit `System.gc()`, etc.

---

## GC Algorithms

```java
// Common GC collectors (use JVM flags to select):

// Serial GC (-XX:+UseSerialGC):
// Single thread for GC. Simple. For single-CPU or small heaps. Not for servers.

// Parallel GC (-XX:+UseParallelGC) — Java 8 default for server:
// Multiple threads for GC. Good throughput. Longer pauses.

// G1GC (-XX:+UseG1GC) — Java 9+ default:
// Region-based heap. Targets predictable pause times.
// -XX:MaxGCPauseMillis=200  — target max pause
// Balances throughput and latency.

// ZGC (-XX:+UseZGC) — Java 15+ production:
// Sub-millisecond pauses regardless of heap size.
// Mostly concurrent — GC work done without stopping application.
// Good for: latency-sensitive applications with large heaps.

// Shenandoah GC (-XX:+UseShenandoahGC):
// Similar to ZGC; concurrent, very low pause times.
```

---

## Object Lifecycle and References

```java
// Strong reference — default; object kept alive:
Object obj = new Object();  // strong reference

// Soft reference — collected only when JVM needs memory:
SoftReference<byte[]> softRef = new SoftReference<>(new byte[1024]);
byte[] data = softRef.get();  // null if collected
// Use for: caches

// Weak reference — collected at next GC:
WeakReference<Object> weakRef = new WeakReference<>(new Object());
Object o = weakRef.get();  // null if collected
// Use for: WeakHashMap, avoiding memory leaks with listeners

// Phantom reference — notified after finalization:
PhantomReference<Object> phantom = new PhantomReference<>(new Object(), referenceQueue);
// get() always returns null; used for cleanup post-GC notification

// WeakHashMap — keys are weakly referenced; entries removed when key collected:
WeakHashMap<SomeKey, String> cache = new WeakHashMap<>();
// When a key object has no other references, its entry is automatically removed
```

---

## JIT Compilation

Java is interpreted (bytecode → interpreter) until the JIT kicks in.

```
Bytecode → Interpreter (slow) → JIT (optimized native code) → Run fast!
```

### JIT Tiers (HotSpot JVM):
- **Tier 0**: Interpreter — runs bytecode directly
- **Tier 1-2**: C1 compiler (client) — quick compile, basic optimization
- **Tier 3**: C1 with profiling — gather data for C2
- **Tier 4**: C2 compiler (server) — aggressive optimizations using profiling data

**C2 Optimizations:**
- **Method inlining**: small/hot methods are inlined at call site (eliminates call overhead)
- **Dead code elimination**: unreachable code removed
- **Loop unrolling**: expand loops to reduce iteration overhead
- **Escape analysis**: if object doesn't "escape" method, allocate on stack (no GC!) or eliminate entirely
- **Devirtualization**: when virtual call has only one possible target, convert to direct call
- **Branch prediction optimization**: reorder code for predicted path

```java
// Example — JIT inlines this automatically:
int sum = 0;
for (int i = 0; i < 1000; i++) {
    sum += getValue(i);  // JIT inlines getValue() here
}
// After inlining, JIT can further optimize the loop body
```

---

## ClassLoader Architecture

```
Bootstrap ClassLoader (C code, loads java.lang.*, etc.)
└── Extension/Platform ClassLoader (loads ext/*.jar, java.*)
    └── Application ClassLoader (loads your app's classpath)
        └── Custom ClassLoaders (web frameworks, OSGi, etc.)
```

**Parent delegation model:**
1. Ask parent to load class first
2. Only if parent can't, load yourself
3. Prevents: loading different versions of java.lang.String, security issues

```java
// Get class loader:
ClassLoader cl = MyClass.class.getClassLoader();
cl.getParent();  // application → extension → bootstrap (null)

// Load a class:
Class<?> clazz = Class.forName("com.example.MyClass");  // uses calling class's CL

// Custom ClassLoader (for hot reload, sandboxing):
class MyClassLoader extends ClassLoader {
    @Override
    protected Class<?> findClass(String name) throws ClassNotFoundException {
        byte[] bytes = loadClassData(name);
        return defineClass(name, bytes, 0, bytes.length);
    }
}
```

---

## Java Memory Model (JMM) — Key Rules

The JMM defines what values a thread can see when reading a shared variable.

### Happens-Before Rules
1. Program order: each action in a thread happens-before subsequent actions in same thread
2. Monitor lock: unlock happens-before any subsequent lock of same monitor
3. Volatile write: volatile write happens-before any subsequent volatile read of same variable
4. Thread start: `thread.start()` happens-before any action in the started thread
5. Thread termination: any action in thread happens-before `thread.join()` returns in another thread
6. Transitivity: if A hb B and B hb C, then A hb C

```java
// Without synchronization — data race:
int x = 0;  // shared
// Thread 1:
x = 42;
// Thread 2:
System.out.println(x);  // might see 0 or 42 — no happens-before!

// With volatile — guaranteed:
volatile int x = 0;
// Thread 1:
x = 42;    // volatile write
// Thread 2:
System.out.println(x);  // sees 42 — volatile write hb volatile read
```

---

## Common JVM Flags

```
Heap:
-Xmx4g              Set max heap to 4 GB
-Xms1g              Set initial heap to 1 GB
-XX:NewRatio=3      Old:Young ratio = 3:1
-XX:SurvivorRatio=8 Eden:Survivor ratio = 8:1:1

GC:
-XX:+UseG1GC        Use G1 garbage collector
-XX:MaxGCPauseMillis=200  Target max GC pause
-XX:+PrintGCDetails Print GC details
-Xlog:gc*           Log GC events (Java 9+)

JIT:
-XX:+PrintCompilation  Print JIT compilations
-XX:+PrintInlining     Print inlining decisions
-XX:CompileThreshold=1000  Calls before JIT (default 10000)

Metaspace:
-XX:MaxMetaspaceSize=256m  Limit Metaspace

Diagnostics:
-XX:+HeapDumpOnOutOfMemoryError  Dump heap on OOM
-XX:HeapDumpPath=/tmp/heap.hprof Dump path
-Xss512k            Stack size per thread (default 512k-1M)
```

---

## Interview Questions

### Basic

**Q1: What are the main memory areas of the JVM?**
Heap (shared, objects), Stack (per-thread, local variables + frames), Metaspace (class metadata), PC Register (per-thread, current instruction address), Code Cache (JIT compiled code), Native Method Stack (JNI).

**Q2: What is the difference between Stack and Heap?**
Stack: per-thread, stores local variables and method call frames, automatic cleanup when method returns, fast, fixed size (StackOverflowError if exceeded). Heap: shared, stores objects/arrays, managed by GC, dynamic size.

**Q3: What is Metaspace? How is it different from PermGen?**
Both store class metadata. PermGen (pre-Java 8): fixed size in Java heap, could cause OOM. Metaspace (Java 8+): native memory (outside Java heap), dynamically sized, only hits system memory limit. `-XX:MaxMetaspaceSize` sets a cap.

**Q4: What is garbage collection?**
Automatic memory management — the JVM identifies unreachable objects (no live references) and reclaims their memory. Eliminates manual malloc/free and most memory leaks. Different GC algorithms trade off throughput vs pause time.

**Q5: What is a Minor GC vs Full GC?**
Minor GC: collects Young Generation only — fast (milliseconds). Triggered when Eden is full. Full GC: collects entire heap (Young + Old + Metaspace) — slow (seconds). Triggered when Old Generation is full or explicitly with `System.gc()`.

### Intermediate

**Q6: What is the generational hypothesis?**
The observation that most objects die young (are short-lived). JVMs exploit this by dividing the heap into generations: Young (collected frequently, cheaply) and Old (collected rarely). New objects go to Eden; survivors are promoted to Old after N GC cycles.

**Q7: What is escape analysis?**
JIT optimization where the compiler determines if an object "escapes" the creating method — if it's returned, stored in a field, or passed to another thread. If it doesn't escape: the object can be stack-allocated (no GC) or even eliminated (scalar replacement). Reduces GC pressure.

**Q8: What is JIT compilation?**
Just-In-Time: HotSpot JVM interprets bytecode initially, then compiles "hot" methods (frequently called) to native machine code. C1 compiler for quick compilation; C2 for aggressive optimizations. Net result: Java approaching C-level performance for hot code paths.

**Q9: What is the parent delegation model for class loading?**
Class loading request goes up the chain (App → Extension → Bootstrap). Parent tries to load first. If parent can't, child loads. This prevents loading rogue replacements for java.lang.* classes (Bootstrap always loads those). Enables isolated class spaces (e.g., different web apps in same servlet container).

**Q10: How does G1GC work?**
G1 (Garbage First) divides the heap into equal-sized regions, each can be Eden, Survivor, or Old. Collection targets regions with most garbage first (hence "Garbage First"). Aims for predictable pause times (`-XX:MaxGCPauseMillis`). Better than parallel GC for large heaps and latency-sensitive apps.

### Advanced / Tricky

**Q11: What is a memory leak in Java if GC manages memory?**
Objects that are no longer needed logically, but still have live references — GC can't collect them. Examples: static collections holding event listeners; thread-local variables not removed; unclosed resources in long-lived objects. Tools: heap dump + analysis (VisualVM, Eclipse Memory Analyzer).

**Q12: What is a phantom reference? What is it used for?**
`PhantomReference.get()` always returns null — you can't access the object. Used to track when an object has been finalized and is about to be GC'd. The `ReferenceQueue` gets notified post-finalization. Used for off-heap resource cleanup (e.g., DirectByteBuffer) without using `finalize()`.

**Q13: What is a safepoint in JVM?**
A point in execution where the JVM can pause threads for GC or other operations. Threads must reach a safepoint before a stop-the-world pause begins. All threads stop simultaneously at safepoints. If a thread is running tight native code, safepoint check may be delayed (safepoint bias).

**Q14: Why does Java have both `finalize()` and `Cleaner`?**
`finalize()` is deprecated (Java 9+) — it's called by GC (unpredictable timing), can cause resurrection, and can cause GC issues. `java.lang.ref.Cleaner` (Java 9+) uses phantom references for deterministic cleanup after GC without finalization issues. Try-with-resources is always preferred for deterministic resource cleanup.

**Q15: What is the Code Cache? What happens if it's full?**
Code Cache stores JIT-compiled native code. Default size: 240-512 MB. If full: JVM falls back to interpreted mode (performance cliff). Monitor with `-XX:+PrintCodeCache`. Increase with `-XX:ReservedCodeCacheSize=512m`.

---

## Quick Reference

| Area | Stored | Scope |
|------|--------|-------|
| Heap | Objects, arrays | Shared |
| Stack | Local vars, frames | Per-thread |
| Metaspace | Class metadata | Shared |
| Code Cache | JIT native code | Shared |
| PC Register | Current instruction | Per-thread |

| GC | Pause | Throughput | Use Case |
|----|-------|------------|---------|
| Serial | Long | Good | Single-CPU, small heap |
| Parallel | Long | Best | Batch, throughput focus |
| G1 | Predictable | Good | Server, large heap |
| ZGC | Sub-ms | Good | Low-latency, huge heap |

| Reference Type | Collected When | Use For |
|---------------|----------------|---------|
| Strong | Never (while reachable) | Default |
| Soft | When memory needed | Caches |
| Weak | Next GC | WeakHashMap, listeners |
| Phantom | After finalization | Cleanup hooks |
