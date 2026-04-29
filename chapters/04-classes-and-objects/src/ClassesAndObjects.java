// =============================================================================
// Chapter 04 - OOP: Classes & Objects
// =============================================================================
// Run: javac ClassesAndObjects.java && java ClassesAndObjects
// =============================================================================

import java.util.*;

public class ClassesAndObjects {

    public static void main(String[] args) {
        System.out.println("=== Chapter 04: Classes & Objects ===\n");

        demonstrateClassAnatomy();
        demonstrateEqualsHashCode();
        demonstrateStaticTrap();
        runChallenges();
    }

    // -------------------------------------------------------------------------
    static void demonstrateClassAnatomy() {
        System.out.println("--- Class Anatomy & Constructors ---");

        // Static initializer already ran when class loaded
        System.out.println("BankAccount.count before creating any: " + BankAccount.getAccountCount());

        BankAccount a1 = new BankAccount("Alice");           // constructor 1
        BankAccount a2 = new BankAccount("Bob", 500.00);    // constructor 2 (chains to 1)

        System.out.println(a1);
        System.out.println(a2);
        System.out.println("Total accounts: " + BankAccount.getAccountCount());

        a1.deposit(250.00);
        System.out.println("After Alice deposits 250: " + a1 + "\n");
    }

    static void demonstrateEqualsHashCode() {
        System.out.println("--- equals() vs == ---");
        Person p1 = new Person("Alice", 30);
        Person p2 = new Person("Alice", 30);
        Person p3 = p1;  // same reference

        System.out.println("p1 == p2: " + (p1 == p2));          // false — different objects
        System.out.println("p1 == p3: " + (p1 == p3));          // true — same reference
        System.out.println("p1.equals(p2): " + p1.equals(p2));  // true — same name+age
        System.out.println("p1.hashCode() == p2.hashCode(): " + (p1.hashCode() == p2.hashCode())); // true

        // HashSet relies on hashCode + equals
        Set<Person> people = new HashSet<>();
        people.add(p1);
        people.add(p2); // duplicate — should NOT be added
        System.out.println("HashSet size (should be 1): " + people.size() + "\n");
    }

    static void demonstrateStaticTrap() {
        System.out.println("--- static trap: static method cannot use 'this' ---");
        // BankAccount.getBalance() would require an instance — it's non-static
        // BankAccount.getAccountCount() is static — no instance needed
        System.out.println("Account count via class: " + BankAccount.getAccountCount());

        // Warning: accessing static via instance is allowed but misleading
        BankAccount acc = new BankAccount("Eve");
        System.out.println("Account count via instance (poor style): " + acc.getAccountCount());
        System.out.println("=> Both print the same value. Use ClassName.staticMethod().\n");
    }

    static void runChallenges() {
        System.out.println("=== Challenges ===\n");

        // Challenge #3: Static counter
        System.out.println("Challenge #3: Static Counter");
        Counter c1 = new Counter();
        Counter c2 = new Counter();
        Counter c3 = new Counter();
        System.out.println("Counters created: " + Counter.getCount());

        // Challenge #4: Rectangle with factory method
        System.out.println("\nChallenge #4: Rectangle & Square factory");
        Rectangle r = new Rectangle(4, 6);
        Rectangle sq = Rectangle.square(5);
        System.out.println(r);
        System.out.println(sq);
        System.out.println("Square area: " + sq.area());

        // Challenge #5: Broken hashCode
        System.out.println("\nChallenge #5: Broken hashCode");
        BrokenPerson bp1 = new BrokenPerson("Alice");
        BrokenPerson bp2 = new BrokenPerson("Alice");
        Set<BrokenPerson> set = new HashSet<>();
        set.add(bp1);
        set.add(bp2);
        System.out.println("bp1.equals(bp2): " + bp1.equals(bp2));
        System.out.println("Set size (should be 1, but is): " + set.size() + " ← broken hashCode!");
    }
}

// =============================================================================
// BankAccount — full class with all structural components
// =============================================================================
class BankAccount {
    private String owner;
    private double balance;
    private static int accountCount;
    private static final String BANK_NAME = "JavaBank";

    // Static initializer — runs once when class is loaded
    static {
        accountCount = 0;
    }

    // Instance initializer — runs before every constructor
    {
        accountCount++;
    }

    // Constructor 1
    public BankAccount(String owner) {
        this.owner = owner;
        this.balance = 0.0;
    }

    // Constructor 2 — chains to Constructor 1 via this()
    public BankAccount(String owner, double initialBalance) {
        this(owner);               // MUST be first statement
        this.balance = initialBalance;
    }

    public void deposit(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be positive");
        balance += amount;
    }

    public boolean withdraw(double amount) {
        if (amount <= 0 || amount > balance) return false;
        balance -= amount;
        return true;
    }

    public double getBalance() { return balance; }
    public String getOwner()   { return owner; }

    public static int getAccountCount() { return accountCount; }

    @Override
    public String toString() {
        return String.format("BankAccount[owner=%s, balance=%.2f]", owner, balance);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BankAccount other)) return false;
        return Objects.equals(owner, other.owner);
    }

    @Override
    public int hashCode() {
        return Objects.hash(owner);
    }
}

// =============================================================================
// Person — demonstrates proper equals/hashCode (Challenge #1)
// =============================================================================
class Person {
    private final String name;
    private final int age;

    public Person(String name, int age) {
        this.name = name;
        this.age  = age;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Person other)) return false;
        return age == other.age && Objects.equals(name, other.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, age);
    }

    @Override
    public String toString() {
        return "Person[name=" + name + ", age=" + age + "]";
    }
}

// =============================================================================
// Counter — static instance counter (Challenge #3)
// =============================================================================
class Counter {
    private static int count = 0;
    private final int id;

    public Counter() {
        count++;
        this.id = count;
    }

    public static int getCount() { return count; }
    public int getId()           { return id; }
}

// =============================================================================
// Rectangle — with static factory method (Challenge #4)
// =============================================================================
class Rectangle {
    private final int width;
    private final int height;

    public Rectangle(int width, int height) {
        this.width  = width;
        this.height = height;
    }

    // Static factory method — named constructors are clearer than raw constructors
    public static Rectangle square(int side) {
        return new Rectangle(side, side);
    }

    public int area()      { return width * height; }
    public int perimeter() { return 2 * (width + height); }

    @Override
    public String toString() {
        return String.format("Rectangle[%dx%d, area=%d]", width, height, area());
    }
}

// =============================================================================
// BrokenPerson — equals overridden but hashCode NOT overridden (Challenge #5)
// This causes HashSet to allow duplicate "equal" objects — classic bug!
// =============================================================================
class BrokenPerson {
    private final String name;

    public BrokenPerson(String name) { this.name = name; }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof BrokenPerson other)) return false;
        return Objects.equals(name, other.name);
    }

    // hashCode NOT overridden → uses Object's default (based on memory address)
    // → two "equal" persons have different hash codes → both enter HashSet!
}
