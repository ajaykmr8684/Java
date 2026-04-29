// =============================================================================
// Chapter 03 - Control Flow: if/else, switch, loops, break/continue
// =============================================================================
// Run: javac ControlFlow.java && java ControlFlow
// =============================================================================

public class ControlFlow {

    public static void main(String[] args) {
        System.out.println("=== Chapter 03: Control Flow ===\n");

        demonstrateIfElse();
        demonstrateSwitchFallthrough();
        demonstrateSwitchExpression();
        demonstrateLoops();
        demonstrateLabeledBreak();
        runChallenges();
    }

    // -------------------------------------------------------------------------
    // if / else if / else
    // -------------------------------------------------------------------------
    static void demonstrateIfElse() {
        System.out.println("--- if / else if / else ---");
        int[] scores = {95, 82, 70, 55, 100};
        for (int score : scores) {
            String grade;
            if (score >= 90)      grade = "A";
            else if (score >= 80) grade = "B";
            else if (score >= 70) grade = "C";
            else if (score >= 60) grade = "D";
            else                  grade = "F";
            System.out.printf("Score %3d → %s%n", score, grade);
        }
        System.out.println();
    }

    // -------------------------------------------------------------------------
    // switch — fall-through demo
    // -------------------------------------------------------------------------
    static void demonstrateSwitchFallthrough() {
        System.out.println("--- switch Fall-Through ---");
        for (int day = 1; day <= 7; day++) {
            String type;
            switch (day) {
                case 1:
                case 2:
                case 3:
                case 4:
                case 5:
                    type = "Weekday";
                    break;
                case 6:
                case 7:
                    type = "Weekend";
                    break;
                default:
                    type = "Unknown";
                    break;
            }
            System.out.printf("Day %d: %s%n", day, type);
        }
        System.out.println();

        // Fall-through BUG example — intentional to illustrate
        System.out.println("Fall-through bug demo (missing break in case 1):");
        int val = 1;
        switch (val) {
            case 1:
                System.out.println("  case 1 executed");
                // ← missing break: falls through!
            case 2:
                System.out.println("  case 2 executed (fall-through from case 1!)");
                break;
            case 3:
                System.out.println("  case 3 executed");
                break;
        }
        System.out.println();
    }

    // -------------------------------------------------------------------------
    // switch expression (Java 14+ syntax — arrow, no fall-through, returns value)
    // -------------------------------------------------------------------------
    static void demonstrateSwitchExpression() {
        System.out.println("--- switch Expression (Java 14+) ---");
        int[] days = {1, 3, 6, 7};
        for (int day : days) {
            // Arrow syntax: no fall-through, no break needed
            String type = switch (day) {
                case 1, 2, 3, 4, 5 -> "Weekday";
                case 6, 7          -> "Weekend";
                default            -> "Unknown";
            };
            System.out.printf("Day %d: %s%n", day, type);
        }

        // switch expression with blocks and yield
        int score = 85;
        String verdict = switch (score / 10) {
            case 10, 9 -> "Excellent";
            case 8 -> {
                String msg = "Good job";
                yield msg + " (B grade)";   // yield returns from block
            }
            case 7 -> "Average";
            default -> "Needs improvement";
        };
        System.out.println("Score " + score + " verdict: " + verdict + "\n");
    }

    // -------------------------------------------------------------------------
    // Loops: for, while, do-while, for-each
    // -------------------------------------------------------------------------
    static void demonstrateLoops() {
        System.out.println("--- Loops ---");

        // Classic for
        System.out.print("for (0-4): ");
        for (int i = 0; i < 5; i++) System.out.print(i + " ");
        System.out.println();

        // while
        System.out.print("while (powers of 2 < 100): ");
        int n = 1;
        while (n < 100) { System.out.print(n + " "); n *= 2; }
        System.out.println();

        // do-while — always runs at least once
        System.out.print("do-while (countdown): ");
        int count = 3;
        do {
            System.out.print(count + " ");
            count--;
        } while (count > 0);
        System.out.println();

        // for-each — no index, clean syntax
        int[] arr = {10, 20, 30, 40};
        System.out.print("for-each: ");
        for (int x : arr) System.out.print(x + " ");
        System.out.println();

        // continue example
        System.out.print("Evens only (continue): ");
        for (int i = 0; i < 10; i++) {
            if (i % 2 != 0) continue;  // skip odd numbers
            System.out.print(i + " ");
        }
        System.out.println("\n");
    }

    // -------------------------------------------------------------------------
    // Labeled break — exiting nested loops
    // -------------------------------------------------------------------------
    static void demonstrateLabeledBreak() {
        System.out.println("--- Labeled break (exit outer loop) ---");
        System.out.println("Searching 5x5 matrix for value '13':");

        int target = 13;
        boolean found = false;
        int foundRow = -1, foundCol = -1;

        search:                              // label for the outer loop
        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 5; col++) {
                int value = row * 5 + col;   // synthetic matrix values: 0..24
                if (value == target) {
                    found = true;
                    foundRow = row;
                    foundCol = col;
                    break search;            // exits BOTH loops
                }
            }
        }

        if (found) System.out.printf("Found %d at row=%d, col=%d%n%n", target, foundRow, foundCol);
        else       System.out.println("Not found.\n");
    }

    // =========================================================================
    // CHALLENGES
    // =========================================================================
    static void runChallenges() {
        System.out.println("=== Challenges ===\n");

        // CHALLENGE #1: Pyramid pattern
        System.out.println("Challenge #1: Pyramid (n=5)");
        printPyramid(5);

        // CHALLENGE #2: FizzBuzz
        System.out.println("\nChallenge #2: FizzBuzz (1-20)");
        fizzBuzz(20);

        // CHALLENGE #3: Sieve of Eratosthenes
        System.out.println("\nChallenge #3: Primes up to 50 (Sieve of Eratosthenes)");
        sieve(50);
    }

    // Challenge #1
    static void printPyramid(int rows) {
        for (int i = 1; i <= rows; i++) {
            // Print spaces
            for (int j = i; j < rows; j++) System.out.print(" ");
            // Print stars
            for (int j = 1; j <= 2 * i - 1; j++) System.out.print("*");
            System.out.println();
        }
    }

    // Challenge #2
    static void fizzBuzz(int n) {
        for (int i = 1; i <= n; i++) {
            if      (i % 15 == 0) System.out.print("FizzBuzz ");
            else if (i % 3  == 0) System.out.print("Fizz ");
            else if (i % 5  == 0) System.out.print("Buzz ");
            else                  System.out.print(i + " ");
        }
        System.out.println();
    }

    // Challenge #3: Sieve of Eratosthenes — O(n log log n)
    static void sieve(int n) {
        boolean[] isComposite = new boolean[n + 1]; // all false = all prime initially
        isComposite[0] = isComposite[1] = true;     // 0 and 1 are not prime

        for (int i = 2; i * i <= n; i++) {
            if (!isComposite[i]) {
                // Mark all multiples of i as composite
                for (int j = i * i; j <= n; j += i) {
                    isComposite[j] = true;
                }
            }
        }

        System.out.print("Primes: ");
        for (int i = 2; i <= n; i++) {
            if (!isComposite[i]) System.out.print(i + " ");
        }
        System.out.println();
    }
}
