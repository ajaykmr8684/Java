// =============================================================================
// Chapter 16 - Threading & Concurrency Basics
// =============================================================================
// Run: javac Threading.java && java Threading
// =============================================================================

import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.*;

public class Threading {

    public static void main(String[] args) throws Exception {
        System.out.println("=== Chapter 16: Threading & Concurrency Basics ===\n");

        demonstrateThreadCreation();
        demonstrateRaceCondition();
        demonstrateSynchronized();
        demonstrateAtomicInteger();
        demonstrateVolatile();
        demonstrateWaitNotify();
        demonstrateJoin();
        demonstrateDeadlockFix();
        runChallenges();
    }

    // -------------------------------------------------------------------------
    static void demonstrateThreadCreation() throws InterruptedException {
        System.out.println("--- Thread Creation ---");

        // Method 1: extend Thread
        Thread t1 = new Thread() {
            @Override public void run() {
                System.out.println("  T1 (extend Thread): " + Thread.currentThread().getName());
            }
        };

        // Method 2: Runnable lambda (preferred)
        Thread t2 = new Thread(() ->
            System.out.println("  T2 (Runnable): " + Thread.currentThread().getName()),
            "WorkerThread-2"
        );

        // Method 3: Named thread with priority
        Thread t3 = new Thread(() ->
            System.out.println("  T3 (priority " + Thread.currentThread().getPriority() + "): "
                + Thread.currentThread().getName()));
        t3.setPriority(Thread.MAX_PRIORITY);

        t1.start();
        t2.start();
        t3.start();
        t1.join(); t2.join(); t3.join();

        System.out.println("  Daemon thread demo:");
        Thread daemon = new Thread(() -> {
            System.out.println("  Daemon started");
            try { Thread.sleep(50); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            System.out.println("  Daemon ending");
        });
        daemon.setDaemon(true);
        daemon.start();
        Thread.sleep(10); // give it a moment
        System.out.println("  isDaemon: " + daemon.isDaemon() + "\n");
    }

    // -------------------------------------------------------------------------
    static int unsafeCounter = 0;

    static void demonstrateRaceCondition() throws InterruptedException {
        System.out.println("--- Race Condition (Intentional) ---");
        unsafeCounter = 0;
        int threadCount = 5, iterations = 1000;
        Thread[] threads = new Thread[threadCount];
        for (int i = 0; i < threadCount; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < iterations; j++) unsafeCounter++; // NOT atomic!
            });
            threads[i].start();
        }
        for (Thread t : threads) t.join();
        System.out.println("  Expected: " + (threadCount * iterations)
            + " | Actual: " + unsafeCounter
            + " (likely wrong due to race condition)\n");
    }

    // -------------------------------------------------------------------------
    static int safeCounter = 0;
    static final Object lock = new Object();

    static void demonstrateSynchronized() throws InterruptedException {
        System.out.println("--- synchronized Fix ---");
        safeCounter = 0;
        int threadCount = 5, iterations = 1000;
        Thread[] threads = new Thread[threadCount];
        for (int i = 0; i < threadCount; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < iterations; j++) {
                    synchronized (lock) { safeCounter++; }
                }
            });
            threads[i].start();
        }
        for (Thread t : threads) t.join();
        System.out.println("  Expected: " + (threadCount * iterations)
            + " | Actual: " + safeCounter + " (always correct)\n");
    }

    // -------------------------------------------------------------------------
    static void demonstrateAtomicInteger() throws InterruptedException {
        System.out.println("--- AtomicInteger (Lock-Free) ---");
        AtomicInteger atomicCounter = new AtomicInteger(0);
        int threadCount = 5, iterations = 1000;
        Thread[] threads = new Thread[threadCount];
        for (int i = 0; i < threadCount; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < iterations; j++) atomicCounter.incrementAndGet();
            });
            threads[i].start();
        }
        for (Thread t : threads) t.join();
        System.out.println("  AtomicInteger result: " + atomicCounter.get()
            + " (correct, no lock overhead)\n");
    }

    // -------------------------------------------------------------------------
    static volatile boolean running = true;

    static void demonstrateVolatile() throws InterruptedException {
        System.out.println("--- volatile Visibility ---");
        running = true;
        Thread worker = new Thread(() -> {
            int spins = 0;
            while (running) spins++;
            System.out.println("  Worker stopped after " + spins + " spins (saw volatile update)");
        });
        worker.start();
        Thread.sleep(5);
        running = false;   // visible across threads because of volatile
        worker.join();
        System.out.println();
    }

    // -------------------------------------------------------------------------
    // Producer-Consumer with wait/notifyAll
    static final int BUFFER_SIZE = 3;
    static final Queue<Integer> buffer = new LinkedList<>();

    static void demonstrateWaitNotify() throws InterruptedException {
        System.out.println("--- Producer-Consumer (wait/notifyAll) ---");

        Thread producer = new Thread(() -> {
            for (int i = 1; i <= 6; i++) {
                synchronized (buffer) {
                    while (buffer.size() == BUFFER_SIZE) {
                        try { buffer.wait(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); return; }
                    }
                    buffer.offer(i);
                    System.out.println("  Produced: " + i + " | buffer: " + buffer);
                    buffer.notifyAll();
                }
            }
        }, "Producer");

        Thread consumer = new Thread(() -> {
            for (int i = 0; i < 6; i++) {
                synchronized (buffer) {
                    while (buffer.isEmpty()) {
                        try { buffer.wait(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); return; }
                    }
                    int val = buffer.poll();
                    System.out.println("  Consumed: " + val + " | buffer: " + buffer);
                    buffer.notifyAll();
                }
                try { Thread.sleep(30); } catch (InterruptedException e) { Thread.currentThread().interrupt(); return; }
            }
        }, "Consumer");

        producer.start();
        consumer.start();
        producer.join();
        consumer.join();
        System.out.println();
    }

    // -------------------------------------------------------------------------
    static void demonstrateJoin() throws InterruptedException {
        System.out.println("--- join() ---");
        Thread t = new Thread(() -> {
            try {
                System.out.println("  Worker: starting expensive task");
                Thread.sleep(100);
                System.out.println("  Worker: done");
            } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        });
        t.start();
        System.out.println("  Main: waiting for worker...");
        t.join();   // main blocks here until t finishes
        System.out.println("  Main: worker completed, continuing\n");
    }

    // -------------------------------------------------------------------------
    // Deadlock fix: always acquire locks in the same order
    static final Object lockA = new Object();
    static final Object lockB = new Object();

    static void demonstrateDeadlockFix() throws InterruptedException {
        System.out.println("--- Deadlock Prevention (Consistent Lock Order) ---");

        // SAFE: both threads acquire lockA then lockB
        Thread t1 = new Thread(() -> {
            synchronized (lockA) {
                try { Thread.sleep(10); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                synchronized (lockB) {
                    System.out.println("  T1 acquired A then B");
                }
            }
        });

        Thread t2 = new Thread(() -> {
            synchronized (lockA) {   // same order — no deadlock
                synchronized (lockB) {
                    System.out.println("  T2 acquired A then B");
                }
            }
        });

        t1.start(); t2.start();
        t1.join();  t2.join();
        System.out.println("  (If reversed the order on T2, this would deadlock)\n");
    }

    // =========================================================================
    // CHALLENGES
    // =========================================================================
    static void runChallenges() throws InterruptedException {
        System.out.println("=== Challenges ===\n");

        // Challenge 1: Parallel sum of array
        System.out.println("Challenge #1: Parallel Array Sum");
        int[] arr = new int[1_000_000];
        Arrays.fill(arr, 1);
        int segments = 4;
        int segLen = arr.length / segments;
        AtomicLong totalSum = new AtomicLong(0);
        Thread[] sumThreads = new Thread[segments];
        for (int i = 0; i < segments; i++) {
            final int from = i * segLen;
            final int to   = (i == segments - 1) ? arr.length : from + segLen;
            sumThreads[i]  = new Thread(() -> {
                long partial = 0;
                for (int j = from; j < to; j++) partial += arr[j];
                totalSum.addAndGet(partial);
            });
            sumThreads[i].start();
        }
        for (Thread t : sumThreads) t.join();
        System.out.println("  Sum of " + arr.length + " ones: " + totalSum.get());

        // Challenge 2: CyclicBarrier
        System.out.println("\nChallenge #2: CyclicBarrier — 4 threads at checkpoint");
        CyclicBarrier barrier = new CyclicBarrier(4,
            () -> System.out.println("  [Barrier] All 4 threads reached checkpoint!"));
        for (int i = 0; i < 4; i++) {
            final int id = i;
            new Thread(() -> {
                try {
                    Thread.sleep((long)(Math.random() * 100));
                    System.out.println("  Thread " + id + " ready");
                    barrier.await();
                    System.out.println("  Thread " + id + " continuing after barrier");
                } catch (Exception e) { Thread.currentThread().interrupt(); }
            }).start();
        }
        Thread.sleep(400);  // wait for demo

        // Challenge 3: CountDownLatch — starter pistol
        System.out.println("\nChallenge #3: CountDownLatch — starter pistol");
        CountDownLatch latch = new CountDownLatch(1);
        for (int i = 0; i < 3; i++) {
            final int id = i;
            new Thread(() -> {
                try {
                    System.out.println("  Runner " + id + " at starting line");
                    latch.await();   // all wait for gun
                    System.out.println("  Runner " + id + " running!");
                } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }).start();
        }
        Thread.sleep(50);
        System.out.println("  >> BANG! <<");
        latch.countDown();   // releases all runners
        Thread.sleep(100);

        // Challenge 4: Thread state observation
        System.out.println("\nChallenge #4: Thread State Transitions");
        Thread observed = new Thread(() -> {
            try { Thread.sleep(200); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        });
        System.out.println("  Before start: " + observed.getState());
        observed.start();
        System.out.println("  After start:  " + observed.getState());
        Thread.sleep(50);
        System.out.println("  While sleeping:" + observed.getState());
        observed.join();
        System.out.println("  After join:   " + observed.getState());
    }
}
