// =============================================================================
// Chapter 07 - Encapsulation, Access Control, Immutability & Records
// =============================================================================
// Run: javac Encapsulation.java && java Encapsulation
// =============================================================================

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;

public class Encapsulation {

    public static void main(String[] args) {
        System.out.println("=== Chapter 07: Encapsulation & Access Control ===\n");

        demonstrateAccessModifiers();
        demonstrateImmutability();
        demonstrateDefensiveCopy();
        demonstrateRecords();
    }

    // -------------------------------------------------------------------------
    static void demonstrateAccessModifiers() {
        System.out.println("--- Access Modifiers ---");
        BankVault vault = new BankVault("FirstBank");
        vault.deposit(1000);              // public method
        System.out.println(vault.summary()); // public method reads private field
        // vault.balance is private — vault.balance would not compile
        System.out.println();
    }

    // -------------------------------------------------------------------------
    static void demonstrateImmutability() {
        System.out.println("--- Immutable Money class (Challenge #1) ---");
        Money price   = new Money(new BigDecimal("19.99"), "USD");
        Money tax     = new Money(new BigDecimal("2.00"),  "USD");
        Money total   = price.add(tax);

        System.out.println("Price: " + price);
        System.out.println("Tax:   " + tax);
        System.out.println("Total: " + total);
        System.out.println("Price unchanged: " + price + "\n");
    }

    // -------------------------------------------------------------------------
    // Challenge #2: Attack on non-defensive class vs defensive class
    // -------------------------------------------------------------------------
    static void demonstrateDefensiveCopy() {
        System.out.println("--- Defensive Copy (Challenge #2) ---");

        // Attack on non-defensive class
        Date start = new Date();
        LeakyDateRange leaky = new LeakyDateRange(start, new Date(start.getTime() + 86400000));
        System.out.println("Leaky start (before attack): " + leaky.getStart());
        start.setTime(0);  // ATTACK: mutate the original date
        System.out.println("Leaky start (after attack):  " + leaky.getStart() + " ← changed!");

        // Safe defensive copy
        Date start2 = new Date();
        SafeDateRange safe = new SafeDateRange(start2, new Date(start2.getTime() + 86400000));
        System.out.println("\nSafe start (before attack): " + safe.getStart());
        start2.setTime(0); // attempt same attack
        System.out.println("Safe start (after attack):  " + safe.getStart() + " ← unchanged!");

        // Also: getter defensive copy
        Date leakedRef = safe.getStart();
        leakedRef.setTime(0); // attack via getter
        System.out.println("Safe start (after getter attack): " + safe.getStart() + " ← still safe!\n");
    }

    // -------------------------------------------------------------------------
    // Challenge #3 & #4: Records
    // -------------------------------------------------------------------------
    static void demonstrateRecords() {
        System.out.println("--- Records (Java 16+) ---");

        // Challenge #3: Employee record
        Employee emp = new Employee(1, "Alice", "Engineering");
        System.out.println(emp);                  // auto-generated toString
        System.out.println("Name: " + emp.name()); // auto-generated accessor (not getName!)
        System.out.println("ID:   " + emp.id());

        // Records have auto equals/hashCode
        Employee emp2 = new Employee(1, "Alice", "Engineering");
        System.out.println("emp.equals(emp2): " + emp.equals(emp2)); // true

        // Challenge #4: Temperature with validation
        try {
            Temperature t = new Temperature(100, "C");
            System.out.println("Created: " + t);

            Temperature invalid = new Temperature(-274, "C"); // below absolute zero
        } catch (IllegalArgumentException e) {
            System.out.println("Validation caught: " + e.getMessage());
        }
        System.out.println();
    }
}

// =============================================================================
// BankVault — access modifier demonstration
// =============================================================================
class BankVault {
    private double balance;          // private — not accessible outside
    String name;                     // package-private — accessible in same package
    protected String region;         // protected — accessible to subclasses
    public static final String CURRENCY = "USD";  // public constant

    public BankVault(String name) {
        this.name = name;
        this.balance = 0;
    }

    public void deposit(double amount) {
        validateAmount(amount);      // calls a private helper
        balance += amount;
    }

    private void validateAmount(double amount) { // private — internal only
        if (amount <= 0) throw new IllegalArgumentException("Amount must be positive");
    }

    public String summary() {
        return String.format("Vault[%s, balance=%.2f %s]", name, balance, CURRENCY);
    }
}

// =============================================================================
// Immutable Money class (Challenge #1)
// =============================================================================
final class Money {
    private final BigDecimal amount;   // private final — immutable
    private final String currency;

    public Money(BigDecimal amount, String currency) {
        if (amount == null || currency == null) throw new IllegalArgumentException("Null not allowed");
        if (amount.compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("Negative money");
        this.amount   = amount;
        this.currency = currency;
    }

    public Money add(Money other) {
        if (!this.currency.equals(other.currency))
            throw new IllegalArgumentException("Currency mismatch");
        return new Money(this.amount.add(other.amount), this.currency); // new object — doesn't mutate
    }

    public Money multiply(BigDecimal factor) {
        return new Money(this.amount.multiply(factor), this.currency);
    }

    public BigDecimal getAmount() { return amount; }
    public String getCurrency()   { return currency; }

    @Override public String toString() { return amount + " " + currency; }
}

// =============================================================================
// Leaky (non-defensive) DateRange (Challenge #2 — attack target)
// =============================================================================
class LeakyDateRange {
    private final Date start;
    private final Date end;

    public LeakyDateRange(Date start, Date end) {
        this.start = start;  // stores caller's reference — UNSAFE
        this.end   = end;
    }

    public Date getStart() { return start; } // returns internal reference — UNSAFE
}

// =============================================================================
// Safe (defensive) DateRange (Challenge #2 — correct version)
// =============================================================================
final class SafeDateRange {
    private final Date start;
    private final Date end;

    public SafeDateRange(Date start, Date end) {
        this.start = new Date(start.getTime()); // defensive copy in
        this.end   = new Date(end.getTime());
    }

    public Date getStart() { return new Date(start.getTime()); } // defensive copy out
    public Date getEnd()   { return new Date(end.getTime()); }
}

// =============================================================================
// Employee record (Challenge #3)
// =============================================================================
record Employee(int id, String name, String department) {
    // Compact constructor for validation (auto-fills fields after block exits)
    Employee {
        if (id <= 0)              throw new IllegalArgumentException("ID must be positive");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name required");
        name = name.trim(); // can modify parameter before it's stored
    }

    // Can add instance methods to records
    public String initials() {
        return Arrays.stream(name.split(" "))
                     .map(s -> String.valueOf(s.charAt(0)))
                     .reduce("", String::concat);
    }
}

// =============================================================================
// Temperature record with range validation (Challenge #4)
// =============================================================================
record Temperature(double value, String unit) {
    private static final double ABSOLUTE_ZERO_C  = -273.15;
    private static final double ABSOLUTE_ZERO_F  = -459.67;
    private static final double ABSOLUTE_ZERO_K  = 0.0;

    Temperature {
        double limit = switch (unit) {
            case "C" -> ABSOLUTE_ZERO_C;
            case "F" -> ABSOLUTE_ZERO_F;
            case "K" -> ABSOLUTE_ZERO_K;
            default  -> throw new IllegalArgumentException("Unknown unit: " + unit);
        };
        if (value < limit)
            throw new IllegalArgumentException(
                "Temperature " + value + unit + " is below absolute zero (" + limit + unit + ")");
    }

    public Temperature toKelvin() {
        return switch (unit) {
            case "K" -> this;
            case "C" -> new Temperature(value + 273.15, "K");
            case "F" -> new Temperature((value - 32) * 5.0 / 9 + 273.15, "K");
            default  -> throw new IllegalStateException();
        };
    }
}
