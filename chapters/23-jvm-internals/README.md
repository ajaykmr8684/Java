# Chapter 23 — JVM Internals

## Background & Why

Understanding the JVM gives you the ability to:
- Diagnose performance problems others can't
- Explain *why* Java behaves as it does
- Tune production systems
- Answer senior-level interview questions with authority

The Java Virtual Machine is the runtime environment that executes Java bytecode. Java's "Write Once Run Anywhere" promise is possible because source code compiles to platform-neutral `.class` files (bytecode) that any JVM can execute.

---

## JVM Architecture

```
┌──────────────────────────────────────────────────────────────┐
│                      JVM Process                              │
│                                                               │
│  ┌─────────────┐   ┌────────────────────────────────────┐   │
│  │  ClassLoader │   │         Runtime Data Areas         │   │
│  │  Subsystem   │   │  ┌──────────────────────────────┐  │   │
│  │              │   │  │ Method Area (Metaspace)       │  │   │
│  │  Bootstrap   │   │  │ - class metadata, static vars │  │   │
│  │  Extension   │   │  └──────────────────────────────┘  │   │
│  │  Application │   │  ┌──────────────────────────────┐  │   │
│  └─────────────┘   │  │        Heap                   │  │   │
│                     │  │  Young: Eden, S0, S1          │  │   │
│  ┌─────────────┐   │  │  Old (Tenured)                │  │   │
│  │  Execution   │   │  └──────────────────────────────┘  │   │
│  │  Engine      │   │  ┌──┐ ┌──────┐ ┌──────────────┐   │   │
│  │              │   │  │PC│ │Stack │ │Native Stack   │   │   │
│  │  Interpreter │   │  └──┘ └──────┘ └──────────────┘   │   │
│  │  JIT Compiler│   └────────────────────────────────────┘   │
│  │  GC          │                                             │
│  └─────────────┘                                             │
└──────────────────────────────────────────────────────────────┘
```

---

## ClassLoading

### Three-Phase Process
1. **Loading**: Find `.class` file, read binary data, create `Class` object
2. **Linking**:
   - *Verification*: Bytecode is valid and safe
   - *Preparation*: Static fields allocated with default values
   - *Resolution*: Symbolic references resolved to concrete references
3. **Initialization**: Static initializers run; static fields set to explicit values

### ClassLoader Hierarchy (Parent Delegation)
```
Bootstrap ClassLoader (JVM built-in, loads java.lang.*)
    ↑ parent
Platform ClassLoader (Java 9+, formerly Extension)
    ↑ parent
Application ClassLoader (your app's classpath)
    ↑ parent
Custom ClassLoaders (e.g., web containers, plugins)
```
**Parent delegation rule**: A ClassLoader delegates to its parent before trying itself. This prevents untrusted code from replacing `java.lang.String`.

---

## Runtime Data Areas

| Area | Per Thread? | Content |
|------|------------|---------|
| Method Area (Metaspace) | No (shared) | Class structures, constant pool, static variables, method bytecodes |
| Heap | No (shared) | All object instances, arrays |
| JVM Stack | Yes | Stack frames — local variables, operand stack, return address |
| PC Register | Yes | Address of current instruction |
| Native Method Stack | Yes | Native (C/C++) method calls |

### Stack Frame
Each method call creates a **stack frame**:
- Local variable array (includes `this` for instance methods)
- Operand stack (for intermediate computations)
- Reference to constant pool (method's class)

---

## Bytecode

Java source → `javac` → `.class` (bytecode) → JVM interprets/compiles

```bash
javac Hello.java
javap -c Hello.class   # disassemble bytecode
```

Sample bytecode for `int add(int a, int b) { return a + b; }`:
```
0: iload_1    // push a
1: iload_2    // push b
2: iadd       // pop both, push sum
3: ireturn    // return top of stack
```

---

## JIT Compilation

The JVM uses a tiered approach:
1. **Interpretation**: Fast startup, no compilation overhead
2. **C1 (Client) compiler**: Quick compilation, basic optimizations — runs after ~1500 invocations
3. **C2 (Server) compiler**: Aggressive optimization — runs after ~10000 invocations (hot methods)

### Key JIT Optimizations
- **Inlining**: Replace method call with method body (removes call overhead)
- **Escape analysis**: If object doesn't escape the method, allocate on stack instead of heap
- **Dead code elimination**: Remove unreachable code
- **Loop unrolling**: Expand loops to reduce iteration overhead
- **Intrinsics**: Replace certain methods with hand-optimized native code (`String.equals`, `Math.*`)

### JVM Flags for JIT
```bash
-XX:+PrintCompilation     # log compiled methods
-XX:+UnlockDiagnosticVMOptions -XX:+PrintInlining
-XX:CompileThreshold=1000 # invocations before C1
```

---

## Object Layout

Every Java object has a **header** (16 bytes on 64-bit JVMs):
- **Mark word** (8 bytes): hash code, lock state, GC age
- **Klass pointer** (8 bytes, 4 with compressed oops): pointer to class metadata

```
Object overhead = 16 bytes (header) + fields
new Object():     16 bytes
new int[]{1}:     16 + 4 (length) + 4 (element) = 24 bytes (aligned to 8)
```

Use `-XX:+UseCompressedOops` (default when heap < 32GB) to store object references as 4-byte values instead of 8, saving ~30% heap.

---

## GC Algorithms Deep Dive

### Mark-Compact vs Mark-Copy vs Mark-Sweep
| Algorithm | Fragmentation | Speed | Use |
|-----------|--------------|-------|-----|
| Mark-Sweep | Yes | Medium | Old Gen (Serial/Parallel) |
| Mark-Compact | No | Slower | Old Gen (G1 mixed) |
| Mark-Copy | No | Fastest | Young Gen (Eden→Survivor) |

### G1 GC (Default since Java 9)
- Divides heap into equal **regions** (~1-32MB each)
- Regions dynamically labeled Young/Old/Humongous
- Builds a "remembered set" (RSet) for cross-region references
- Concurrent Marking phase: finds live objects while app runs
- Evacuation: copies live objects to new regions (compacts)
- Target pause: `-XX:MaxGCPauseMillis=200`

### ZGC (Java 15+ for production)
- Concurrent — almost everything happens while app runs
- Uses **load barriers** (color pointers) instead of stop-the-world
- < 1ms pause times at any heap size
- Enable: `-XX:+UseZGC`

---

## JVM Diagnostic Tools

| Tool | Purpose |
|------|---------|
| `jps` | List JVM processes |
| `jstack <pid>` | Thread dump — detect deadlocks, stuck threads |
| `jmap -heap <pid>` | Heap summary |
| `jmap -dump:format=b,file=heap.hprof <pid>` | Heap dump |
| `jstat -gc <pid> 1000` | GC statistics every 1s |
| `jcmd <pid> VM.flags` | JVM flags in use |
| `jinfo <pid>` | System properties, flags |
| JVisualVM / JFR | GUI profiling, flight recorder |

---

## Interview Q&A

**Q1: What is the difference between JDK, JRE, and JVM?**
> JVM executes bytecode. JRE = JVM + standard libraries (Java runtime). JDK = JRE + compiler (`javac`), debugger (`jdb`), and tools. Since Java 11, the JDK bundles everything; the separate JRE is no longer distributed.

**Q2: What is the parent delegation model in classloading?**
> When a ClassLoader is asked to load a class, it first delegates to its parent. Only if the parent can't find it does the child try. Bootstrap → Platform → Application. Prevents malicious code from replacing JDK classes.

**Q3: What happens when you call `new Object()`?**
> 1. ClassLoader verifies `Object` is loaded. 2. JVM allocates memory on the heap (fastest: thread-local allocation buffer / TLAB). 3. Object header is initialized (mark word, klass pointer). 4. Fields initialized to defaults (0, null, false). 5. Constructor runs. 6. Reference returned.

**Q4: What is TLAB?**
> Thread-Local Allocation Buffer — each thread gets a private chunk of Eden space. Object allocation is a simple pointer bump within the TLAB — no synchronization needed. When TLAB fills, request a new one.

**Q5: What is the difference between minor GC and full GC?**
> Minor GC collects only the Young Generation (Eden + Survivors). Fast (ms). Full GC collects the entire heap — can pause for seconds. Goal of modern GCs (G1, ZGC) is to make full GC unnecessary.

**Q6: What causes OutOfMemoryError?**
> - `Java heap space`: heap full — objects can't be GC'd (memory leak or too small)
> - `GC overhead limit exceeded`: GC spending >98% time collecting <2% space
> - `Metaspace`: too many class definitions (class loader leak)
> - `Direct buffer memory`: off-heap `ByteBuffer` allocation limit

**Q7: How does escape analysis optimize allocation?**
> If the JIT determines an object doesn't escape a method (no references stored or returned), it can allocate it on the stack or scalar-replace it (explode into primitive values). The object is then freed when the stack frame pops — no GC involvement at all.

**Q8: What is safepoint in GC?**
> A safepoint is a position in the program where the JVM can stop all threads to perform GC or other operations. Threads don't stop instantly — they run to their next safepoint (method call, loop backedge, etc.). Long loops without safepoints can delay GC pauses.

**Q9: What is the mark word in object header?**
> An 8-byte field storing: object hash code, GC age (Young Gen generation count), lock state (unlocked/biased/lightweight/heavyweight), and GC marking bits. It's repurposed during locking and GC.

**Q10: What is `-Xss` and when would you change it?**
> `-Xss` sets the stack size per thread. Default is 512KB-1MB. Increase for deep recursion; decrease to allow more threads with limited RAM. Deep recursion without increasing `-Xss` causes `StackOverflowError`.

---

## Challenges

1. **ClassLoader**: Use `URLClassLoader` to load a class from a `.class` file at runtime and invoke a method.
2. **Bytecode reading**: Use `javap -verbose` on a simple class; identify the constant pool, local variable table, and bytecode instructions.
3. **JIT warm-up**: Time a method before and after JIT kicks in (run in a loop and observe latency improvement).
4. **Heap analysis**: Write a program that leaks memory; take a heap dump; analyze with Eclipse MAT.
5. **GC logging**: Run an app with `-Xlog:gc*:file=gc.log` and interpret pause times and collection types.
6. **Stack depth**: Find the max recursion depth before `StackOverflowError` with default `-Xss`, then with `-Xss4m`.
7. **TLAB observation**: Use `-XX:+PrintTLAB` (or JFR) to observe per-thread allocation buffers.
