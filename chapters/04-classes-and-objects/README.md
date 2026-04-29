# Chapter 04 — Classes & Objects

---

## ELI5 — Explain Like You're 10

Think of a **class** as a **blueprint** for building a house. The blueprint says: every house has a number of rooms, a color, and can be painted or measured. But the blueprint itself isn't a house.

An **object** is an actual house built from that blueprint. You can build many houses from one blueprint — each house is its own thing with its own room count and color.

- Class = blueprint (describes what a thing HAS and CAN DO)
- Object = actual thing (has its own data)
- `new` = "build me one of these from the blueprint"

---

## Background

Java is class-based. Everything (almost) must live inside a class. Classes define the structure (fields) and behavior (methods) of objects. Objects are instances of classes, created with `new`, living on the heap.

---

## Class Anatomy — Every Detail

```java
public class Person {

    // 1. FIELDS (instance variables) — state per object
    private String name;        // private: only accessible inside this class
    private int age;

    // 2. STATIC FIELDS — shared across all instances (one copy)
    private static int count = 0;
    public static final String SPECIES = "Homo sapiens";  // constant

    // 3. STATIC INITIALIZER — runs once when class loads
    static {
        System.out.println("Person class loaded");
    }

    // 4. INSTANCE INITIALIZER — runs before every constructor
    {
        count++;
    }

    // 5. CONSTRUCTORS — creates and initializes objects
    public Person() {
        this("Unknown", 0);  // calls other constructor (constructor chaining)
    }

    public Person(String name, int age) {
        this.name = name;    // 'this' distinguishes field from param
        this.age = age;
    }

    // 6. INSTANCE METHODS — behavior on an object
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getAge() { return age; }
    public void setAge(int age) {
        if (age < 0) throw new IllegalArgumentException("Age cannot be negative");
        this.age = age;
    }

    // 7. STATIC METHODS — behavior on the class
    public static int getCount() { return count; }

    // 8. toString — always override this!
    @Override
    public String toString() {
        return "Person{name='" + name + "', age=" + age + "}";
    }

    // 9. equals — override when you need value equality
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Person)) return false;
        Person person = (Person) o;
        return age == person.age && Objects.equals(name, person.name);
    }

    // 10. hashCode — MUST override when equals is overridden!
    @Override
    public int hashCode() {
        return Objects.hash(name, age);
    }
}
```

---

## Object Creation — What Happens Under the Hood

```java
Person p = new Person("Alice", 30);
```

1. **Class loading** — JVM loads `Person.class` if not already loaded.
2. **Memory allocation** — JVM allocates memory on heap for a `Person` object (enough for all fields + object header).
3. **Default initialization** — all fields set to defaults (null, 0, false).
4. **Instance initializers run** — instance initializer blocks execute.
5. **Constructor executes** — sets `name = "Alice"`, `age = 30`.
6. **Reference returned** — `p` now holds the memory address of the new object.

---

## Constructors — All the Details

### Constructor Chaining with `this()`

```java
public class Employee {
    String name;
    int id;
    String dept;

    Employee() { this("Unknown", 0); }      // chains to Employee(String, int)
    Employee(String name, int id) { this(name, id, "General"); }  // chains to 3-param
    Employee(String name, int id, String dept) {
        this.name = name;
        this.id = id;
        this.dept = dept;
    }
}
```

**Rules for `this()` constructor chaining:**
- `this(...)` must be the **first statement** in the constructor.
- Cannot call both `this(...)` and `super(...)` in same constructor.
- Cannot create circular chains.

### `super()` — Calling Parent Constructor

```java
class Animal {
    String sound;
    Animal(String sound) { this.sound = sound; }
}

class Dog extends Animal {
    String name;
    Dog(String name) {
        super("Woof");  // MUST be first statement; calls Animal(String)
        this.name = name;
    }
}
```

**If no `super()` is written:** compiler inserts `super()` (no-arg constructor of parent). If parent has no no-arg constructor, COMPILE ERROR.

### Copy Constructor (not built-in — must create manually)

```java
public Person(Person other) {
    this.name = other.name;
    this.age = other.age;
}
Person p1 = new Person("Alice", 30);
Person p2 = new Person(p1);  // copy constructor
```

---

## `this` Keyword — All Uses

```java
public class Demo {
    int value;

    // 1. Disambiguate field from parameter
    Demo(int value) {
        this.value = value;    // 'this.value' is the field
    }

    // 2. Call another constructor (must be first statement)
    Demo() {
        this(0);
    }

    // 3. Pass 'this' reference to another method
    void register() {
        Registry.add(this);
    }

    // 4. Return 'this' for method chaining (builder pattern)
    Demo setValue(int v) {
        this.value = v;
        return this;   // enables: new Demo().setValue(5).register()
    }
}
```

---

## static vs Instance

| | static (class-level) | instance (object-level) |
|--|---------------------|------------------------|
| Memory | One copy per class | One copy per object |
| Accessed via | ClassName.field or ClassName.method() | objectRef.field or objectRef.method() |
| Can access | Only static members | Both static and instance members |
| When created | When class is loaded | When `new` is called |
| `this` available | NO | YES |

```java
class Counter {
    static int total = 0;   // shared
    int id;                 // per-object

    Counter() {
        total++;            // OK — static from instance method
        id = total;
    }

    static void reset() {
        total = 0;          // OK
        // id = 0;          // COMPILE ERROR — static can't access instance
        // this.id = 0;     // COMPILE ERROR — no 'this' in static
    }
}
```

**Static method accessing via object reference (misleading but allowed):**
```java
Counter c = new Counter();
c.reset();  // Works but misleading — should be Counter.reset()
// Compiler rewrites to Counter.reset() — the object reference is ignored
```

---

## `final` Keyword — All 4 Uses

```java
// 1. final variable — cannot be reassigned
final int MAX = 100;
MAX = 200;  // COMPILE ERROR

// 2. final field — must be initialized (constructor or declaration)
class Config {
    final String host;
    Config(String host) { this.host = host; }  // OK — initialized in constructor
    // host = "other";  // COMPILE ERROR after constructor
}

// 3. final method — cannot be overridden in subclasses
class Base {
    final void display() { System.out.println("Base"); }
}
class Sub extends Base {
    // void display() { }  // COMPILE ERROR
}

// 4. final class — cannot be subclassed
final class Immutable { }
class Child extends Immutable { }  // COMPILE ERROR

// String, Integer, and all wrapper classes are final!
```

**Blank final fields:**
```java
class Sensor {
    final double calibration;
    Sensor() { calibration = 1.0; }  // initialized in constructor — valid
    Sensor(double cal) { calibration = cal; }  // each constructor must initialize
}
```

---

## The Object Class — Methods All Classes Inherit

Every class in Java implicitly extends `Object`. These methods are inherited by all classes:

| Method | Description | Should Override? |
|--------|-------------|-----------------|
| `toString()` | String representation | YES — always |
| `equals(Object)` | Value equality | YES — when meaningful |
| `hashCode()` | Hash code for collections | YES — whenever equals is |
| `getClass()` | Returns Class object | No |
| `clone()` | Shallow copy | Only if Cloneable |
| `finalize()` | Deprecated cleanup | No |
| `wait()` / `notify()` / `notifyAll()` | Thread synchronization | No |

**The equals-hashCode Contract:**
1. If `a.equals(b)` is true, then `a.hashCode() == b.hashCode()` MUST be true.
2. If `a.hashCode() == b.hashCode()`, `a.equals(b)` may or may not be true (hash collision is OK).
3. Violating this contract breaks HashMap, HashSet, and all hash-based collections.

```java
// WRONG — equals overridden but not hashCode
class Bad {
    int id;
    @Override public boolean equals(Object o) { return ((Bad)o).id == this.id; }
    // hashCode NOT overridden — inherits Object.hashCode() (identity hash)
}
Bad b1 = new Bad(); b1.id = 5;
Bad b2 = new Bad(); b2.id = 5;
Set<Bad> set = new HashSet<>();
set.add(b1);
set.contains(b2);  // FALSE! Should be true but hashCode mismatch puts b2 in wrong bucket
```

---

## Access Modifiers — Complete Rules

| Modifier | Same Class | Same Package | Subclass | Everywhere |
|----------|-----------|--------------|----------|------------|
| `private` | YES | NO | NO | NO |
| (default/package) | YES | YES | NO | NO |
| `protected` | YES | YES | YES | NO |
| `public` | YES | YES | YES | YES |

```java
// protected is accessible in subclass even in different package:
package a;
public class Parent {
    protected int value = 42;
}

package b;  // different package
import a.Parent;
class Child extends Parent {
    void test() {
        System.out.println(value);  // OK — protected accessible in subclass
        Parent p = new Parent();
        System.out.println(p.value);  // COMPILE ERROR — p is not 'this' type
    }
}
```

---

## Object References — Pass by Value

**Java is ALWAYS pass-by-value.** But for objects, the *value* passed is the reference (memory address).

```java
void modify(int x) {
    x = 999;  // modifies copy — original unchanged
}

void modify(Person p) {
    p.name = "Bob";  // modifies the object p points to — VISIBLE outside!
    p = new Person("Carol", 25);  // reassigns local copy — original ref unchanged
}

Person alice = new Person("Alice", 30);
modify(alice);
System.out.println(alice.name);  // "Bob" — the object was modified
// alice still points to the same Person object — the reassignment inside had no effect
```

**Summary:** Java passes a *copy of the reference*. You can mutate the object through the copy, but reassigning the copy doesn't affect the original reference.

---

## Common Pitfalls

| Pitfall | Detail |
|---------|--------|
| Missing `super()` | If parent has no default constructor, child must explicitly call `super(args)` |
| `this()` not first | `this(...)` must be FIRST statement in constructor — can't have code before it |
| equals without hashCode | Breaks all hash-based collections |
| == for objects | Compares references, not content |
| Static accessing instance | `static` methods can't access instance fields or `this` |
| Mutable static fields | Shared state = thread-safety risk |
| `toString()` with null | Use `Objects.toString(field, "null")` to avoid NPE |

---

## Interview Questions

### Basic

**Q1: What is the difference between a class and an object?**
A class is a blueprint — it defines fields and methods. An object is an instance of a class, created with `new`, living on the heap. Multiple objects can be created from one class, each with independent state.

**Q2: What happens if you don't define a constructor?**
Java provides a default no-arg constructor implicitly. If you define ANY constructor (even with args), the default no-arg constructor is NOT added. You must define it explicitly if still needed.

**Q3: What is `this` in Java?**
Reference to the current object inside an instance method or constructor. Used to: distinguish fields from params, call other constructors (`this(...)`), pass the current object to methods, and return `this` for chaining.

**Q4: What is the difference between `==` and `equals()`?**
`==` compares references (memory addresses) for objects, values for primitives. `equals()` compares content — but only if properly overridden. For String, Integer, etc., equals() is overridden to compare values. Default `equals()` (inherited from Object) does reference comparison (same as ==).

**Q5: What is the access modifier rule for `protected`?**
Accessible: same class, same package, AND subclasses (even in different packages). NOT accessible: non-subclass in different package.

### Intermediate

**Q6: Explain the equals-hashCode contract.**
If equals() returns true for two objects, their hashCode() must be equal. If two objects have the same hashCode, equals() may or may not be true (hash collisions are allowed). Violating this breaks HashMap/HashSet — objects may not be found even when they should be equal.

**Q7: What happens under the hood when you write `new Person("Alice", 30)`?**
(1) Class Person loaded if not already. (2) Heap memory allocated (size = all fields + object header). (3) All fields initialized to defaults. (4) Instance initializer blocks run in order. (5) Constructor Person(String, int) executes. (6) Reference to the new object returned.

**Q8: What is the difference between static and instance methods?**
Static: called on the class, no `this`, can only access static members. Instance: called on an object, has `this`, can access both static and instance members.

**Q9: Can you call an overridden method from a constructor? Is it safe?**
You can, but it's dangerous. If a subclass overrides the method and the subclass's fields aren't initialized yet (because the parent constructor runs first), the overridden method may access uninitialized data. Josh Bloch: "Don't call overridable methods from constructors."

**Q10: What is a copy constructor? Does Java have one built in?**
A constructor that takes an object of the same type and copies its fields. Java does NOT provide one automatically (unlike C++). You must write it manually. Alternative: implement Cloneable and override clone() (but this is discouraged due to its fragile design).

### Advanced / Tricky

**Q11: What is the output?**
```java
class A {
    A() { print(); }
    void print() { System.out.println("A"); }
}
class B extends A {
    int x = 5;
    B() { super(); }
    @Override void print() { System.out.println("B: " + x); }
}
new B();
```
Output: `B: 0` — NOT "B: 5"! When B's constructor calls `super()`, A's constructor runs and calls `print()` — but the overridden B.print() is invoked (dynamic dispatch). At this point, B's fields aren't initialized yet (x is still 0). This is the "calling overridable methods from constructor" danger.

**Q12: Can a class extend itself? Can it be its own field type?**
Cannot extend itself (circular inheritance — compile error). Can have a field of its own type: `class Node { Node next; }` — this is how linked lists work.

**Q13: What is the difference between shallow copy and deep copy?**
Shallow copy: creates a new object but copies references, not the objects they point to. Both original and copy share the same nested objects. Deep copy: recursively copies all nested objects — original and copy are fully independent. Java's `clone()` does a shallow copy by default. `Serializable`-based cloning can do deep copy.

**Q14: Can you make a class that can't be instantiated (except through a controlled method)?**
Yes — make the constructor `private` (Singleton pattern, factory methods). Or make it `abstract` (must be subclassed). Or use `sealed` classes (Java 17+) to restrict subclassing.

**Q15: What is `Objects.requireNonNull()`?**
`Objects.requireNonNull(obj, "message")` — throws NullPointerException with a message if obj is null. Best practice in constructors: `this.name = Objects.requireNonNull(name, "name must not be null")`. Makes intent clear and provides better error messages than letting NPE surface elsewhere.

**Q16: What is Object.hashCode() default implementation?**
Identity hash code — based on the object's memory address (or a derived value, varies by JVM). Two distinct objects with the same field values will have different hash codes from the default implementation. That's why you must override hashCode() when overriding equals().

**Q17: Can a constructor be `private`? What is this useful for?**
Yes. Private constructors prevent external instantiation. Used in: (1) Singleton pattern (only one instance), (2) Utility classes with only static methods (like java.lang.Math), (3) Factory method pattern (force use of factory method instead of direct instantiation).

**Q18: What is a static factory method? Why use it over a constructor?**
A static method that creates and returns objects. Advantages over constructors: (1) Can have descriptive names (valueOf, of, from, getInstance). (2) Can return cached/shared instances (Integer.valueOf() returns cached instances). (3) Can return subtypes. (4) Allows lazy initialization. Disadvantage: can't be found by tools looking for constructors.

---

## Quick Reference

| Topic | Key Fact |
|-------|----------|
| this() | Must be FIRST statement in constructor |
| super() | Compiler inserts if not written; parent no-arg must exist |
| equals contract | If equals() true → hashCode() must be same |
| == for objects | Compares references (addresses), NOT content |
| static access | Can only access static members; no `this` |
| final variable | Cannot be reassigned after initialization |
| final method | Cannot be overridden |
| final class | Cannot be subclassed (String, Integer, etc.) |
| protected | Same class + same package + subclasses |
| private constructor | Singleton, utility classes, factory pattern |
| Pass-by-value | Java always passes a copy of the reference |
| Object methods | toString, equals, hashCode, getClass, clone, wait, notify |
