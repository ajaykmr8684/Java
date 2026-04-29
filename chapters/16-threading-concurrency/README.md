# Chapter 16 — Threading & Concurrency

---

## ELI5 — Explain Like You're 10

Imagine you're cooking. Instead of doing everything one step at a time (boil water, WAIT, then cut vegetables), you boil water AND cut vegetables at the same time. That's **multithreading** — multiple tasks happening simultaneously.

But if two cooks try to grab the same knife at the same time, someone gets hurt. **Synchronization** is the rule: "One person uses the knife at a time — wait your turn."

---

## Background

Concurrency is hard. Java built concurrency primitives into the language from the start:
- `Thread` class and `Runnable` interface
- `synchronized` keyword
- `volatile` keyword
The java.util.concurrent package (Java 5+) added higher-level tools: locks, executors, concurrent collections, atomic variables.

---

## Creating and Starting Threads

```java
// Method 1 — Extend Thread:
class MyThread extends Thread {
    @Override
    public void run() {
        System.out.println("Thread: " + getName());
    }
}
new MyThread().start();

// Method 2 — Implement Runnable (PREFERRED):
class MyTask implements Runnable {
    @Override
    public void run() {
        System.out.println("Task: " + Thread.currentThread().getName());
    }
}
new Thread(new MyTask()).start();

// Method 3 — Lambda (most concise):
Thread t = new Thread(() -> System.out.println("Lambda thread"));
t.start();

// WRONG — run() vs start():
t.run();   // executes run() on CURRENT thread — not a new thread!
t.start(); // creates new OS thread, schedules it, calls run() when scheduled
```

---

## Thread Lifecycle

```
NEW → RUNNABLE → RUNNING → BLOCKED/WAITING/TIMED_WAITING → TERMINATED
```

- **NEW**: Thread created, not yet started
- **RUNNABLE**: Started; ready to run or currently running
- **BLOCKED**: Waiting to acquire a monitor lock
- **WAITING**: Waiting indefinitely (Object.wait(), Thread.join())
- **TIMED_WAITING**: Waiting for specified time (Thread.sleep(), wait(timeout))
- **TERMINATED**: run() completed

```java
// Thread state queries:
Thread t = new Thread(() -> { });
t.getState();   // Thread.State enum
t.isAlive();    // true if started and not terminated
t.getName();    // thread name
t.getId();      // thread ID
t.isDaemon();   // is daemon thread?
t.getPriority();// 1-10 (Thread.MIN_PRIORITY to Thread.MAX_PRIORITY)

// Daemon threads:
Thread daemon = new Thread(() -> { while(true) { /* background work */ } });
daemon.setDaemon(true);  // must set BEFORE start()
daemon.start();
// JVM exits when all non-daemon threads finish (daemon threads are killed)
```

---

## Thread Methods

```java
// sleep — pause current thread:
Thread.sleep(1000);  // sleep 1 second; throws InterruptedException
// NEVER: Thread.sleep(1000) without try-catch — it's checked exception

// join — wait for another thread to finish:
Thread worker = new Thread(() -> doWork());
worker.start();
worker.join();     // current thread waits until worker finishes
worker.join(5000); // wait at most 5 seconds

// interrupt — request a thread to stop:
worker.interrupt();  // sets interrupt flag
// In worker thread, check: Thread.currentThread().isInterrupted()
// Or: InterruptedException is thrown when sleeping/waiting

// Proper interrupt handling:
Thread worker2 = new Thread(() -> {
    while (!Thread.currentThread().isInterrupted()) {
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();  // re-set flag!
            break;
        }
    }
});

// yield — hint to scheduler to give up CPU:
Thread.yield();  // rarely used; scheduler ignores it on most systems
```

---

## Synchronization — The `synchronized` Keyword

```java
// Problem without synchronization — race condition:
class Counter {
    private int count = 0;
    void increment() {
        count++;  // NOT atomic! read-modify-write; races in multi-thread
    }
}

// Solution 1 — synchronized method:
class SafeCounter {
    private int count = 0;
    synchronized void increment() {
        count++;  // only one thread at a time
    }
    synchronized int getCount() { return count; }
}
// synchronized on instance method: lock is 'this' object
// synchronized on static method: lock is the Class object

// Solution 2 — synchronized block (finer-grained):
class BetterCounter {
    private int count = 0;
    private final Object lock = new Object();  // dedicated lock object

    void increment() {
        synchronized (lock) {
            count++;
        }
        // can do non-synchronized work here
    }
}
```

---

## volatile Keyword

```java
// Problem without volatile — visibility issue:
class StopFlag {
    private boolean stop = false;  // might be cached in CPU register/cache!

    void stop() { stop = true; }

    void run() {
        while (!stop) {  // may see stale cached value forever!
            doWork();
        }
    }
}

// Solution — volatile:
class SafeStopFlag {
    private volatile boolean stop = false;  // always read from main memory

    void stop() { stop = true; }

    void run() {
        while (!stop) {  // always sees latest value
            doWork();
        }
    }
}
```

**volatile guarantees:**
1. **Visibility**: writes are immediately visible to all threads (no CPU caching)
2. **Ordering**: no reordering around volatile reads/writes (happens-before guarantee)

**volatile does NOT guarantee:**
- Atomicity of compound operations (check-then-act, i++ is still not atomic)

```java
// volatile is enough for: flag variables, single-writer, multiple-readers
// synchronized or atomic is needed for: read-modify-write (count++)
```

---

## The Happens-Before Relationship

Java Memory Model defines "happens-before" — if A happens-before B, then B sees A's effects.

Key happens-before rules:
1. Each action in a thread happens-before every subsequent action in that thread
2. A monitor unlock happens-before every subsequent lock on that same monitor
3. A write to a volatile field happens-before every subsequent read of that field
4. Thread.start() happens-before any action in the started thread
5. Any action in a thread happens-before Thread.join() returns

---

## wait() and notify() — Object Monitor Methods

```java
class SharedBuffer {
    private int value;
    private boolean hasValue = false;

    // Producer:
    synchronized void produce(int v) throws InterruptedException {
        while (hasValue) wait();    // wait() releases lock and waits
        value = v;
        hasValue = true;
        notify();                   // wake up one waiting thread
        // notifyAll() to wake all waiting threads
    }

    // Consumer:
    synchronized int consume() throws InterruptedException {
        while (!hasValue) wait();  // use while, not if (spurious wakeup!)
        hasValue = false;
        notify();
        return value;
    }
}
// wait() MUST be called from synchronized context!
// wait() releases the lock while waiting
// notify() wakes one thread (choice is JVM-dependent)
// notifyAll() wakes all waiting threads
// Always use while loop for the condition check (spurious wakeups!)
```

---

## java.util.concurrent — High-Level Concurrency

### ReentrantLock

```java
import java.util.concurrent.locks.*;

Lock lock = new ReentrantLock();
lock.lock();        // acquire lock (blocks until available)
try {
    // critical section
} finally {
    lock.unlock();  // ALWAYS unlock in finally!
}

// tryLock — non-blocking:
if (lock.tryLock()) {
    try { /* ... */ } finally { lock.unlock(); }
} else {
    // do something else if can't get lock
}

// tryLock with timeout:
if (lock.tryLock(500, TimeUnit.MILLISECONDS)) { ... }

// ReentrantLock vs synchronized:
// + Can tryLock (no blocking)
// + Can specify timeout
// + Can be interrupted while waiting
// + Can check if locked (isLocked(), isHeldByCurrentThread())
// + Fair mode (longest-waiting thread gets lock first)
// - Must manually unlock (synchronized auto-unlocks)
```

### Atomic Variables

```java
import java.util.concurrent.atomic.*;

// AtomicInteger — thread-safe increment without synchronization:
AtomicInteger counter = new AtomicInteger(0);
counter.get();              // read
counter.incrementAndGet();  // ++counter (atomic!)
counter.getAndIncrement();  // counter++ (atomic!)
counter.addAndGet(5);       // counter += 5
counter.compareAndSet(10, 20); // CAS: set to 20 only if current is 10

// AtomicLong, AtomicBoolean, AtomicReference<T> — similar API
AtomicReference<String> atomicString = new AtomicReference<>("initial");
atomicString.compareAndSet("initial", "updated");

// LongAdder — better than AtomicLong for high-contention counting:
LongAdder adder = new LongAdder();
adder.increment();
adder.add(5);
adder.sum();  // get total (not exact if concurrent adds happening)
```

### CountDownLatch, CyclicBarrier, Semaphore

```java
// CountDownLatch — wait for N events:
CountDownLatch latch = new CountDownLatch(3);
// In each of 3 threads:
latch.countDown();  // decrement count
// Main thread:
latch.await();  // blocks until count reaches 0

// CyclicBarrier — N threads wait for each other:
CyclicBarrier barrier = new CyclicBarrier(3, () -> System.out.println("All arrived!"));
// Each of 3 threads:
barrier.await();  // blocks until all 3 have called await()
// Reusable (unlike CountDownLatch)

// Semaphore — limit concurrent access to N:
Semaphore permits = new Semaphore(3);  // max 3 concurrent
permits.acquire();   // get a permit (blocks if none available)
try { /* limited resource use */ } finally {
    permits.release();  // always release in finally
}
```

---

## Common Concurrency Problems

```java
// 1. Race condition — unsynchronized check-then-act:
if (map.containsKey(key)) {       // thread A checks
    value = map.get(key);          // thread B removes key here
    process(value);                // value is now null!
}
// Fix: use ConcurrentHashMap.computeIfPresent or synchronize

// 2. Deadlock — two threads each hold a lock the other needs:
synchronized (lockA) {
    synchronized (lockB) { ... }  // Thread 1: holds A, wants B
}
synchronized (lockB) {
    synchronized (lockA) { ... }  // Thread 2: holds B, wants A → deadlock!
}
// Fix: always acquire locks in the same order

// 3. Livelock — threads keep responding to each other, making no progress
// Fix: introduce randomness or priority in conflict resolution

// 4. Starvation — a thread never gets access because others always get it first
// Fix: use fair locks (new ReentrantLock(true)) or fair scheduling
```

---

## Interview Questions

### Basic

**Q1: What is a thread?**
The smallest unit of execution within a process. Multiple threads share the same process memory space (heap), but each has its own stack and program counter. Java threads map to OS threads (in Java 21, virtual threads are lightweight user-mode threads).

**Q2: What is the difference between `start()` and `run()`?**
`start()` creates a new OS thread and calls `run()` asynchronously. `run()` called directly executes on the current thread — no new thread is created. Always call `start()` to get actual multithreading.

**Q3: What is `synchronized` in Java?**
A keyword that acquires a monitor lock before executing a block/method, ensuring only one thread can execute it at a time. Provides mutual exclusion and visibility guarantees. The lock is released when the block exits (normally or via exception).

**Q4: What is `volatile`?**
A field modifier that guarantees visibility — writes are immediately visible to all threads (not cached in CPU registers). Does NOT guarantee atomicity. Use for flags and single-writer situations. For atomicity: use `synchronized` or `AtomicInteger`.

**Q5: What is a race condition?**
When multiple threads access shared mutable state concurrently and the outcome depends on the timing/ordering of their execution. Example: two threads both increment a counter — each reads the old value, increments, writes — one increment is lost.

### Intermediate

**Q6: What is the difference between `wait()` and `sleep()`?**
`wait()`: releases the monitor lock and waits (must be in synchronized block); woken by `notify()`/`notifyAll()` or interrupt. `sleep()`: pauses the current thread for a specified time; does NOT release any locks; not a waiting condition.

**Q7: Why use `while` instead of `if` for condition in wait()?**
Spurious wakeups — a thread can wake from `wait()` without being notified (rare but possible per Java spec). Using `while` rechecks the condition after waking; `if` trusts the wakeup was valid (unsafe).

**Q8: What is a deadlock? How do you prevent it?**
Two or more threads each hold a lock and wait for the other's lock — circular dependency. Prevention: (1) always acquire locks in a consistent order. (2) Use tryLock with timeout. (3) Minimize lock scope. (4) Use higher-level concurrent utilities.

**Q9: What is the happens-before relationship?**
A memory model guarantee: if A happens-before B, then B is guaranteed to see A's effects. Key sources: synchronization, volatile, thread start/join. Code that correctly uses synchronization primitives gets visibility guarantees even on multi-core systems with caches.

**Q10: What is `AtomicInteger` and when to use it over `synchronized`?**
An integer with atomic (indivisible) operations implemented via CAS (Compare-And-Swap) — hardware-supported. Faster than `synchronized` for simple operations (no lock, no blocking). Use for: counters, flags, single-value state. Not for: multiple related state changes that must be atomic together.

### Advanced / Tricky

**Q11: What is the Java Memory Model (JMM)?**
Specification defining how threads interact through memory in Java. Defines: what operations are visible to which threads, in what order. Without the JMM, multi-core CPUs and compiler/JIT optimizations can reorder operations and cache values in ways that break multi-threaded code. The JMM defines "happens-before" rules that programmers can rely on.

**Q12: What is a daemon thread?**
A background thread that doesn't prevent JVM shutdown. The JVM exits when all non-daemon threads finish; daemon threads are killed. Set with `thread.setDaemon(true)` before `start()`. Used for: GC, finalizers, background services (JVM's own daemon threads). NOT for: tasks that must complete (use join() instead).

**Q13: Can `synchronized` methods be inherited?**
The `synchronized` modifier is not part of the method contract — it's an implementation detail. Subclasses don't inherit synchronization. If a subclass overrides a synchronized method without `synchronized`, the override is not synchronized. Solution: use locks on private objects (not `this`).

**Q14: What is the difference between ReentrantLock and synchronized?**
`ReentrantLock`: can tryLock, supports timeout, interruptible, fair mode, can check lock status. `synchronized`: simpler, automatic release, JVM can optimize, integrates with wait/notify. Use `synchronized` by default; `ReentrantLock` when you need its advanced features.

**Q15: What are virtual threads (Java 21)?**
Lightweight user-mode threads managed by the JVM (not OS). Can have millions of them. Block without consuming OS threads (blocking is "parked" on heap). Enable high-throughput concurrent servers without reactive/callback style. `Thread.ofVirtual().start(() -> ...)`.

---

## Quick Reference

| Concept | Key Point |
|---------|----------|
| start() | Creates new thread; run() on current thread |
| synchronized | Mutual exclusion; visibility guarantee |
| volatile | Visibility only; not atomic |
| wait()/notify() | Must be in synchronized; wait() releases lock |
| sleep() | Doesn't release locks |
| while(condition) wait() | Use while — spurious wakeups |
| Deadlock | Circular lock dependency; fix with lock ordering |
| AtomicInteger | CAS-based; faster than sync for simple ops |
| ReentrantLock | tryLock, timeout, interruptible |
| CountDownLatch | One-time latch; await N events |
| CyclicBarrier | Reusable; all N threads meet |
| Semaphore | Limit concurrent access to N |
| Daemon thread | Dies when non-daemon threads finish |
| Happens-before | JMM guarantee: A's effects visible to B |
