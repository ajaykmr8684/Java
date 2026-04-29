// =============================================================================
// Chapter 01 - Java Fundamentals: Core Concepts in Code
// =============================================================================
// Run: javac Fundamentals.java && java Fundamentals
// =============================================================================

public class Fundamentals {

    // -------------------------------------------------------------------------
    // 1. THE MAIN METHOD — entry point of every Java application
    //    JVM looks for: public static void main(String[] args)
    // -------------------------------------------------------------------------
    public static void main(String[] args) {
        System.out.println("=== Chapter 01: Java Fundamentals ===\n");

        // Print any command-line args passed (Challenge #1)
        System.out.println("--- Command-line Arguments ---");
        if (args.length == 0) {
            System.out.println("(none — run with: java Fundamentals hello world)");
        } else {
            for (int i = 0; i < args.length; i++) {
                System.out.println("args[" + i + "] = " + args[i]);
            }
        }
        System.out.println();

        demonstratePassByValue();
        demonstratePassByValueObjects();
        demonstrateNamingConventions();
        demonstrateSystemProperties();
    }

    // -------------------------------------------------------------------------
    // CHALLENGE #2: Demonstrate pass-by-value for PRIMITIVES
    //
    // Key insight: when you pass a primitive, the method gets a COPY.
    // Changing the copy never affects the original.
    // -------------------------------------------------------------------------
    static void demonstratePassByValue() {
        System.out.println("--- Pass-by-Value: Primitives ---");
        int x = 10;
        System.out.println("Before: x = " + x);
        tryToModifyPrimitive(x);
        System.out.println("After:  x = " + x); // Still 10!
        System.out.println("=> The method got a COPY of x. Original unchanged.\n");
    }

    static void tryToModifyPrimitive(int value) {
        value = 999; // modifies local copy only
    }

    // -------------------------------------------------------------------------
    // CHALLENGE #2 (continued): Pass-by-value for OBJECTS
    //
    // Key insight: you pass a copy of the REFERENCE (address).
    // - Reassigning the reference inside the method → NO effect on caller.
    // - Mutating the object through the reference → VISIBLE to caller.
    // -------------------------------------------------------------------------
    static void demonstratePassByValueObjects() {
        System.out.println("--- Pass-by-Value: Objects (Reference copies) ---");

        // Create a mutable container
        int[] arr = {1, 2, 3};
        System.out.println("Before: arr[0] = " + arr[0]);

        mutateObject(arr);           // mutates through the reference
        System.out.println("After mutate: arr[0] = " + arr[0]); // Changed!

        reassignReference(arr);      // reassigns the local copy of reference
        System.out.println("After reassign: arr[0] = " + arr[0]); // Unchanged!
        System.out.println("=> Mutation is visible. Reassignment is not.\n");
    }

    static void mutateObject(int[] array) {
        array[0] = 999; // mutates the actual object in heap
    }

    static void reassignReference(int[] array) {
        array = new int[]{-1, -2, -3}; // only changes the local copy of the reference
    }

    // -------------------------------------------------------------------------
    // Naming conventions demonstration
    // -------------------------------------------------------------------------
    static void demonstrateNamingConventions() {
        // Class: PascalCase → Fundamentals
        // Method: camelCase → demonstrateNamingConventions
        // Variable: camelCase
        int accountNumber = 12345;

        // Constant: UPPER_SNAKE_CASE (static final)
        final int MAX_RETRIES = 3;

        System.out.println("--- Naming Conventions ---");
        System.out.println("Variable (camelCase): accountNumber = " + accountNumber);
        System.out.println("Constant (UPPER_SNAKE_CASE): MAX_RETRIES = " + MAX_RETRIES);
        System.out.println("Class (PascalCase): Fundamentals");
        System.out.println("Package (lowercase): com.example.bank\n");
    }

    // -------------------------------------------------------------------------
    // CHALLENGE #4: Print system properties
    // -------------------------------------------------------------------------
    static void demonstrateSystemProperties() {
        System.out.println("--- Key System Properties ---");
        System.out.println("java.version     = " + System.getProperty("java.version"));
        System.out.println("java.vendor      = " + System.getProperty("java.vendor"));
        System.out.println("java.home        = " + System.getProperty("java.home"));
        System.out.println("os.name          = " + System.getProperty("os.name"));
        System.out.println("user.dir         = " + System.getProperty("user.dir"));
        System.out.println();
    }
}
