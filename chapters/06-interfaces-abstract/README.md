# Chapter 06 — Interfaces & Abstract Classes

---

## ELI5 — Explain Like You're 10

An **interface** is a **contract** — it says "anyone who signs this contract PROMISES to be able to do these things." A USB port is an interface — any device that can plug into USB agrees to follow certain rules about power and data transfer.

An **abstract class** is like a **partially built car** — it has some parts done (engine installed) but some parts are just empty slots (no wheels yet) — every car model that inherits it must fill in those slots.

- **Interface** = pure contract, no state (mostly), multiple allowed
- **Abstract class** = partial implementation, has state, single inheritance

---

## Background

Interfaces started as pure contracts (Java 1.0). Java 8 revolutionized them:
- **default methods** — concrete methods in interfaces (to evolve APIs without breaking existing code)
- **static methods** — utility methods in interfaces
Java 9 added **private methods** in interfaces (code reuse between default methods).

This blurred the line between abstract classes and interfaces, creating important new rules and pitfalls.

---

## Interfaces — Full Anatomy

```java
public interface Drawable {

    // 1. Constants — implicitly public static final
    double PI = 3.14159;  // same as: public static final double PI = 3.14159;

    // 2. Abstract methods — implicitly public abstract
    void draw();         // same as: public abstract void draw();
    double area();

    // 3. Default methods (Java 8+) — concrete, can be overridden
    default String getDescription() {
        return "A drawable shape";
    }

    default void display() {
        System.out.println(getDescription() + " — area: " + area());
    }

    // 4. Static methods (Java 8+) — utility methods, NOT inherited by implementing classes
    static Drawable createCircle(double radius) {
        return new Circle(radius);  // factory
    }

    // 5. Private methods (Java 9+) — helper for default methods
    private String formatArea() {
        return String.format("%.2f", area());  // shared by default methods
    }

    // 6. Private static methods (Java 9+)
    private static void log(String msg) {
        System.err.println("[Drawable] " + msg);
    }
}
```

**Implicit modifiers you MUST know:**
- Interface fields: `public static final` (always — even without those keywords)
- Interface abstract methods: `public abstract` (always)
- Interface default methods: `public` (can't be private by accident with default)

---

## Implementing an Interface

```java
class Circle implements Drawable {
    private double radius;

    Circle(double radius) { this.radius = radius; }

    @Override
    public void draw() {   // MUST be public — can't narrow from implicit public abstract
        System.out.println("Drawing circle with radius " + radius);
    }

    @Override
    public double area() {
        return PI * radius * radius;  // PI is a constant from the interface
    }

    // Optionally override default method:
    @Override
    public String getDescription() {
        return "Circle(r=" + radius + ")";
    }
}
```

**Important rules:**
1. Implementing class MUST implement ALL abstract methods (or itself be abstract).
2. Override access must be `public` (can't narrow from interface's implicit `public`).
3. A class can implement multiple interfaces.

---

## Multiple Interface Implementation

```java
interface Flyable {
    default String getMode() { return "flying"; }
    void fly();
}

interface Swimmable {
    default String getMode() { return "swimming"; }
    void swim();
}

class Duck implements Flyable, Swimmable {
    @Override public void fly() { System.out.println("Duck flying"); }
    @Override public void swim() { System.out.println("Duck swimming"); }

    // REQUIRED: must override getMode() because BOTH interfaces have default with same name
    @Override public String getMode() {
        return Flyable.super.getMode() + " + " + Swimmable.super.getMode();
        // Or write your own: return "flying and swimming";
    }
}
```

**Default method conflict resolution — if two interfaces have same default method:**
The implementing class MUST override it. If it doesn't → compile error. Can call a specific interface's version with `InterfaceName.super.method()`.

**Priority rules for default method resolution:**
1. Class/superclass method wins over interface default
2. More specific interface wins over less specific (if one interface extends the other)
3. If still ambiguous → must override

---

## Interface Inheritance

```java
interface Animal {
    void breathe();
    default String describe() { return "animal"; }
}

interface Pet extends Animal {
    void play();
    // can override default method:
    @Override default String describe() { return "pet " + super.describe(); }
    // can add new abstract methods
    String getName();
}

class Dog implements Pet {  // must implement: breathe(), play(), getName()
    public void breathe() { }
    public void play() { }
    public String getName() { return "Rex"; }
    // describe() from Pet is inherited
}
```

---

## Abstract Classes — Full Anatomy

```java
public abstract class Vehicle {
    // State — abstract classes CAN have fields
    protected String brand;
    protected int year;
    private static int totalVehicles = 0;

    // Constructor — abstract classes CAN and often MUST have constructors
    protected Vehicle(String brand, int year) {
        this.brand = brand;
        this.year = year;
        totalVehicles++;
    }

    // Abstract method — no body, MUST be overridden
    public abstract void start();
    public abstract double fuelLevel();

    // Concrete method — inherited as-is
    public void stop() {
        System.out.println(brand + " is stopping");
    }

    // Template method — defines algorithm structure, uses abstract "steps"
    public final void drive() {  // final — prevents subclass from changing algorithm
        start();
        System.out.println("Driving...");
        if (fuelLevel() < 0.1) refuel();
        stop();
    }

    protected void refuel() {  // hook — subclass can override
        System.out.println("Refueling " + brand);
    }

    public static int getTotalVehicles() { return totalVehicles; }
}

class Car extends Vehicle {
    private double fuel;

    Car(String brand, int year) {
        super(brand, year);
        this.fuel = 1.0;
    }

    @Override public void start() { System.out.println(brand + " engine starting"); }
    @Override public double fuelLevel() { return fuel; }
}
```

---

## Interface vs Abstract Class — The Complete Comparison

| Feature | Interface | Abstract Class |
|---------|-----------|---------------|
| Instantiation | No | No |
| Methods | Abstract, default, static, private | Abstract and concrete |
| State (fields) | `public static final` only | Any fields (private, protected, etc.) |
| Constructors | No | Yes |
| Inheritance | Implement multiple | Extend ONE only |
| Access modifiers on methods | `public` only (default is public) | Any |
| IS-A relationship | Models CAPABILITY (Flyable, Serializable) | Models IDENTITY (Vehicle, Animal) |
| Java 8+ | Default + static methods blurred the line | Unchanged |

**When to use which:**
- **Interface:** when unrelated classes need to share a contract (Comparable, Runnable, Cloneable), when you need multiple inheritance
- **Abstract class:** when related classes share code/state, when you need constructors or non-public members, when you want to enforce a template method pattern

---

## Functional Interfaces (Java 8+)

An interface with exactly ONE abstract method. Can be used with lambda expressions and method references.

```java
@FunctionalInterface  // annotation verifies exactly one abstract method
interface Validator<T> {
    boolean validate(T value);  // single abstract method

    // Can still have default/static methods
    default Validator<T> and(Validator<T> other) {
        return value -> this.validate(value) && other.validate(value);
    }
}

Validator<String> notEmpty = s -> !s.isEmpty();
Validator<String> notTooLong = s -> s.length() <= 100;
Validator<String> combined = notEmpty.and(notTooLong);
System.out.println(combined.validate("hello"));   // true
System.out.println(combined.validate(""));        // false
```

**Built-in functional interfaces (java.util.function):**

| Interface | Method | Purpose |
|-----------|--------|---------|
| `Runnable` | `void run()` | Task with no input/output |
| `Supplier<T>` | `T get()` | Provides a value |
| `Consumer<T>` | `void accept(T)` | Consumes a value |
| `BiConsumer<T,U>` | `void accept(T,U)` | Consumes two values |
| `Function<T,R>` | `R apply(T)` | Transforms T to R |
| `BiFunction<T,U,R>` | `R apply(T,U)` | Transforms two values to R |
| `Predicate<T>` | `boolean test(T)` | Tests a condition |
| `UnaryOperator<T>` | `T apply(T)` | Same type in/out |
| `BinaryOperator<T>` | `T apply(T,T)` | Two same types in, same type out |

---

## Marker Interfaces

An interface with NO methods — just a tag.

```java
// Built-in markers:
Serializable   // marks class as serializable (ObjectOutputStream checks this)
Cloneable      // marks class as supporting clone() (Object.clone() checks this)
RandomAccess   // marks List as supporting O(1) random access (ArrayList does, LinkedList doesn't)
Remote         // marks RMI remote objects

// Custom marker:
interface Auditable { }
class Transaction implements Auditable { }

// Check with instanceof:
if (obj instanceof Auditable) {
    log(obj);
}
```

Modern alternative: Annotations (`@Auditable`) are preferred over marker interfaces because: more metadata possible, can be applied to methods/fields too, don't pollute type hierarchy.

---

## Common Pitfalls

| Pitfall | Detail |
|---------|--------|
| Interface field mutability | Fields are `final` but if it's a mutable object (like List), the object can be changed |
| Default method conflict | Two interfaces with same default → must override or compile error |
| Static interface methods not inherited | `Drawable.createCircle()` — can't call via implementing class |
| Cannot instantiate | `new Drawable()` → compile error (but can use anonymous class or lambda) |
| Abstract class no-arg | If abstract class has no-arg constructor, child must explicitly call super() if it defines its own constructor |
| Private in interface | Java 9+ only; private methods cannot be called from implementing classes |

---

## Interview Questions

### Basic

**Q1: What is an interface in Java?**
A reference type (like a class) that specifies a contract — a set of methods a class must implement. Interfaces can have abstract methods, default methods (Java 8+), static methods (Java 8+), and private methods (Java 9+). A class implements an interface and must provide bodies for all abstract methods.

**Q2: Can a class implement multiple interfaces?**
Yes. This is how Java achieves multiple inheritance of type. A class can implement many interfaces: `class Duck implements Flyable, Swimmable, Printable`.

**Q3: What is a default method in an interface?**
A method with a body inside an interface (Java 8+). Implementing classes inherit it but can override it. Used to add new methods to existing interfaces without breaking all implementing classes (API evolution).

**Q4: What is the difference between abstract class and interface?**
Abstract class: can have constructors, state (fields), any access modifier, single inheritance. Interface: no constructors, only `public static final` fields (constants), only `public` methods, multiple implementation. Use abstract class for IS-A with shared state; use interface for CAPABILITY/contract.

**Q5: Can an interface extend another interface?**
Yes — using `extends` (NOT `implements`). An interface can extend multiple interfaces: `interface C extends A, B {}`.

### Intermediate

**Q6: What happens when two interfaces have the same default method?**
The implementing class gets a compile error unless it overrides the conflicting method. It can call a specific interface's version with `InterfaceName.super.method()`.

**Q7: What is a functional interface?**
An interface with exactly one abstract method. Annotated with `@FunctionalInterface` (optional but recommended). Can be implemented with a lambda expression or method reference. Examples: Runnable, Callable, Comparator, Function, Predicate.

**Q8: What are the implicit modifiers of interface members?**
Fields: `public static final`. Abstract methods: `public abstract`. Default methods: `public`. Static methods: `public`. Private methods (Java 9+): `private` (explicit keyword required).

**Q9: Can abstract classes have constructors?**
Yes. They cannot be called directly (can't `new AbstractClass()`), but are called by subclasses via `super(...)`. They initialize the abstract class's own fields.

**Q10: What is the template method pattern in abstract classes?**
A concrete method in the abstract class defines the algorithm's skeleton, calling abstract methods for the customizable "steps." Subclasses override the abstract steps but can't change the overall structure (the template method is often `final`).

### Advanced / Tricky

**Q11: What is the default method resolution priority?**
1. A class/superclass concrete method wins over interface default.
2. More specific interface default wins over less specific (child interface over parent interface).
3. If still ambiguous (two unrelated interfaces, same default) → compile error → must override.

**Q12: Can you create an instance of an interface?**
Not directly. But you can create an anonymous class: `Runnable r = new Runnable() { public void run() {} };`. Or with a lambda: `Runnable r = () -> {};`. Both create an object of a class that implements the interface.

**Q13: What is the difference between `static` methods in interface and abstract class?**
Interface static methods are NOT inherited by implementing classes — you must call them via the interface name (`MyInterface.staticMethod()`). Abstract class static methods are inherited by subclasses and can be called via the subclass name.

**Q14: Can an interface have a constructor?**
No. Interfaces have no constructors. They have no state to initialize (all fields are `static final` constants). This is a fundamental distinction from abstract classes.

**Q15: What is a marker interface? What replaced it?**
Interface with no methods — just a tag. `Serializable`, `Cloneable`, `RandomAccess`. Modern replacement: annotations (`@Transient`, `@Entity`). Annotations are more flexible (can carry data, can be applied to methods/fields, don't pollute the type hierarchy).

**Q16: What is `@FunctionalInterface` annotation? Is it mandatory?**
Not mandatory. The interface works as a functional interface without the annotation if it has exactly one abstract method. The annotation: (1) Documents intent, (2) Makes the compiler verify the constraint (compile error if more than one abstract method is added later). Always use it when intentionally creating a functional interface.

**Q17: Can a default method in interface call another abstract method of the same interface?**
Yes — this is the primary use case! The default method calls abstract methods (which the implementing class provides). This is how `Comparator.reversed()` works: it returns a Comparator that calls `compare()` in reverse.

**Q18: What is the private method in interface (Java 9)?**
A method with a body that is `private` — cannot be called by implementing classes or outside the interface. Used to avoid code duplication between two default (or static) methods within the interface itself.

**Q19: Can interface constants be changed?**
Interface fields are `public static final`. The reference/value is final — you can't reassign it. But if the field is a mutable object (like a List), the object itself can be modified (add/remove elements). This is a design flaw — prefer immutable objects as interface constants.

**Q20: What is the diamond problem with default methods?**
If interface A declares `default void method()`, and interfaces B and C both extend A (or both have `default void method()`), and class D implements B and C — D gets two default implementations. Java requires D to override `method()` to resolve the ambiguity. D can delegate: `B.super.method()` or `C.super.method()`.

---

## Quick Reference

| Topic | Key Fact |
|-------|----------|
| Interface fields | Always public static final |
| Interface methods | Abstract (public), default (public), static (public), private (Java 9) |
| Multiple implements | Class can implement many interfaces |
| Default conflict | Must override when two interfaces have same default |
| Functional interface | Exactly one abstract method; can use lambda |
| Abstract class | Can have state, constructors, non-public members |
| Interface static methods | NOT inherited by implementing classes |
| Template method pattern | Abstract class defines algorithm; abstract methods are steps |
| Marker interface | No methods; modern alternative: annotations |
| InterfaceName.super.method() | Call specific interface's default from implementing class |
