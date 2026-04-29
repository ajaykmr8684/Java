# Chapter 07 — Encapsulation & Access Control

---

## ELI5 — Explain Like You're 10

Think of a TV set. You use the remote control to change channels and volume — you don't rewire the TV's internals. The TV **hides its complex wiring** (internals) and gives you **simple buttons** (the interface) to control it.

Encapsulation in Java is the same idea:
- **Hide the data** (make fields `private`) — no one can mess with the TV's wires directly
- **Expose safe controls** (make public getter/setter methods) — only well-defined ways to change things
- The internal implementation can change without affecting users

---

## Background

Encapsulation is one of the four pillars of OOP. It bundles data (fields) and behavior (methods) together and restricts direct access to data. This enables:
1. **Validation** — setters can reject invalid values
2. **Invariant protection** — internal state stays consistent
3. **Loose coupling** — implementation can change without affecting callers
4. **Security** — sensitive data controlled

---

## Access Modifiers — Complete Rules

| Modifier | Same Class | Same Package | Subclass (any pkg) | Any Class (any pkg) |
|----------|-----------|--------------|-------------------|---------------------|
| `private` | YES | NO | NO | NO |
| `(package-private)` | YES | YES | NO | NO |
| `protected` | YES | YES | YES | NO |
| `public` | YES | YES | YES | YES |

```java
package com.example;

class AccessDemo {
    private int priv = 1;        // this class only
    int pack = 2;                // this package only
    protected int prot = 3;     // this package + subclasses anywhere
    public int pub = 4;         // anywhere
}

// Same package — can access priv? NO. pack? YES.
// Different package, subclass — can access prot? YES. pack? NO.
// Different package, non-subclass — can only access pub.
```

**Protected nuance — key interview topic:**
```java
package a;
public class Parent {
    protected int value = 42;
}

package b;
import a.Parent;
class Child extends Parent {
    void test() {
        System.out.println(value);     // OK — inherited protected field
        Parent p = new Parent();
        System.out.println(p.value);   // COMPILE ERROR!
        // Protected access on OTHER objects only works within SAME PACKAGE
        // In package b, Child can access its OWN inherited protected members,
        // but NOT another instance of Parent via reference
    }
}
```

---

## Encapsulation in Practice — Getters and Setters

```java
public class BankAccount {
    private String owner;
    private double balance;
    private final String accountId;  // immutable after creation

    public BankAccount(String owner, double initialBalance) {
        if (initialBalance < 0) throw new IllegalArgumentException("Balance cannot be negative");
        this.owner = owner;
        this.balance = initialBalance;
        this.accountId = generateId();
    }

    // Getter — provides read access
    public double getBalance() { return balance; }
    public String getOwner() { return owner; }
    public String getAccountId() { return accountId; }  // read-only (no setter)

    // Setter with validation — controlled write access
    public void setOwner(String owner) {
        if (owner == null || owner.isBlank())
            throw new IllegalArgumentException("Owner name cannot be blank");
        this.owner = owner;
    }

    // Business method — encapsulates the logic
    public void deposit(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Deposit must be positive");
        this.balance += amount;
    }

    public void withdraw(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Withdrawal must be positive");
        if (amount > balance) throw new IllegalStateException("Insufficient funds");
        this.balance -= amount;
    }

    private String generateId() {
        return "ACC-" + System.nanoTime();
    }
}
```

---

## Immutable Classes — Gold Standard of Encapsulation

An immutable class cannot be changed after creation. `String`, `Integer`, `LocalDate`, `BigDecimal` are all immutable.

**Rules to make a class immutable:**
1. Declare the class `final` (prevents subclass from adding mutable state)
2. Make all fields `private` and `final`
3. No setters
4. Initialize all fields in the constructor
5. For mutable field types (arrays, collections): make **defensive copies** in constructor and getters

```java
public final class ImmutablePoint {
    private final int x;
    private final int y;

    public ImmutablePoint(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() { return x; }
    public int getY() { return y; }

    // Instead of setters, provide methods that return new instances
    public ImmutablePoint translate(int dx, int dy) {
        return new ImmutablePoint(x + dx, y + dy);  // new object, not mutated
    }

    @Override public String toString() { return "(" + x + "," + y + ")"; }
    @Override public boolean equals(Object o) {
        if (!(o instanceof ImmutablePoint)) return false;
        ImmutablePoint p = (ImmutablePoint) o;
        return x == p.x && y == p.y;
    }
    @Override public int hashCode() { return Objects.hash(x, y); }
}
```

**Defensive copies for mutable fields:**
```java
public final class ImmutableList {
    private final List<String> items;  // List is mutable!

    public ImmutableList(List<String> items) {
        // Defensive copy in constructor
        this.items = new ArrayList<>(items);  // don't store the caller's reference
    }

    public List<String> getItems() {
        // Defensive copy in getter
        return Collections.unmodifiableList(items);  // or new ArrayList<>(items)
    }
}
```

---

## Records — Modern Immutable Classes (Java 16+)

Java records generate a concise immutable class automatically:

```java
public record Person(String name, int age) {
    // Compact constructor — runs before the generated canonical constructor
    Person {  // no params — uses the record's params implicitly
        if (age < 0) throw new IllegalArgumentException("Age cannot be negative");
        name = name.strip();  // can modify params before assignment
    }
    // Auto-generated: private final fields, constructor, getters, equals, hashCode, toString
    // Accessor methods are: name() and age() (not getName/getAge!)
}

Person p = new Person("Alice", 30);
System.out.println(p.name());   // "Alice"
System.out.println(p.age());    // 30
System.out.println(p);          // Person[name=Alice, age=30]
```

Records cannot: extend a class (implicitly extend Record), have non-static instance fields, be abstract, be non-final.

---

## The JavaBeans Convention

A standard convention used heavily by frameworks (Spring, Hibernate, Jackson):

1. Private fields
2. Public no-arg constructor
3. Getters: `getX()` for field `x`, `isX()` for boolean field `x`
4. Setters: `setX(value)` for field `x`
5. Implements `Serializable` (optional but common)

```java
public class PersonBean implements Serializable {
    private String name;
    private int age;
    private boolean active;

    public PersonBean() {}  // required no-arg constructor

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public boolean isActive() { return active; }      // is- prefix for boolean!
    public void setActive(boolean active) { this.active = active; }
}
```

Frameworks use reflection to call these methods for: JSON deserialization (Jackson), form binding (Spring MVC), ORM mapping (Hibernate).

---

## Common Pitfalls

| Pitfall | Detail |
|---------|--------|
| Mutable field returned directly | `return internalList;` — caller can modify internal state |
| Array field exposure | `return internalArray;` — same problem as list |
| Non-final class declared immutable | Subclass can add mutable fields |
| Missing defensive copy in constructor | Caller keeps reference, can modify after construction |
| Protected field in wrong context | p.value (Parent ref in different package child) fails |
| Missing validation in setter | Setting negative age, null name, etc. |
| Public mutable field | `public int count;` — anyone can change it |
| Forgetting to copy in copy constructor | Shallow copy of mutable field — shared state |

---

## Interview Questions

### Basic

**Q1: What is encapsulation?**
Bundling data (fields) and methods together, and restricting direct access to the data. Achieved by making fields private and providing public getter/setter methods. Benefits: validation, invariant protection, loose coupling, abstraction.

**Q2: What are the four access modifiers in Java?**
`private` (this class only), package-private/default (same package), `protected` (same package + subclasses), `public` (everywhere). Every member has exactly one access level.

**Q3: Why make fields private?**
Prevents external code from setting invalid values, allows the class to change its internal implementation without affecting external callers, enforces invariants, provides a controlled interface.

**Q4: What is a getter and setter?**
Getter: public method returning a field's value (`getX()`). Setter: public method setting a field's value (`setX(value)`), optionally with validation. Convention: `getX()` for any type, `isX()` for boolean.

**Q5: What is an immutable class?**
A class whose state cannot be changed after creation. Rules: final class, private final fields, no setters, defensive copies of mutable fields. Examples: String, Integer, LocalDate.

### Intermediate

**Q6: What is a defensive copy? Why is it needed for immutable classes?**
Creating a new copy of a mutable object instead of storing/returning the caller's reference. Without it: (1) constructor: caller keeps original List, can modify it after construction; (2) getter: caller gets direct access to internal List, can modify it. Defensive copies sever these ties.

**Q7: What is the protected access modifier exactly?**
Accessible in same class, same package, AND in subclasses (even in different packages). BUT: in a subclass in a different package, you can only access protected members through inheritance (`this.field`), not through a reference to a parent-type variable. The second case is a compile error.

**Q8: What is a record (Java 16)?**
A concise way to create immutable data classes. Automatically generates: private final fields, canonical constructor, getters (named after fields), equals(), hashCode(), toString(). Compact constructor allows validation/normalization. Records implicitly extend java.lang.Record.

**Q9: What is the difference between a POJO and a JavaBean?**
POJO (Plain Old Java Object): any regular Java class with no special requirements. JavaBean: a POJO that follows conventions — public no-arg constructor, private fields, getters/setters, optionally Serializable. JavaBeans are used by frameworks for reflection-based binding.

**Q10: Can you make a field both public and final? Is it encapsulated?**
Yes — `public final`. Callers can read but not reassign the field. This is partial encapsulation: the value is exposed directly (no getter needed) but can't be changed. Good for simple constants. Risk: if the field is a mutable object, its state can be modified even though the reference is final.

### Advanced / Tricky

**Q11: Why should immutable classes be `final`?**
Without `final`, a subclass can add mutable state. If someone passes a `MutableSubclass` where `ImmutableParent` is expected, immutability is violated (the subclass fields can change). Making the class final prevents this loophole.

**Q12: What is the problem with returning an `int[]` from a getter in an immutable class?**
Arrays are mutable. `return internalArray;` returns the actual internal array — callers can modify it: `obj.getData()[0] = 999;`. Fix: return a copy: `return Arrays.copyOf(internalArray, internalArray.length);` or use `Collections.unmodifiableList(list)` for lists.

**Q13: Why is `String` immutable in Java? What are the benefits?**
String immutability enables: (1) String Pool — same literal can be shared safely. (2) Thread safety — no synchronization needed. (3) Hash code caching — String caches its hash (computed once, never changes). (4) Security — file paths, class names, network addresses can't be changed after validation.

**Q14: Can you have a mutable field in an immutable class?**
Yes — if you ensure no external code can modify it. Use defensive copies in constructor and getter. Make defensive copies of arrays: `Arrays.copyOf()`. Return `Collections.unmodifiableList()` for collections. Never expose the mutable internal state directly.

**Q15: What is package-private (default) access? When is it useful?**
No modifier keyword — accessible only within the same package. Used for: (1) Implementation classes meant to be an internal detail of a package. (2) Package-level cohesion — related classes collaborate without exposing to outside. (3) Testing — test classes in same package can access package-private members without making them public.

---

## Quick Reference

| Access | Same Class | Same Package | Subclass | World |
|--------|-----------|--------------|----------|-------|
| private | YES | | | |
| (default) | YES | YES | | |
| protected | YES | YES | YES* | |
| public | YES | YES | YES | YES |

*protected: only via inheritance, not via parent-type reference in diff package

| Immutability Rule | How |
|-------------------|-----|
| Can't be subclassed | `final class` |
| Fields can't change | `private final` |
| No mutation methods | No setters |
| Mutable field safe | Defensive copy in constructor + getter |
| Consistent hash | Fields don't change → hashCode() consistent |
