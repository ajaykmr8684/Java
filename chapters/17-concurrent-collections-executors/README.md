# Chapter 17 — Concurrent Collections & Executors

---

## ELI5 — Explain Like You're 10

Think of a busy restaurant. One chef for everything = slow. Multiple chefs with their own cutting boards but sharing one stove = chaos. But with a **head chef** (Executor) managing who does what, and **special shared tools** (concurrent collections) designed for multiple people — that's an organized kitchen that runs fast!

---

## Concurrent Collections

Regular collections (ArrayList, HashMap) are NOT thread-safe. Using them from multiple threads causes data corruption. Options:
1. `Collections.synchronizedXxx()` wrappers — add synchronization, but coarse-grained (entire method locked)
2. `java.util.concurrent` collections — designed for concurrency, fine-grained locking or lock-free

### ConcurrentHashMap

```java
import java.util.concurrent.*;

// Thread-safe, high-performance HashMap:
ConcurrentHashMap<String, Integer> map = new ConcurrentHashMap<>();

// Standard operations are thread-safe:
map.put("a", 1);
map.get("a");

// Atomic compound operations:
map.putIfAbsent("b", 2);                        // only put if key absent
map.computeIfAbsent("c", k -> k.length());       // compute if absent
map.computeIfPresent("a", (k, v) -> v + 1);      // compute if present
map.compute("a", (k, v) -> v == null ? 1 : v + 1); // compute always
map.merge("a", 1, Integer::sum);                  // merge value

// NOT atomic — don't use these for compound checks:
// if (!map.containsKey(k)) { map.put(k, v); }  // WRONG — race condition!
// USE: map.putIfAbsent(k, v);  // atomic!

// How ConcurrentHashMap works (Java 8+):
// - No global lock — uses CAS + synchronized on individual bins
// - Reads: lock-free (no synchronization)
// - Writes: CAS for empty bins, synchronized for non-empty bins
// - Default concurrency level effectively = number of bins

// Bulk operations (Java 8+) — executed in parallel:
map.forEach(2, (k, v) -> System.out.println(k + "=" + v));  // parallelism threshold=2
String result = map.search(1, (k, v) -> v > 5 ? k : null);  // find first key with v>5
int sum = map.reduceValues(1, Integer::sum);  // sum all values
```

### CopyOnWriteArrayList

```java
// Best for: many reads, rare writes:
CopyOnWriteArrayList<String> list = new CopyOnWriteArrayList<>();
list.add("a");
list.add("b");

// Reads: lock-free, thread-safe (operate on snapshot)
// Writes: create a FULL COPY of the array, modify copy, replace atomically
list.add("c");  // copies entire backing array!

// Iteration is ALWAYS safe (iterates over a snapshot at time of iterator creation):
for (String s : list) {
    // Can safely modify list here — iterates over old snapshot, no ConcurrentModificationException
    list.remove(s);  // OK (unlike regular ArrayList where this would throw)
}

// Use case: event listener lists (many reads, infrequent add/remove)
// NOT for: large lists with frequent writes (full copy on each write)
```

### BlockingQueue — Producer-Consumer Pattern

```java
// BlockingQueue implementations:
BlockingQueue<String> queue = new ArrayBlockingQueue<>(100);  // bounded
BlockingQueue<String> queue2 = new LinkedBlockingQueue<>();    // unbounded
BlockingQueue<String> queue3 = new PriorityBlockingQueue<>();  // priority-ordered
BlockingQueue<String> queue4 = new SynchronousQueue<>();       // no buffer (direct handoff)
BlockingQueue<String> queue5 = new DelayQueue<>();             // delayed elements

// Producer thread:
queue.put("item");           // blocks if full
queue.offer("item");         // returns false if full (no block)
queue.offer("item", 500, TimeUnit.MILLISECONDS);  // wait up to 500ms

// Consumer thread:
String item = queue.take();                           // blocks if empty
String item2 = queue.poll();                         // null if empty
String item3 = queue.poll(500, TimeUnit.MILLISECONDS); // wait up to 500ms

// Producer-Consumer with BlockingQueue — classic pattern:
class Producer implements Runnable {
    private final BlockingQueue<Integer> queue;
    Producer(BlockingQueue<Integer> q) { this.queue = q; }
    public void run() {
        for (int i = 0; i < 100; i++) {
            try { queue.put(i); } catch (InterruptedException e) { break; }
        }
    }
}
class Consumer implements Runnable {
    private final BlockingQueue<Integer> queue;
    Consumer(BlockingQueue<Integer> q) { this.queue = q; }
    public void run() {
        while (true) {
            try {
                Integer item = queue.take();
                process(item);
            } catch (InterruptedException e) { break; }
        }
    }
}
```

---

## Executor Framework

### Why Executors?

Creating raw threads is expensive (OS thread creation, stack allocation). For many short tasks, creating a thread per task is wasteful. Executors manage a **thread pool** — reuse threads for multiple tasks.

```java
import java.util.concurrent.*;

// Don't do this for many tasks:
new Thread(() -> task.run()).start();  // new OS thread per task — expensive!

// Instead, submit to an executor:
ExecutorService executor = Executors.newFixedThreadPool(4);
executor.submit(() -> task.run());  // reuses one of 4 pooled threads
```

### Creating Executors

```java
// Fixed thread pool — N threads, queue for excess:
ExecutorService fixed = Executors.newFixedThreadPool(4);

// Cached thread pool — grows as needed, idle threads die after 60s:
ExecutorService cached = Executors.newCachedThreadPool();
// Good for: many short-lived tasks; BAD for: many concurrent tasks (unbounded thread growth!)

// Single thread — one thread, tasks execute sequentially:
ExecutorService single = Executors.newSingleThreadExecutor();
// Guarantees: tasks run in order, never concurrently

// Scheduled executor — run with delay or periodically:
ScheduledExecutorService scheduled = Executors.newScheduledThreadPool(2);
scheduled.schedule(() -> task.run(), 5, TimeUnit.SECONDS);  // run after 5s delay
scheduled.scheduleAtFixedRate(() -> task.run(), 0, 1, TimeUnit.SECONDS);  // every 1s
scheduled.scheduleWithFixedDelay(() -> task.run(), 0, 1, TimeUnit.SECONDS); // 1s after prev completes

// Work-stealing pool (Java 8+) — uses ForkJoinPool:
ExecutorService workStealing = Executors.newWorkStealingPool();
```

### Submit Tasks and Get Results

```java
ExecutorService executor = Executors.newFixedThreadPool(4);

// Runnable — no return value:
executor.execute(() -> System.out.println("task"));
Future<?> f1 = executor.submit(() -> System.out.println("task"));  // can check completion

// Callable — returns a value:
Future<Integer> future = executor.submit(() -> {
    Thread.sleep(1000);
    return 42;
});

// Get result (blocks until done):
try {
    Integer result = future.get();        // block indefinitely
    Integer result2 = future.get(5, TimeUnit.SECONDS);  // timeout after 5s
} catch (TimeoutException e) {
    future.cancel(true);  // cancel if timeout
} catch (ExecutionException e) {
    // task threw an exception — wrapped in ExecutionException
    Throwable cause = e.getCause();
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
}

// Non-blocking checks:
future.isDone();     // completed (normally, exceptionally, or cancelled)?
future.isCancelled(); // was it cancelled?
future.cancel(true);  // attempt to cancel; true=interrupt if running

// invokeAll — run multiple tasks, get all results:
List<Callable<Integer>> tasks = List.of(() -> 1, () -> 2, () -> 3);
List<Future<Integer>> futures = executor.invokeAll(tasks);  // waits for all
for (Future<Integer> f : futures) {
    System.out.println(f.get());
}

// invokeAny — run multiple, return first successful result:
Integer first = executor.invokeAny(tasks);  // returns 1, 2, or 3 — whichever finishes first

// Always shut down!
executor.shutdown();     // no new tasks; wait for existing to complete
executor.shutdownNow();  // interrupt running tasks, return queued tasks
executor.awaitTermination(60, TimeUnit.SECONDS);  // wait for shutdown
```

### CompletableFuture (Java 8+) — Async Pipelines

```java
// CompletableFuture — async computation with callbacks:
CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> {
    // runs on ForkJoinPool.commonPool()
    return fetchDataFromNetwork();
});

// Chain transformations:
CompletableFuture<Integer> result = future
    .thenApply(data -> parseData(data))           // transform result
    .thenApply(parsed -> countItems(parsed));     // transform again

// Side effects (no return):
future.thenAccept(data -> System.out.println("Got: " + data));

// Chain async operations:
CompletableFuture<Integer> combined = future
    .thenCompose(data -> CompletableFuture.supplyAsync(() -> process(data)));

// Combine two futures:
CompletableFuture<String> future1 = CompletableFuture.supplyAsync(() -> "Hello");
CompletableFuture<String> future2 = CompletableFuture.supplyAsync(() -> "World");
CompletableFuture<String> both = future1.thenCombine(future2, (a, b) -> a + " " + b);

// Wait for all:
CompletableFuture.allOf(future1, future2).thenRun(() -> System.out.println("All done"));

// Wait for any:
CompletableFuture.anyOf(future1, future2).thenAccept(result -> System.out.println(result));

// Error handling:
future
    .thenApply(data -> riskyTransform(data))
    .exceptionally(ex -> "default value on error")  // handle exceptions
    .whenComplete((result, ex) -> {  // runs regardless of success/failure
        if (ex != null) log("Error: " + ex);
        else log("Success: " + result);
    });

// Custom executor for async tasks:
Executor myExecutor = Executors.newFixedThreadPool(10);
CompletableFuture.supplyAsync(() -> fetchData(), myExecutor);
```

---

## ThreadPoolExecutor — Fine-Grained Control

```java
// For production use, configure ThreadPoolExecutor directly (vs Executors factory):
ThreadPoolExecutor executor = new ThreadPoolExecutor(
    2,              // corePoolSize: minimum threads always kept alive
    10,             // maximumPoolSize: max threads when queue is full
    60, TimeUnit.SECONDS, // keepAliveTime: idle threads above core die after this
    new LinkedBlockingQueue<>(100),  // queue for tasks when all threads busy
    Executors.defaultThreadFactory(), // thread factory
    new ThreadPoolExecutor.CallerRunsPolicy()  // what to do when queue is full
);

// Rejection policies (when pool is full and queue is full):
// AbortPolicy (default): throw RejectedExecutionException
// CallerRunsPolicy: caller's thread executes the task (backpressure)
// DiscardPolicy: silently discard the task
// DiscardOldestPolicy: discard oldest queued task, retry submit

// Monitor pool:
executor.getPoolSize();         // current thread count
executor.getActiveCount();      // threads currently executing tasks
executor.getQueue().size();     // tasks waiting in queue
executor.getCompletedTaskCount(); // tasks completed
```

---

## Interview Questions

### Basic

**Q1: What is a thread pool and why use it?**
A pool of pre-created worker threads. Tasks are submitted to a queue; idle threads pick up tasks. Benefits: avoids overhead of thread creation/destruction per task, limits maximum concurrency (prevents system overload), enables task queuing and rejection policies.

**Q2: What is the difference between `submit()` and `execute()`?**
`execute()` takes Runnable, no return value, exceptions propagate if uncaught. `submit()` takes Runnable or Callable, returns a Future, exceptions are captured in the Future (retrieved via `future.get()`). Use `submit()` when you need the result or exception.

**Q3: What is ConcurrentHashMap? How is it different from HashMap?**
Thread-safe HashMap. Java 8+: uses CAS for empty buckets, synchronized for non-empty — no global lock. Reads are lock-free. HashMap is NOT thread-safe. `Collections.synchronizedMap(HashMap)` uses one global lock for all operations — slower. ConcurrentHashMap has much better concurrency.

**Q4: What is a BlockingQueue?**
A queue that blocks on `take()` if empty and on `put()` if full. Perfect for producer-consumer patterns: producers put items, consumers take them; natural backpressure when consumers are slow.

**Q5: How do you properly shut down an ExecutorService?**
`executor.shutdown()` — rejects new tasks, waits for existing to complete. Then `executor.awaitTermination(timeout, unit)` — waits for completion. If it times out, call `executor.shutdownNow()` to interrupt running tasks. Check `executor.isTerminated()` to confirm.

### Intermediate

**Q6: What is the difference between `Future` and `CompletableFuture`?**
`Future`: basic async result holder; blocking `get()`, no callback support, no composition. `CompletableFuture`: rich async pipeline API — `thenApply()`, `thenCompose()`, `exceptionally()`, `allOf()`, `anyOf()`. Enables non-blocking async workflows with callbacks.

**Q7: What is `CopyOnWriteArrayList` used for?**
Thread-safe List for scenarios with many concurrent reads and few writes. Reads are lock-free (operate on current snapshot). Writes copy the entire backing array — expensive, so not for frequent writes. Common use: event listener lists, plugin registries.

**Q8: What is the difference between `scheduleAtFixedRate()` and `scheduleWithFixedDelay()`?**
`scheduleAtFixedRate(task, initialDelay, period, unit)`: runs task every `period`, regardless of how long task takes. If task takes longer than period, next run starts immediately after (no overlap — single thread). `scheduleWithFixedDelay(task, initialDelay, delay, unit)`: waits `delay` AFTER previous task completes, then runs next. More predictable if task duration varies.

**Q9: What is `ExecutionException` in `Future.get()`?**
When a submitted task throws an exception, it's wrapped in `ExecutionException` and thrown by `future.get()`. Retrieve the original exception with `e.getCause()`. This is how Callable exceptions are propagated — they can't throw checked exceptions through the Future API directly.

**Q10: What happens when a ThreadPoolExecutor's queue is full and max threads are busy?**
The configured RejectionHandler runs. Default: `AbortPolicy` — throws `RejectedExecutionException`. Alternatives: `CallerRunsPolicy` (submitting thread runs the task — provides backpressure), `DiscardPolicy` (silent drop), `DiscardOldestPolicy` (drop oldest queued task).

### Advanced / Tricky

**Q11: Why is `Executors.newCachedThreadPool()` potentially dangerous?**
It creates new threads on demand with no upper limit. Under heavy load, it can create thousands of threads, exhausting system resources and causing OutOfMemoryError. Use `ThreadPoolExecutor` with explicit maximum pool size and bounded queue in production.

**Q12: What is the difference between core pool size and max pool size in `ThreadPoolExecutor`?**
If active threads < corePoolSize: always create new thread (even if queue is empty). If corePoolSize <= threads: queue the task first. If queue is full AND threads < maxPoolSize: create new thread beyond core. If queue full AND threads = maxPoolSize: reject. Threads above corePoolSize are killed after keepAliveTime idle.

**Q13: How does `CompletableFuture.allOf()` work?**
Returns a new CompletableFuture that completes when ALL given futures complete. The returned future's value is Void — you need to call `get()` on individual futures to get their results. Use `thenRun()` after `allOf()` to execute code when all are done.

**Q14: What is the ForkJoinPool and how is it different from ThreadPoolExecutor?**
ForkJoinPool is optimized for recursive divide-and-conquer tasks (ForkJoinTask: RecursiveTask/RecursiveAction). Uses **work-stealing** — idle threads steal tasks from busy threads' queues. `CompletableFuture.supplyAsync()` and `Stream.parallelStream()` use `ForkJoinPool.commonPool()`. ThreadPoolExecutor is for independent tasks; ForkJoinPool for recursive splitting.

**Q15: What is the difference between `ConcurrentHashMap.putIfAbsent()` and `computeIfAbsent()`?**
`putIfAbsent(key, value)`: always evaluates `value` expression before calling (eager). `computeIfAbsent(key, fn)`: only calls `fn` if key is absent (lazy). For expensive value creation (e.g., new ArrayList()), use `computeIfAbsent` to avoid creating the object when the key already exists.

---

## Quick Reference

| Collection | Thread-safe How | Best For |
|-----------|----------------|---------|
| ConcurrentHashMap | CAS + per-bucket sync | High-concurrency read/write map |
| CopyOnWriteArrayList | Copy-on-write | Many reads, rare writes |
| ArrayBlockingQueue | Single lock | Bounded producer-consumer |
| LinkedBlockingQueue | Two locks (head/tail) | Unbounded producer-consumer |
| ConcurrentLinkedQueue | Lock-free CAS | Non-blocking queue |

| Executor | Threads | Queue |
|---------|---------|-------|
| newFixedThreadPool(n) | n fixed | Unbounded |
| newCachedThreadPool() | 0..∞ | SynchronousQueue |
| newSingleThreadExecutor() | 1 | Unbounded |
| newScheduledThreadPool(n) | n | Delay queue |

| Future Method | Behavior |
|--------------|---------|
| get() | Block until done |
| get(timeout, unit) | Block until done or timeout |
| isDone() | Non-blocking check |
| cancel(mayInterrupt) | Request cancellation |

| CompletableFuture | Description |
|------------------|-------------|
| supplyAsync(fn) | Run fn async, return result |
| thenApply(fn) | Transform result |
| thenCompose(fn) | Chain async operations |
| exceptionally(fn) | Handle errors |
| allOf(futures...) | Wait for all |
| anyOf(futures...) | Return first complete |
