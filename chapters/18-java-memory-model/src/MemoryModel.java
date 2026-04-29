// =============================================================================
// Chapter 18 - Java Memory Model & Garbage Collection
// =============================================================================
// Run: javac MemoryModel.java && java MemoryModel
// Add -verbose:gc to see GC activity
// =============================================================================

import java.lang.ref.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

public class MemoryModel {

    public static void main(String[] args) throws Exception {
        System.out.println("=== Chapter 18: Java Memory Model & GC ===\n");

        demonstrateVisibilityBug();
        demonstrateVolatileFix();
        demonstrateDoublCheckedLocking();
        demonstrateAtomicReferences();
        demonstrateThreadLocal();
        demonstrateReferenceTypes();
        demonstrateGCPressure();
    }

    // -------------------------------------------------------------------------
    // Intentional visibility bug — may loop forever or exit quickly depending on JIT
    static boolean unsafeFlag = false;

    static void demonstrateVisibilityBug() throws InterruptedException {
        System.out.println("--- Visibility Bug (non-volatile flag) ---");
        unsafeFlag = false;

        Thread reader = new Thread(() -> {
            int spins = 0;
            // With JIT optimization, JVM may cache 'unsafeFlag' in a register
            // and never re-read from main memory → infinite loop (on some JVMs)
            while (!unsafeFlag) {
                spins++;
                if (spins > 50_000_000) {
                    System.out.println("  Reader: gave up after 50M spins (visibility issue!)");
                    return;
                }
            }
            System.out.println("  Reader: saw flag = true after " + spins + " spins");
        });

        reader.start();
        Thread.sleep(50);
        unsafeFlag = true;   // write without volatile — may not be seen!
        System.out.println("  Main: set unsafeFlag=true");
        reader.join(200);    // wait at most 200ms
        System.out.println("  (Behavior is JVM/JIT-dependent)\n");
    }

    // -------------------------------------------------------------------------
    static volatile boolean safeFlag = false;

    static void demonstrateVolatileFix() throws InterruptedException {
        System.out.println("--- volatile Fix ---");
        safeFlag = false;

        Thread reader = new Thread(() -> {
            int spins = 0;
            while (!safeFlag) spins++;  // always reads fresh from main memory
            System.out.println("  Reader: saw safeFlag=true after " + spins + " spins");
        });

        reader.start();
        Thread.sleep(5);
        safeFlag = true;
        System.out.println("  Main: set safeFlag=true");
        reader.join();
        System.out.println();
    }

    // -------------------------------------------------------------------------
    // Double-checked locking singleton — the correct volatile version
    static class Singleton {
        private static volatile Singleton instance; // volatile REQUIRED for correctness
        private final long creationTime = System.nanoTime();

        private Singleton() {}

        public static Singleton getInstance() {
            if (instance == null) {                    // first check — no lock
                synchronized (Singleton.class) {
                    if (instance == null) {            // second check — with lock
                        instance = new Singleton();
                    }
                }
            }
            return instance;
        }

        // Alternative: Initialization-on-demand holder (simpler, equally correct)
        static class HolderSingleton {
            private static class Holder {
                static final HolderSingleton INSTANCE = new HolderSingleton();
            }
            public static HolderSingleton getInstance() { return Holder.INSTANCE; }
        }
    }

    static void demonstrateDoublCheckedLocking() throws InterruptedException {
        System.out.println("--- Double-Checked Locking Singleton ---");
        int threadCount = 8;
        Set<Integer> ids = ConcurrentHashMap.newKeySet();
        Thread[] threads = new Thread[threadCount];

        for (int i = 0; i < threadCount; i++) {
            threads[i] = new Thread(() ->
                ids.add(System.identityHashCode(Singleton.getInstance())));
            threads[i].start();
        }
        for (Thread t : threads) t.join();

        System.out.println("  Unique singleton instances (should be 1): " + ids.size());
        System.out.println("  Identity hashcodes: " + ids + "\n");
    }

    // -------------------------------------------------------------------------
    static void demonstrateAtomicReferences() throws InterruptedException {
        System.out.println("--- AtomicReference CAS ---");

        AtomicReference<String> ref = new AtomicReference<>("initial");

        // CAS: compare and swap — atomic
        boolean success1 = ref.compareAndSet("initial", "updated");
        boolean success2 = ref.compareAndSet("initial", "again");   // fails — already "updated"

        System.out.println("  CAS 1 (initial→updated): " + success1 + " | value: " + ref.get());
        System.out.println("  CAS 2 (initial→again):   " + success2 + " | value: " + ref.get());

        // AtomicStampedReference — solves ABA problem
        AtomicStampedReference<String> stamped = new AtomicStampedReference<>("A", 0);
        int[] stamp = {0};
        String val = stamped.get(stamp);

        stamped.compareAndSet("A", "B", stamp[0], stamp[0] + 1);
        stamped.compareAndSet("B", "A", stamp[0] + 1, stamp[0] + 2);
        boolean abaVictim = stamped.compareAndSet("A", "C", stamp[0], stamp[0] + 1);
        // stamp is now 2, expected stamp[0]=0 → FAILS (correctly detects ABA)
        System.out.println("  ABA detected: " + !abaVictim + "\n");
    }

    // -------------------------------------------------------------------------
    static final ThreadLocal<String> userContext = ThreadLocal.withInitial(() -> "anonymous");

    static void demonstrateThreadLocal() throws InterruptedException {
        System.out.println("--- ThreadLocal ---");
        ExecutorService pool = java.util.concurrent.Executors.newFixedThreadPool(3);

        for (int i = 1; i <= 5; i++) {
            final String user = "user-" + i;
            pool.execute(() -> {
                userContext.set(user);               // each thread has its own copy
                try {
                    Thread.sleep((long)(Math.random() * 30));
                    System.out.println("  Thread " + Thread.currentThread().getName()
                        + " sees context: " + userContext.get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    userContext.remove();            // CRITICAL: prevent leaks in thread pools
                }
            });
        }
        pool.shutdown();
        pool.awaitTermination(2, TimeUnit.SECONDS);
        System.out.println();
    }

    // -------------------------------------------------------------------------
    // Java Reference Types — affect GC behavior
    static void demonstrateReferenceTypes() {
        System.out.println("--- Reference Types ---");

        // Strong reference — won't be GC'd while referenced
        String strong = new String("strong");
        System.out.println("  Strong: " + strong);

        // Soft reference — cleared when JVM needs memory
        SoftReference<byte[]> soft = new SoftReference<>(new byte[1024]);
        System.out.println("  Soft (before GC):  " + (soft.get() != null ? "alive" : "cleared"));

        // Weak reference — cleared on next GC
        WeakReference<Object> weak = new WeakReference<>(new Object());
        System.gc();
        System.out.println("  Weak (after GC):   " + (weak.get() != null ? "alive" : "cleared"));

        // Phantom reference — used for cleanup actions
        ReferenceQueue<Object> queue = new ReferenceQueue<>();
        PhantomReference<Object> phantom = new PhantomReference<>(new Object(), queue);
        System.gc();
        System.out.println("  Phantom.get():     " + phantom.get() + " (always null)");

        System.out.println("\n  Use cases:");
        System.out.println("  SoftRef  → caches (memory-sensitive)");
        System.out.println("  WeakRef  → canonicalized maps (WeakHashMap), listener deregistration");
        System.out.println("  Phantom  → pre-mortem cleanup without finalize()\n");
    }

    // -------------------------------------------------------------------------
    static void demonstrateGCPressure() {
        System.out.println("--- GC Pressure Demo ---");
        Runtime rt = Runtime.getRuntime();

        System.out.printf("  Heap: used=%.0fMB max=%.0fMB%n",
            (rt.totalMemory() - rt.freeMemory()) / 1e6, rt.maxMemory() / 1e6);

        // Allocate many short-lived objects (trigger minor GC)
        List<byte[]> list = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            list.add(new byte[100_000]); // 100KB each
            if (i % 20 == 0) list.clear(); // allow GC of earlier batches
        }

        System.gc();
        System.out.printf("  After GC: used=%.0fMB%n",
            (rt.totalMemory() - rt.freeMemory()) / 1e6);

        System.out.println("\n  WeakHashMap — keys are weak references (useful for caches):");
        WeakHashMap<String, String> weakMap = new WeakHashMap<>();
        String key1 = new String("key1");
        weakMap.put(key1, "value1");
        weakMap.put("key2", "value2");  // interned — won't be GC'd
        System.out.println("  Before GC: size=" + weakMap.size());
        key1 = null; // remove strong reference
        System.gc();
        Thread.yield();
        System.out.println("  After GC + null key1: size=" + weakMap.size()
            + " (key1 may be removed)\n");
    }
}
