// =============================================================================
// Chapter 01 - Challenge #3: JIT Warm-up Demonstration
// Measure time difference between cold vs warm method execution
// =============================================================================
// Run: javac JITWarmup.java && java JITWarmup
// =============================================================================

public class JITWarmup {

    // A simple "hot" method the JIT will eagerly compile
    static long compute(long n) {
        long result = 0;
        for (long i = 0; i < n; i++) {
            result += i;
        }
        return result;
    }

    public static void main(String[] args) {
        System.out.println("=== JIT Warm-up Demo ===\n");
        System.out.println("Calling compute() 10,000 times.");
        System.out.println("Watch how the per-call time drops as JIT kicks in.\n");

        int iterations = 10_000;
        long[] times = new long[iterations];

        for (int i = 0; i < iterations; i++) {
            long start = System.nanoTime();
            compute(1000);
            long end = System.nanoTime();
            times[i] = end - start;
        }

        // Print timing for first 5 calls (cold — interpreted)
        System.out.println("First 5 calls (cold / interpreted):");
        for (int i = 0; i < 5; i++) {
            System.out.printf("  Call %d: %,d ns%n", i + 1, times[i]);
        }

        // Print timing for calls around warm period
        System.out.println("\nCalls 100-104 (warming up):");
        for (int i = 99; i < 104; i++) {
            System.out.printf("  Call %d: %,d ns%n", i + 1, times[i]);
        }

        // Print timing for last 5 calls (hot — JIT compiled)
        System.out.println("\nLast 5 calls (hot / JIT compiled):");
        for (int i = iterations - 5; i < iterations; i++) {
            System.out.printf("  Call %d: %,d ns%n", i + 1, times[i]);
        }

        // Average first 100 vs last 100
        long firstAvg = average(times, 0, 100);
        long lastAvg  = average(times, iterations - 100, iterations);
        System.out.printf(
            "%nAverage (first 100 calls): %,d ns%n", firstAvg);
        System.out.printf(
            "Average (last 100 calls):  %,d ns%n", lastAvg);
        System.out.printf(
            "Speedup factor: %.1fx%n%n", (double) firstAvg / lastAvg);

        System.out.println("Why? The JVM's JIT compiler detected the hot method");
        System.out.println("and compiled it to optimized native machine code.");
    }

    static long average(long[] arr, int from, int to) {
        long sum = 0;
        for (int i = from; i < to; i++) sum += arr[i];
        return sum / (to - from);
    }
}
