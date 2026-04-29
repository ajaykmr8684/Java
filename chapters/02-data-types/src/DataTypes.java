// =============================================================================
// Chapter 02 - Data Types, Variables & Operators
// =============================================================================
// Run: javac DataTypes.java && java DataTypes
// =============================================================================

import java.math.BigDecimal;

public class DataTypes {

    // Static fields get default values
    static int staticCounter;          // default: 0
    static String staticName;          // default: null
    static boolean staticFlag;         // default: false

    public static void main(String[] args) {
        System.out.println("=== Chapter 02: Data Types & Operators ===\n");

        demonstratePrimitives();
        demonstrateAutoboxingTrap();
        demonstrateTypeCasting();
        demonstrateBitwiseOps();
        demonstrateStringConcatTrap();
        demonstrateBigDecimal();
        runChallenges();
    }

    // -------------------------------------------------------------------------
    // All 8 primitive types
    // -------------------------------------------------------------------------
    static void demonstratePrimitives() {
        System.out.println("--- Primitive Types ---");

        byte  b  = 127;                 // max byte
        short s  = 32_767;              // underscores in literals (Java 7+) — readability
        int   i  = 2_147_483_647;       // Integer.MAX_VALUE
        long  l  = 9_223_372_036_854_775_807L; // must suffix with L
        float f  = 3.14f;              // must suffix with f
        double d = 3.141592653589793;  // default for floating-point literals
        char  c  = 'A';                // 16-bit Unicode; 'A' == 65
        boolean flag = true;

        System.out.printf("byte: %d, short: %d, int: %d%n", b, s, i);
        System.out.printf("long: %d%n", l);
        System.out.printf("float: %.2f, double: %.15f%n", f, d);
        System.out.printf("char: %c (value: %d), boolean: %b%n%n", c, (int) c, flag);

        // Default values for class fields
        System.out.println("Default field values:");
        System.out.println("  static int:     " + staticCounter);
        System.out.println("  static String:  " + staticName);
        System.out.println("  static boolean: " + staticFlag + "\n");

        // Local variables MUST be initialized
        // int uninitialized;
        // System.out.println(uninitialized); // COMPILE ERROR: variable might not have been initialized
    }

    // -------------------------------------------------------------------------
    // The Integer cache trap — critical interview topic
    // -------------------------------------------------------------------------
    static void demonstrateAutoboxingTrap() {
        System.out.println("--- Autoboxing & Integer Cache Trap ---");

        Integer a = 127;
        Integer b = 127;
        System.out.println("127 == 127 (cached): " + (a == b));        // true
        System.out.println("127.equals(127):      " + a.equals(b));    // true

        Integer c = 128;
        Integer d = 128;
        System.out.println("128 == 128 (not cached): " + (c == d));    // false!
        System.out.println("128.equals(128):          " + c.equals(d)); // true

        // NullPointerException danger from unboxing null
        Integer nullInt = null;
        try {
            int unboxed = nullInt; // unboxing null → NullPointerException
        } catch (NullPointerException e) {
            System.out.println("Unboxing null throws: NullPointerException");
        }
        System.out.println();
    }

    // -------------------------------------------------------------------------
    // Type casting — widening (safe) vs narrowing (lossy)
    // -------------------------------------------------------------------------
    static void demonstrateTypeCasting() {
        System.out.println("--- Type Casting ---");

        // Widening — implicit, safe
        int intVal = 42;
        long longVal = intVal;       // int → long (automatic)
        double doubleVal = intVal;   // int → double (automatic)
        System.out.printf("int %d → long %d → double %.1f (widening, safe)%n",
                intVal, longVal, doubleVal);

        // Narrowing — explicit, possible data loss
        double pi = 3.99;
        int truncated = (int) pi;   // truncates, does NOT round
        System.out.printf("double %.2f → int %d (narrowing, truncated NOT rounded)%n",
                pi, truncated);

        // Numeric promotion: byte + byte → int
        byte b1 = 100;
        byte b2 = 100;
        // byte sum = b1 + b2;  // COMPILE ERROR: int cannot be narrowed to byte
        byte sum = (byte) (b1 + b2);  // 200 overflows byte (max 127) → -56
        System.out.printf("byte 100 + byte 100 = byte %d (overflow!)%n%n", sum);

        // char arithmetic
        char ch = 'A';
        System.out.printf("'A' + 1 = %d (numeric promotion to int)%n", ch + 1);
        System.out.printf("(char)('A' + 1) = %c%n%n", (char)(ch + 1));
    }

    // -------------------------------------------------------------------------
    // Bitwise and shift operators
    // -------------------------------------------------------------------------
    static void demonstrateBitwiseOps() {
        System.out.println("--- Bitwise Operations ---");

        int a = 0b0101_1100; // 92
        int b = 0b0011_1111; // 63

        System.out.printf("a = %s (%d)%n", toBinary(a), a);
        System.out.printf("b = %s (%d)%n", toBinary(b), b);
        System.out.printf("a & b  = %s (%d)  — AND%n",  toBinary(a & b),  a & b);
        System.out.printf("a | b  = %s (%d)  — OR%n",   toBinary(a | b),  a | b);
        System.out.printf("a ^ b  = %s (%d)  — XOR%n",  toBinary(a ^ b),  a ^ b);
        System.out.printf("a << 1 = %s (%d)  — left shift (×2)%n",  toBinary(a << 1),  a << 1);
        System.out.printf("a >> 1 = %s (%d)  — right shift (÷2)%n", toBinary(a >> 1),  a >> 1);

        // Check if power of two (Challenge #5)
        System.out.println("\nPower-of-two check (n & (n-1) == 0):");
        for (int n : new int[]{1, 2, 3, 4, 5, 8, 16, 17}) {
            System.out.printf("  %2d is power of 2? %b%n", n, isPowerOfTwo(n));
        }
        System.out.println();
    }

    // -------------------------------------------------------------------------
    // String concatenation with + — a classic gotcha
    // -------------------------------------------------------------------------
    static void demonstrateStringConcatTrap() {
        System.out.println("--- String Concatenation Trap ---");

        int a = 1, b = 2;
        System.out.println("1 + 2 + \"3\" = "   + (1 + 2 + "3"));   // "33"
        System.out.println("\"1\" + 2 + 3 = "   + ("1" + 2 + 3));   // "123"
        System.out.println("\"\" + 1 + 2 = "    + ("" + 1 + 2));    // "12"
        System.out.println("(a + b) = "         + (a + b));          // 3
        System.out.println();
    }

    // -------------------------------------------------------------------------
    // CHALLENGE #6: BigDecimal for accurate monetary math
    // -------------------------------------------------------------------------
    static void demonstrateBigDecimal() {
        System.out.println("--- Floating Point vs BigDecimal (Money!) ---");

        // Floating point: NEVER use for money
        double price = 0.1 + 0.2;
        System.out.println("0.1 + 0.2 (double): " + price);  // 0.30000000000000004 !!

        // BigDecimal: exact decimal arithmetic
        BigDecimal bdPrice = new BigDecimal("0.1").add(new BigDecimal("0.2"));
        System.out.println("0.1 + 0.2 (BigDecimal): " + bdPrice); // 0.3

        // BigDecimal from double is still imprecise — use String constructor!
        BigDecimal bad  = new BigDecimal(0.1);  // imprecise — inherits float error
        BigDecimal good = new BigDecimal("0.1"); // precise
        System.out.println("BigDecimal(0.1 double): " + bad);
        System.out.println("BigDecimal(\"0.1\" String): " + good + "\n");
    }

    // =========================================================================
    // CHALLENGES
    // =========================================================================

    static void runChallenges() {
        System.out.println("=== Challenges ===\n");

        // CHALLENGE #2: Swap using XOR (no temp variable)
        System.out.println("Challenge #2: XOR swap");
        int x = 42, y = 99;
        System.out.printf("Before: x=%d, y=%d%n", x, y);
        x = x ^ y;
        y = x ^ y;  // (x^y)^y = x
        x = x ^ y;  // (x^y)^x = y
        System.out.printf("After:  x=%d, y=%d%n%n", x, y);

        // CHALLENGE #3: Decimal to binary using bit manipulation
        System.out.println("Challenge #3: Decimal to binary");
        int n = 42;
        System.out.printf("%d in binary: %s (manual) vs %s (Integer.toBinaryString)%n%n",
                n, toBinary(n), Integer.toBinaryString(n));

        // CHALLENGE #4: Detect integer overflow
        System.out.println("Challenge #4: Detect integer overflow");
        int max = Integer.MAX_VALUE;
        System.out.printf("MAX_VALUE = %d%n", max);
        System.out.printf("MAX_VALUE + 1 = %d (overflow!)%n", max + 1);
        System.out.printf("willOverflow(MAX_VALUE, 1) = %b%n%n", willOverflow(max, 1));
    }

    // -------------------------------------------------------------------------
    // Helper: convert int to 8-bit binary string
    // -------------------------------------------------------------------------
    static String toBinary(int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 7; i >= 0; i--) {
            sb.append((n >> i) & 1);
        }
        return sb.toString();
    }

    // Challenge #5: Power of two check
    static boolean isPowerOfTwo(int n) {
        return n > 0 && (n & (n - 1)) == 0;
    }

    // Challenge #4: Detect addition overflow before it happens
    static boolean willOverflow(int a, int b) {
        // Safe check from Hacker's Delight / Java source
        return ((b > 0 && a > Integer.MAX_VALUE - b)
             || (b < 0 && a < Integer.MIN_VALUE - b));
    }
}
