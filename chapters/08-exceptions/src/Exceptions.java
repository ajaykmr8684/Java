// =============================================================================
// Chapter 08 - Exception Handling
// =============================================================================
// Run: javac Exceptions.java && java Exceptions
// =============================================================================

import java.util.Optional;

public class Exceptions {

    public static void main(String[] args) {
        System.out.println("=== Chapter 08: Exception Handling ===\n");

        demonstrateBasicTryCatch();
        demonstrateFinallyWithReturn();
        demonstrateTryWithResources();
        demonstrateCustomExceptions();
        demonstrateExceptionChaining();
        runChallenges();
    }

    // -------------------------------------------------------------------------
    static void demonstrateBasicTryCatch() {
        System.out.println("--- try / catch / finally ---");

        // Multi-catch: catches both IOException-like or arithmetic in one block
        try {
            int result = divide(10, 0);
        } catch (ArithmeticException | IllegalArgumentException e) {
            System.out.println("Caught: " + e.getClass().getSimpleName() + ": " + e.getMessage());
        } finally {
            System.out.println("finally: always runs");
        }
        System.out.println();
    }

    static int divide(int a, int b) {
        if (b == 0) throw new ArithmeticException("Cannot divide by zero");
        return a / b;
    }

    // -------------------------------------------------------------------------
    // Challenge #2: finally runs even with return
    // -------------------------------------------------------------------------
    static void demonstrateFinallyWithReturn() {
        System.out.println("--- finally runs even after return (Challenge #2) ---");
        String result = methodWithReturn();
        System.out.println("Result: " + result + "\n");
    }

    static String methodWithReturn() {
        try {
            System.out.println("In try block, about to return...");
            return "from try";  // finally STILL runs before this return exits
        } finally {
            System.out.println("In finally block (runs before the try return exits)");
            // If we returned here, it would REPLACE "from try"
            // Avoid returning from finally!
        }
    }

    // -------------------------------------------------------------------------
    // try-with-resources + suppressed exception demo
    // -------------------------------------------------------------------------
    static void demonstrateTryWithResources() {
        System.out.println("--- try-with-resources (Challenge #3) ---");

        // Normal use — resource auto-closed
        System.out.println("Normal resource use:");
        try (FakeResource r = new FakeResource("DB_Connection")) {
            System.out.println("  Using: " + r.name());
        } catch (Exception e) {
            System.out.println("  Error: " + e.getMessage());
        }

        // Suppressed exception: both body AND close() throw
        System.out.println("\nBody AND close() both throw:");
        try (FakeFailingResource r = new FakeFailingResource()) {
            r.doWork(); // throws BodyException
        } catch (Exception primary) {
            System.out.println("  Primary exception: " + primary.getMessage());
            Throwable[] suppressed = primary.getSuppressed();
            System.out.println("  Suppressed exceptions: " + suppressed.length);
            for (Throwable s : suppressed) {
                System.out.println("    └─ " + s.getMessage());
            }
        }
        System.out.println();
    }

    // -------------------------------------------------------------------------
    // Custom checked and unchecked exceptions (Challenge #1)
    // -------------------------------------------------------------------------
    static void demonstrateCustomExceptions() {
        System.out.println("--- Custom Exceptions (Challenge #1) ---");
        BankAccount acc = new BankAccount("Alice", 100.0);

        try {
            acc.withdraw(150.0);  // will throw InsufficientFundsException
        } catch (InsufficientFundsException e) {
            System.out.println("Caught checked exception: " + e.getMessage());
            System.out.printf("Shortfall: %.2f%n%n", e.getShortfall());
        }
    }

    // -------------------------------------------------------------------------
    // Exception chaining — preserves root cause
    // -------------------------------------------------------------------------
    static void demonstrateExceptionChaining() {
        System.out.println("--- Exception Chaining ---");
        try {
            loadConfig("missing_file.xml");
        } catch (ConfigurationException e) {
            System.out.println("High-level error: " + e.getMessage());
            System.out.println("Root cause: " + e.getCause().getClass().getSimpleName()
                               + ": " + e.getCause().getMessage());
        }
        System.out.println();
    }

    static void loadConfig(String filename) throws ConfigurationException {
        try {
            // Simulate an IO failure
            throw new java.io.IOException("File not found: " + filename);
        } catch (java.io.IOException e) {
            // Wrap with higher-level exception, preserve original cause
            throw new ConfigurationException("Failed to load configuration", e);
        }
    }

    // =========================================================================
    // CHALLENGES
    // =========================================================================
    static void runChallenges() {
        System.out.println("=== Challenges ===\n");

        // Challenge #4: Retry mechanism
        System.out.println("Challenge #4: Retry 3 times on failure");
        try {
            String result = withRetry(3, () -> flakyOperation());
            System.out.println("Success: " + result);
        } catch (Exception e) {
            System.out.println("All retries failed: " + e.getMessage());
        }

        // Challenge #5: Safe parseInt with Optional
        System.out.println("\nChallenge #5: Safe parseInt with Optional");
        String[] inputs = {"42", "abc", null, "  99  "};
        for (String s : inputs) {
            Optional<Integer> result = safeParseInt(s);
            System.out.printf("  safeParseInt(%s) = %s%n", s, result);
        }
    }

    // Challenge #4
    static int retryCount = 0;
    static String flakyOperation() {
        retryCount++;
        if (retryCount < 3) throw new RuntimeException("Transient failure (attempt " + retryCount + ")");
        return "Success on attempt " + retryCount;
    }

    @FunctionalInterface interface ThrowingSupplier<T> { T get() throws Exception; }

    static <T> T withRetry(int maxAttempts, ThrowingSupplier<T> operation) throws Exception {
        Exception lastException = null;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                return operation.get();
            } catch (Exception e) {
                System.out.println("  Attempt " + attempt + " failed: " + e.getMessage());
                lastException = e;
            }
        }
        throw new RuntimeException("All " + maxAttempts + " attempts failed", lastException);
    }

    // Challenge #5
    static Optional<Integer> safeParseInt(String s) {
        if (s == null) return Optional.empty();
        try {
            return Optional.of(Integer.parseInt(s.trim()));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
}

// =============================================================================
// Custom Exceptions
// =============================================================================

// Checked exception — callers must handle or declare
class InsufficientFundsException extends Exception {
    private final double shortfall;

    public InsufficientFundsException(double shortfall) {
        super(String.format("Insufficient funds — short by %.2f", shortfall));
        this.shortfall = shortfall;
    }

    public double getShortfall() { return shortfall; }
}

// Unchecked exception — programming error or system state failure
class ConfigurationException extends RuntimeException {
    public ConfigurationException(String message, Throwable cause) {
        super(message, cause);
    }
}

// =============================================================================
// BankAccount for challenge #1
// =============================================================================
class BankAccount {
    private final String owner;
    private double balance;

    public BankAccount(String owner, double balance) {
        this.owner   = owner;
        this.balance = balance;
    }

    public void withdraw(double amount) throws InsufficientFundsException {
        if (amount <= 0)         throw new IllegalArgumentException("Amount must be positive");
        if (amount > balance)    throw new InsufficientFundsException(amount - balance);
        balance -= amount;
    }

    public double getBalance() { return balance; }
}

// =============================================================================
// Fake AutoCloseable resources for try-with-resources demo
// =============================================================================
class FakeResource implements AutoCloseable {
    private final String resourceName;

    FakeResource(String name) {
        this.resourceName = name;
        System.out.println("  Opened: " + name);
    }

    public String name() { return resourceName; }

    @Override
    public void close() {
        System.out.println("  Closed: " + resourceName + " (auto via try-with-resources)");
    }
}

class FakeFailingResource implements AutoCloseable {
    @Override public void close() throws Exception {
        throw new Exception("CloseException (from close())");
    }

    public void doWork() throws Exception {
        throw new Exception("BodyException (from body)");
    }
}
