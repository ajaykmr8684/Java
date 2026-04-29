// =============================================================================
// Chapter 23 - JVM Internals
// =============================================================================
// Run: javac JVMInternals.java && java JVMInternals
// Extra flags for insight:
//   java -verbose:class -XX:+PrintCompilation JVMInternals
//   java -Xlog:gc* JVMInternals
// =============================================================================

import java.lang.management.*;
import java.util.*;
import java.util.concurrent.atomic.*;

public class JVMInternals {

    public static void main(String[] args) throws Exception {
        System.out.println("=== Chapter 23: JVM Internals ===\n");

        demonstrateClassLoading();
        demonstrateHeapInfo();
        demonstrateJITWarmup();
        demonstrateObjectLayout();
        demonstrateStackOverflow();
        demonstrateGCBehavior();
        demonstrateThreadMXBean();
        demonstrateRuntimeInfo();
    }

    // -------------------------------------------------------------------------
    static void demonstrateClassLoading() {
        System.out.println("--- ClassLoader Hierarchy ---");

        ClassLoader appCL      = JVMInternals.class.getClassLoader();
        ClassLoader platformCL = appCL.getParent();
        ClassLoader bootCL     = platformCL.getParent();  // null = Bootstrap (native)

        System.out.println("  JVMInternals ClassLoader: " + appCL);
        System.out.println("  Parent (Platform):        " + platformCL);
        System.out.println("  Parent.parent (Bootstrap):" + bootCL + " (null = native bootstrap)");

        // String's class is loaded by bootstrap
        System.out.println("  String's ClassLoader:     " + String.class.getClassLoader()
            + " (null = bootstrap)");

        // Class.forName — dynamic loading
        try {
            Class<?> arrayListClass = Class.forName("java.util.ArrayList");
            System.out.println("  Dynamically loaded: " + arrayListClass.getSimpleName());
        } catch (ClassNotFoundException e) {
            System.out.println("  Class not found: " + e.getMessage());
        }
        System.out.println();
    }

    // -------------------------------------------------------------------------
    static void demonstrateHeapInfo() {
        System.out.println("--- Heap & Memory Info ---");
        Runtime rt = Runtime.getRuntime();
        System.out.printf("  Max heap (-Xmx):   %,d MB%n", rt.maxMemory() / (1024*1024));
        System.out.printf("  Total heap:        %,d MB%n", rt.totalMemory() / (1024*1024));
        System.out.printf("  Free heap:         %,d MB%n", rt.freeMemory() / (1024*1024));
        System.out.printf("  Used heap:         %,d MB%n",
            (rt.totalMemory() - rt.freeMemory()) / (1024*1024));
        System.out.printf("  CPU cores:         %d%n", rt.availableProcessors());

        // Memory pools (Eden, Survivor, Old, Metaspace)
        System.out.println("  Memory pools:");
        ManagementFactory.getMemoryPoolMXBeans().forEach(pool ->
            System.out.printf("    %-30s type=%-10s used=%,dKB%n",
                pool.getName(), pool.getType(),
                pool.getUsage().getUsed() / 1024));
        System.out.println();
    }

    // -------------------------------------------------------------------------
    // JIT warm-up: first calls are interpreted; after ~1500-10000, JIT kicks in
    static void demonstrateJITWarmup() {
        System.out.println("--- JIT Warm-up Effect ---");

        int ITERATIONS = 50_000;
        long[] times = new long[ITERATIONS];

        for (int i = 0; i < ITERATIONS; i++) {
            long start = System.nanoTime();
            hotMethod(i);
            times[i] = System.nanoTime() - start;
        }

        // Compare first 100 vs last 100
        double earlyAvg  = average(times, 0, 100);
        double warmAvg   = average(times, ITERATIONS - 100, ITERATIONS);
        System.out.printf("  First 100 calls avg:  %.0f ns%n", earlyAvg);
        System.out.printf("  Last  100 calls avg:  %.0f ns (JIT optimized)%n", warmAvg);
        System.out.printf("  Speedup:              %.1fx%n",
            earlyAvg > 0 ? earlyAvg / warmAvg : 1.0);
        System.out.println("  (Speedup most visible with -XX:-TieredCompilation)\n");
    }

    static volatile long sink; // prevent dead code elimination
    static long hotMethod(int n) {
        long result = 0;
        for (int i = 0; i < 100; i++) result += n * i;
        sink = result;
        return result;
    }

    static double average(long[] arr, int from, int to) {
        long sum = 0;
        for (int i = from; i < to; i++) sum += arr[i];
        return (double) sum / (to - from);
    }

    // -------------------------------------------------------------------------
    static void demonstrateObjectLayout() {
        System.out.println("--- Object Size Estimation ---");

        // Java object overhead: 16 bytes header on 64-bit JVM
        // (8-byte mark word + 8-byte klass pointer, or 4 bytes with compressed oops)
        System.out.println("  Estimated overhead:");
        System.out.println("    Object header:  ~16 bytes (mark word + klass ptr)");
        System.out.println("    int field:       4 bytes");
        System.out.println("    long field:      8 bytes");
        System.out.println("    reference field: 4 bytes (with compressed oops) or 8 bytes");
        System.out.println("    Array header:   ~16 bytes + 4 bytes (length) + element data");

        // Demonstrate string interning
        System.out.println("  String interning:");
        String a = "hello";
        String b = "hello";
        String c = new String("hello");
        String d = c.intern();
        System.out.println("    \"hello\" == \"hello\":           " + (a == b) + " (same pool literal)");
        System.out.println("    \"hello\" == new String(..):    " + (a == c) + " (heap object)");
        System.out.println("    \"hello\" == new String().intern: " + (a == d) + " (interned = pool)");
        System.out.println();
    }

    // -------------------------------------------------------------------------
    static void demonstrateStackOverflow() {
        System.out.println("--- Stack Overflow & Recursion Depth ---");
        AtomicInteger depth = new AtomicInteger(0);
        try {
            recurse(depth);
        } catch (StackOverflowError e) {
            System.out.println("  StackOverflowError at depth: " + depth.get());
            System.out.println("  (Increase with -Xss4m for deeper recursion)");
        }
        System.out.println();
    }

    static void recurse(AtomicInteger depth) {
        depth.incrementAndGet();
        recurse(depth);
    }

    // -------------------------------------------------------------------------
    static void demonstrateGCBehavior() {
        System.out.println("--- GC Statistics via MXBean ---");

        List<GarbageCollectorMXBean> gcBeans = ManagementFactory.getGarbageCollectorMXBeans();
        System.out.println("  GC collectors:");
        gcBeans.forEach(gc -> System.out.printf("    %-30s collections=%d time=%dms%n",
            gc.getName(), gc.getCollectionCount(), gc.getCollectionTime()));

        // Force some allocation and GC
        System.out.println("  Creating garbage...");
        for (int i = 0; i < 100; i++) {
            byte[] trash = new byte[100_000];
            Arrays.fill(trash, (byte)i);
        }
        System.gc();

        System.out.println("  After GC:");
        gcBeans = ManagementFactory.getGarbageCollectorMXBeans();
        gcBeans.forEach(gc -> System.out.printf("    %-30s collections=%d time=%dms%n",
            gc.getName(), gc.getCollectionCount(), gc.getCollectionTime()));
        System.out.println();
    }

    // -------------------------------------------------------------------------
    static void demonstrateThreadMXBean() throws Exception {
        System.out.println("--- ThreadMXBean: Thread Diagnostics ---");
        ThreadMXBean threadMX = ManagementFactory.getThreadMXBean();

        System.out.println("  Live threads:    " + threadMX.getThreadCount());
        System.out.println("  Daemon threads:  " + threadMX.getDaemonThreadCount());
        System.out.println("  Peak threads:    " + threadMX.getPeakThreadCount());

        // Detect deadlocks (none here — would return null)
        long[] deadlocked = threadMX.findDeadlockedThreads();
        System.out.println("  Deadlocked threads: " + (deadlocked == null ? "none" : deadlocked.length));

        // CPU time per thread (if supported)
        if (threadMX.isThreadCpuTimeSupported()) {
            threadMX.setThreadCpuTimeEnabled(true);
            long cpuNs = threadMX.getCurrentThreadCpuTime();
            System.out.printf("  Current thread CPU: %,d ns (%.2f ms)%n", cpuNs, cpuNs/1e6);
        }
        System.out.println();
    }

    // -------------------------------------------------------------------------
    static void demonstrateRuntimeInfo() {
        System.out.println("--- JVM Runtime Info ---");
        RuntimeMXBean runtimeMX = ManagementFactory.getRuntimeMXBean();
        OperatingSystemMXBean osMX = ManagementFactory.getOperatingSystemMXBean();
        CompilationMXBean compMX = ManagementFactory.getCompilationMXBean();

        System.out.println("  JVM name:    " + runtimeMX.getVmName());
        System.out.println("  JVM version: " + runtimeMX.getVmVersion());
        System.out.println("  Uptime:      " + runtimeMX.getUptime() + " ms");
        System.out.println("  OS:          " + osMX.getName() + " " + osMX.getVersion());
        System.out.println("  OS arch:     " + osMX.getArch());
        if (compMX != null) {
            System.out.println("  JIT compiler:" + compMX.getName());
        }

        System.out.println("\n  Key JVM flags (current process):");
        runtimeMX.getInputArguments().stream()
            .filter(a -> a.startsWith("-X") || a.startsWith("-D") || a.startsWith("-XX"))
            .limit(10)
            .forEach(a -> System.out.println("    " + a));

        System.out.println("\n  Java system properties (sample):");
        System.out.println("    java.version: " + System.getProperty("java.version"));
        System.out.println("    java.vendor:  " + System.getProperty("java.vendor"));
        System.out.println("    os.name:      " + System.getProperty("os.name"));
        System.out.println("    user.dir:     " + System.getProperty("user.dir"));
    }
}
