// =============================================================================
// Chapter 17 - Concurrent Collections & Executors
// =============================================================================
// Run: javac Executors.java && java Executors
// =============================================================================

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.stream.*;

public class Executors {

    public static void main(String[] args) throws Exception {
        System.out.println("=== Chapter 17: Concurrent Collections & Executors ===\n");

        demonstrateConcurrentHashMap();
        demonstrateBlockingQueue();
        demonstrateCopyOnWriteArrayList();
        demonstrateExecutorService();
        demonstrateCompletableFuture();
        demonstrateForkJoin();
        demonstrateReentrantLock();
        demonstrateSemaphore();
        runChallenges();
    }

    // -------------------------------------------------------------------------
    static void demonstrateConcurrentHashMap() throws InterruptedException {
        System.out.println("--- ConcurrentHashMap ---");
        ConcurrentHashMap<String, AtomicInteger> wordCount = new ConcurrentHashMap<>();
        String[] words = {"apple", "banana", "apple", "cherry", "banana", "apple"};

        Thread[] threads = new Thread[words.length];
        for (int i = 0; i < words.length; i++) {
            final String word = words[i];
            threads[i] = new Thread(() ->
                wordCount.computeIfAbsent(word, k -> new AtomicInteger(0)).incrementAndGet());
            threads[i].start();
        }
        for (Thread t : threads) t.join();

        System.out.println("  Word counts: " + new TreeMap<>(wordCount));

        // Atomic compound ops
        wordCount.merge("apple", new AtomicInteger(10), (old, inc) -> {
            old.addAndGet(inc.get()); return old;
        });
        System.out.println("  After merge apple+10: " + wordCount.get("apple").get() + "\n");
    }

    // -------------------------------------------------------------------------
    static void demonstrateBlockingQueue() throws InterruptedException {
        System.out.println("--- BlockingQueue (Producer-Consumer) ---");
        BlockingQueue<String> queue = new ArrayBlockingQueue<>(3);

        Thread producer = new Thread(() -> {
            String[] items = {"item-1", "item-2", "item-3", "item-4", "item-5"};
            for (String item : items) {
                try {
                    queue.put(item);   // blocks if full
                    System.out.println("  Produced: " + item);
                } catch (InterruptedException e) { Thread.currentThread().interrupt(); return; }
            }
        });

        Thread consumer = new Thread(() -> {
            for (int i = 0; i < 5; i++) {
                try {
                    String item = queue.take();  // blocks if empty
                    System.out.println("  Consumed: " + item);
                    Thread.sleep(30);
                } catch (InterruptedException e) { Thread.currentThread().interrupt(); return; }
            }
        });

        producer.start();
        consumer.start();
        producer.join();
        consumer.join();
        System.out.println();
    }

    // -------------------------------------------------------------------------
    static void demonstrateCopyOnWriteArrayList() throws InterruptedException {
        System.out.println("--- CopyOnWriteArrayList ---");
        CopyOnWriteArrayList<String> list = new CopyOnWriteArrayList<>();
        list.addAll(Arrays.asList("a", "b", "c"));

        // Safe iteration while another thread modifies
        Thread reader = new Thread(() -> {
            for (String s : list) {
                System.out.print("  r:" + s + " ");
                try { Thread.sleep(10); } catch (InterruptedException e) { Thread.currentThread().interrupt(); return; }
            }
            System.out.println();
        });

        Thread writer = new Thread(() -> {
            list.add("d");
            list.add("e");
            System.out.println("  [Writer] added d, e");
        });

        reader.start();
        Thread.sleep(5);
        writer.start();
        reader.join(); writer.join();
        System.out.println("  Final list: " + list + "\n");
    }

    // -------------------------------------------------------------------------
    static void demonstrateExecutorService() throws InterruptedException, ExecutionException {
        System.out.println("--- ExecutorService ---");

        // Fixed thread pool
        ExecutorService fixed = java.util.concurrent.Executors.newFixedThreadPool(3);
        List<Future<Integer>> futures = new ArrayList<>();

        for (int i = 1; i <= 6; i++) {
            final int taskId = i;
            futures.add(fixed.submit(() -> {
                Thread.sleep(50);
                System.out.println("  Task " + taskId + " on " + Thread.currentThread().getName());
                return taskId * taskId;
            }));
        }

        int total = 0;
        for (Future<Integer> f : futures) total += f.get();  // wait for each result
        System.out.println("  Sum of squares: " + total);

        fixed.shutdown();
        fixed.awaitTermination(5, TimeUnit.SECONDS);

        // ScheduledExecutorService
        System.out.println("\n  ScheduledExecutorService:");
        ScheduledExecutorService scheduler = java.util.concurrent.Executors.newScheduledThreadPool(1);
        scheduler.schedule(() -> System.out.println("  [Delayed] runs after 100ms"), 100, TimeUnit.MILLISECONDS);

        AtomicInteger tick = new AtomicInteger(0);
        ScheduledFuture<?> periodic = scheduler.scheduleAtFixedRate(
            () -> System.out.println("  [Periodic] tick " + tick.incrementAndGet()),
            50, 100, TimeUnit.MILLISECONDS);

        Thread.sleep(400);
        periodic.cancel(false);
        scheduler.shutdown();
        System.out.println();
    }

    // -------------------------------------------------------------------------
    static void demonstrateCompletableFuture() throws Exception {
        System.out.println("--- CompletableFuture ---");

        // Simple async chain
        CompletableFuture<String> cf = CompletableFuture
            .supplyAsync(() -> {
                simulateDelay(50);
                return "raw-data";
            })
            .thenApply(data -> data.toUpperCase())
            .thenApply(data -> "[" + data + "]");

        System.out.println("  Result: " + cf.get());

        // thenCompose (flatMap for futures)
        CompletableFuture<String> user = CompletableFuture.supplyAsync(() -> {
            simulateDelay(30); return "user-42";
        });
        CompletableFuture<String> order = user.thenCompose(u ->
            CompletableFuture.supplyAsync(() -> {
                simulateDelay(30); return "order-for-" + u;
            }));
        System.out.println("  Composed: " + order.get());

        // allOf — wait for multiple
        CompletableFuture<String> f1 = CompletableFuture.supplyAsync(() -> { simulateDelay(50); return "A"; });
        CompletableFuture<String> f2 = CompletableFuture.supplyAsync(() -> { simulateDelay(70); return "B"; });
        CompletableFuture<String> f3 = CompletableFuture.supplyAsync(() -> { simulateDelay(30); return "C"; });

        CompletableFuture<Void> allDone = CompletableFuture.allOf(f1, f2, f3);
        allDone.get();
        System.out.println("  allOf results: " + f1.join() + f2.join() + f3.join());

        // anyOf — first to complete wins
        CompletableFuture<Object> fastest = CompletableFuture.anyOf(f1, f2, f3);
        System.out.println("  anyOf first: " + fastest.get());

        // Exception handling
        CompletableFuture<String> risky = CompletableFuture
            .<String>supplyAsync(() -> { throw new RuntimeException("network error"); })
            .exceptionally(ex -> "fallback: " + ex.getMessage());
        System.out.println("  exceptionally: " + risky.get() + "\n");
    }

    static void simulateDelay(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    // -------------------------------------------------------------------------
    static void demonstrateForkJoin() throws Exception {
        System.out.println("--- ForkJoinPool (Parallel Sum) ---");
        long[] bigArray = new long[10_000_000];
        Arrays.fill(bigArray, 1L);

        ForkJoinPool pool = new ForkJoinPool();
        long result = pool.invoke(new SumTask(bigArray, 0, bigArray.length));
        System.out.println("  Sum (ForkJoin): " + result);
        pool.shutdown();
        System.out.println();
    }

    static class SumTask extends RecursiveTask<Long> {
        static final int THRESHOLD = 500_000;
        final long[] array;
        final int from, to;

        SumTask(long[] array, int from, int to) {
            this.array = array; this.from = from; this.to = to;
        }

        @Override protected Long compute() {
            if (to - from <= THRESHOLD) {
                long sum = 0;
                for (int i = from; i < to; i++) sum += array[i];
                return sum;
            }
            int mid = (from + to) / 2;
            SumTask left  = new SumTask(array, from, mid);
            SumTask right = new SumTask(array, mid, to);
            left.fork();                           // async
            return right.compute() + left.join();  // join left result
        }
    }

    // -------------------------------------------------------------------------
    static void demonstrateReentrantLock() throws InterruptedException {
        System.out.println("--- ReentrantLock ---");
        java.util.concurrent.locks.ReentrantLock lock =
            new java.util.concurrent.locks.ReentrantLock(true); // fair
        AtomicInteger counter = new AtomicInteger(0);

        Runnable task = () -> {
            for (int i = 0; i < 1000; i++) {
                lock.lock();
                try { counter.incrementAndGet(); }
                finally { lock.unlock(); }  // ALWAYS in finally
            }
        };

        Thread t1 = new Thread(task); Thread t2 = new Thread(task);
        t1.start(); t2.start();
        t1.join(); t2.join();
        System.out.println("  Fair lock counter (expect 2000): " + counter.get());

        // tryLock demo
        boolean acquired = lock.tryLock();
        System.out.println("  tryLock without contention: " + acquired);
        if (acquired) lock.unlock();
        System.out.println();
    }

    // -------------------------------------------------------------------------
    static void demonstrateSemaphore() throws InterruptedException {
        System.out.println("--- Semaphore (Resource Pool, 3 permits) ---");
        Semaphore semaphore = new Semaphore(3);
        AtomicInteger concurrent = new AtomicInteger(0);
        AtomicInteger maxConcurrent = new AtomicInteger(0);

        Thread[] threads = new Thread[10];
        for (int i = 0; i < 10; i++) {
            final int id = i;
            threads[i] = new Thread(() -> {
                try {
                    semaphore.acquire();
                    int c = concurrent.incrementAndGet();
                    maxConcurrent.updateAndGet(m -> Math.max(m, c));
                    System.out.println("  Thread " + id + " using resource (concurrent: " + c + ")");
                    Thread.sleep(50);
                    concurrent.decrementAndGet();
                    semaphore.release();
                } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            });
            threads[i].start();
        }
        for (Thread t : threads) t.join();
        System.out.println("  Max concurrent (should be ≤3): " + maxConcurrent.get() + "\n");
    }

    // =========================================================================
    // CHALLENGES
    // =========================================================================
    static void runChallenges() throws Exception {
        System.out.println("=== Challenges ===\n");

        // Challenge 1: Parallel word count with ConcurrentHashMap
        System.out.println("Challenge #1: Parallel Word Count");
        String text = "java is great java is powerful streams make java beautiful java everywhere";
        String[] textWords = text.split(" ");
        ConcurrentHashMap<String, Long> freq = new ConcurrentHashMap<>();
        ExecutorService wc = java.util.concurrent.Executors.newFixedThreadPool(4);
        for (String w : textWords) {
            wc.execute(() -> freq.merge(w, 1L, Long::sum));
        }
        wc.shutdown();
        wc.awaitTermination(5, TimeUnit.SECONDS);
        freq.entrySet().stream().sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .forEach(e -> System.out.println("  " + e.getKey() + ": " + e.getValue()));

        // Challenge 2: Timeout with Future
        System.out.println("\nChallenge #2: Future with Timeout");
        ExecutorService to = java.util.concurrent.Executors.newSingleThreadExecutor();
        Future<String> slowTask = to.submit(() -> {
            Thread.sleep(2000); return "done";
        });
        try {
            String res = slowTask.get(200, TimeUnit.MILLISECONDS); // will timeout
            System.out.println("  Result: " + res);
        } catch (TimeoutException e) {
            System.out.println("  Task timed out — cancelling");
            slowTask.cancel(true);
        }
        to.shutdown();

        // Challenge 3: CompletableFuture allOf collect results
        System.out.println("\nChallenge #3: CompletableFuture — Aggregate 5 async results");
        List<CompletableFuture<Integer>> cfs = IntStream.rangeClosed(1, 5)
            .mapToObj(i -> CompletableFuture.supplyAsync(() -> {
                simulateDelay(50);
                return i * i;
            }))
            .collect(Collectors.toList());

        List<Integer> squares = CompletableFuture
            .allOf(cfs.toArray(new CompletableFuture[0]))
            .thenApply(v -> cfs.stream().map(CompletableFuture::join).collect(Collectors.toList()))
            .get();
        System.out.println("  Squares: " + squares + " sum=" + squares.stream().mapToInt(Integer::intValue).sum());
    }
}
