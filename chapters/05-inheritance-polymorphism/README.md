# Chapter 05 — Inheritance & Polymorphism

---

## ELI5 — Explain Like You're 10

Imagine you have a general recipe for "cake." Chocolate cake and strawberry cake are **more specific versions** of cake — they inherit everything from the basic cake recipe (need flour, eggs, heat) but add their own twist (chocolate chips, strawberry frosting).

In Java:
- **Inheritance** = "is-a" relationship. A Dog IS-A Animal. Dog inherits everything from Animal.
- **Polymorphism** = same method name, different behavior depending on which type of object it's called on. `animal.makeSound()` makes a Bark if it's a Dog, a Meow if it's a Cat.

---

## Background

Inheritance is one of the four pillars of OOP. Java supports **single inheritance** for classes (a class can only extend ONE parent class) but **multiple inheritance** through interfaces. This avoids the "Diamond Problem" of C++.

Polymorphism comes in two forms:
1. **Compile-time (static)** — method overloading (same name, different params)
2. **Runtime (dynamic)** — method overriding (same signature, different implementations)

---

## Inheritance — How It Works

```java
class Animal {
    String name;
    int age;

    Animal(String name, int age) {
        this.name = name;
        this.age = age;
    }

    void eat() {
        System.out.println(name + " is eating");
    }

    void makeSound() {
        System.out.println("...");
    }

    @Override
    public String toString() {
        return name + " (age " + age + ")";
    }
}

class Dog extends Animal {
    String breed;

    Dog(String name, int age, String breed) {
        super(name, age);   // MUST call parent constructor
        this.breed = breed;
    }

    @Override
    void makeSound() {
        System.out.println(name + " says: Woof!");
    }

    void fetch() {
        System.out.println(name + " fetches the ball");
    }

    @Override
    public String toString() {
        return super.toString() + " [" + breed + "]";
    }
}
```

**What Dog inherits from Animal:**
- Fields: `name`, `age`
- Methods: `eat()`, `makeSound()` (but overrides it), `toString()` (overrides), `equals()`, `hashCode()` (from Object)
- Constructors: NOT inherited! Dog must define its own and call super().

---

## Method Overriding — Rules

```java
class Parent {
    public Object method(Number n) { return null; }
}
class Child extends Parent {
    @Override
    public String method(Number n) { return ""; }  // covariant return type — OK!
    // public void method(Number n) {}              // COMPILE ERROR — can't change return to void
    // protected Object method(Number n) {}         // COMPILE ERROR — can't narrow access
    // public Object method(Integer n) {}           // NOT override — this is overloading!
}
```

**Overriding rules:**
1. Same method name and parameter list (same signature)
2. Return type must be same OR a subtype (covariant return) — Java 5+
3. Access modifier must be same or BROADER (public → public OK; public → private COMPILE ERROR)
4. Cannot override `final`, `static`, or `private` methods
5. Cannot throw BROADER checked exceptions (can throw narrower or unchecked)
6. Always use `@Override` — it makes the compiler verify the override

**`@Override` is critical:** Without it, a typo in method name creates a new method instead of overriding:
```java
class Wrong extends Animal {
    void makesound() { }   // typo — creates new method, does NOT override makeSound
    // @Override void makesound() { }  // compile error immediately — catches the bug
}
```

---

## Dynamic Method Dispatch — How Runtime Polymorphism Works

```java
Animal a = new Dog("Rex", 3, "Labrador");
a.makeSound();  // "Rex says: Woof!" — NOT "..." from Animal!
```

At runtime, JVM checks the **actual type** of the object (`Dog`), not the declared type (`Animal`). This is called **dynamic dispatch** or **virtual method call**.

**How JVM implements it — vtable:**
Each class has a Virtual Method Table (vtable) — an array of method pointers.
- When Dog overrides makeSound(), Dog's vtable entry for makeSound points to Dog's implementation.
- When JVM executes `a.makeSound()`, it looks up `makeSound` in the vtable of the actual object's class (Dog's vtable), not the variable's declared type (Animal's vtable).

```java
// All these are polymorphic
Animal[] animals = {
    new Dog("Rex", 3, "Lab"),
    new Cat("Whiskers", 5),
    new Bird("Tweety", 1)
};

for (Animal a : animals) {
    a.makeSound();  // Different behavior for each type — that's polymorphism!
}
```

---

## static Methods Are NOT Overridden — They're Hidden

```java
class Parent {
    static void staticMethod() { System.out.println("Parent static"); }
    void instanceMethod() { System.out.println("Parent instance"); }
}

class Child extends Parent {
    static void staticMethod() { System.out.println("Child static"); }  // HIDING
    @Override
    void instanceMethod() { System.out.println("Child instance"); }     // OVERRIDING
}

Parent p = new Child();
p.staticMethod();    // "Parent static" — resolved at compile time based on DECLARED type
p.instanceMethod();  // "Child instance" — resolved at runtime based on ACTUAL type
```

**Static methods use static dispatch (compile-time). Instance methods use dynamic dispatch (runtime).**
This is a classic interview trick.

---

## `instanceof` and Type Casting

```java
Animal a = new Dog("Rex", 3, "Lab");

if (a instanceof Dog) {
    Dog d = (Dog) a;     // explicit downcast — safe because we checked
    d.fetch();
}

// Java 16+ — pattern matching instanceof (cleaner):
if (a instanceof Dog d) {
    d.fetch();  // d is already bound — no explicit cast!
}
// Even cleaner with guard:
if (a instanceof Dog d && d.breed.equals("Lab")) {
    d.fetch();
}
```

**Unsafe cast — ClassCastException:**
```java
Animal a = new Cat("Whiskers", 5);
Dog d = (Dog) a;  // compiles! But throws ClassCastException at runtime
```

---

## Polymorphism — Method Overloading (Compile-Time)

```java
class Calculator {
    int add(int a, int b) { return a + b; }
    double add(double a, double b) { return a + b; }
    int add(int a, int b, int c) { return a + b + c; }
    String add(String a, String b) { return a + b; }
}
// All named 'add' but different param types/counts — resolved at compile time
```

**Overloading resolution rules:**
1. Exact match first
2. Widening promotion
3. Autoboxing
4. Varargs

```java
class Test {
    void show(int i) { System.out.println("int: " + i); }
    void show(Integer i) { System.out.println("Integer: " + i); }
    void show(long i) { System.out.println("long: " + i); }
}
Test t = new Test();
t.show(5);   // "int: 5" — exact match wins over widening and autoboxing
```

---

## Overriding vs Overloading — Side by Side

| Feature | Overriding | Overloading |
|---------|-----------|-------------|
| Where | Parent-child classes | Same class (or inherited) |
| Method name | Same | Same |
| Parameters | Same | Different |
| Return type | Same or covariant | Can differ |
| Polymorphism | Runtime | Compile-time |
| `@Override` | Should always use | Not applicable |
| Access | Same or broader | Any |
| static methods | Cannot override | Can overload |

---

## `super` Keyword

```java
class Animal {
    void eat() { System.out.println("Animal eating"); }
    String describe() { return "Animal"; }
}

class Dog extends Animal {
    @Override
    void eat() {
        super.eat();   // call parent's version of eat()
        System.out.println("Dog eating kibble");
    }

    @Override
    String describe() {
        return super.describe() + " (Dog)";  // "Animal (Dog)"
    }
}
```

**`super` can access:**
- Parent's overridden methods: `super.method()`
- Parent's constructor: `super()` (must be first statement)
- Parent's non-private fields: `super.field` (when shadowed)

**`super` CANNOT:**
- Skip levels (no `super.super.method()`)
- Be used in static context

---

## Abstract Classes

```java
abstract class Shape {
    String color;

    Shape(String color) { this.color = color; }

    abstract double area();     // no body — subclass MUST implement
    abstract double perimeter();

    void display() {            // concrete method — subclass inherits
        System.out.printf("%s %s: area=%.2f, perimeter=%.2f%n",
            color, getClass().getSimpleName(), area(), perimeter());
    }
}

class Circle extends Shape {
    double radius;
    Circle(String color, double radius) {
        super(color);
        this.radius = radius;
    }
    @Override double area() { return Math.PI * radius * radius; }
    @Override double perimeter() { return 2 * Math.PI * radius; }
}
```

**Abstract class rules:**
- Cannot be instantiated: `new Shape()` → compile error
- Can have constructors (called by subclass via super)
- Can have both abstract and concrete methods
- Can have state (fields)
- Subclass MUST implement all abstract methods OR itself be abstract
- A class with any abstract method MUST be declared abstract

---

## LSP — Liskov Substitution Principle

If S is a subtype of T, objects of type S may be used wherever T is expected without altering correctness.

```java
// BAD violation:
class Rectangle {
    int width, height;
    void setWidth(int w) { width = w; }
    void setHeight(int h) { height = h; }
    int area() { return width * height; }
}

class Square extends Rectangle {
    @Override void setWidth(int w) { width = height = w; }   // maintains square constraint
    @Override void setHeight(int h) { width = height = h; }  // but VIOLATES LSP!
}

// Code expecting Rectangle behavior breaks with Square:
Rectangle r = new Square();
r.setWidth(5);
r.setHeight(3);
// Expected: 5*3 = 15. Actual: 3*3 = 9 (Square set both to 3)
```

Good inheritance: "Is-a" relationship must hold behaviorally, not just structurally.

---

## Common Pitfalls

| Pitfall | Detail |
|---------|--------|
| Calling overridable methods in constructor | Subclass method runs before subclass fields are initialized |
| Not using @Override | Typos create new methods instead of overriding |
| Static method "override" confusion | Static methods are hidden, not overridden; declared type wins |
| ClassCastException | Downcast without instanceof check |
| Widening reference accepted, wrong behavior | Animal a = new Dog() — only Animal methods accessible without cast |
| Forgetting super() in child constructor | If parent has no no-arg constructor, compile error |
| Covariant return confusion | Child CAN return a subtype; but parent method returns base type |

---

## Interview Questions

### Basic

**Q1: What is inheritance in Java?**
Mechanism where a class (child/subclass) acquires fields and methods from another class (parent/superclass) using `extends`. Promotes code reuse and models IS-A relationships.

**Q2: Does Java support multiple inheritance for classes?**
No. A class can extend only one class. Java supports multiple inheritance through **interfaces**. This avoids the Diamond Problem where two parents have the same method.

**Q3: What is method overriding?**
Providing a different implementation of an inherited method in the subclass. Same name, same parameter list, same (or covariant) return type. Resolved at runtime (dynamic dispatch).

**Q4: What is method overloading?**
Multiple methods with the same name but different parameter lists in the same class. Resolved at compile time. Return type alone does not differentiate overloaded methods.

**Q5: What is polymorphism?**
One interface, multiple implementations. Runtime polymorphism (overriding): `Animal a = new Dog(); a.makeSound()` — calls Dog's implementation. Compile-time polymorphism (overloading): same method name, different params, resolved at compile time.

### Intermediate

**Q6: What is dynamic method dispatch?**
At runtime, JVM determines which overriding method to call based on the actual type of the object, not the declared type of the variable. Implemented via vtable (virtual method table).

**Q7: Can you override a private method?**
No. Private methods are not inherited, so they can't be overridden. A child class can define a method with the same name and signature, but it's a NEW method, not an override. `@Override` on such a method causes a compile error.

**Q8: Can you override a static method?**
No. Static methods belong to the class, not instances. You can define a static method with the same name in the child class (method hiding), but the method called depends on the declared type, not the runtime type. This is NOT polymorphism.

**Q9: What is covariant return type?**
Since Java 5, overriding method can return a subtype of the parent's return type. Example: parent returns `Animal`, child can return `Dog`. Allows more specific return types without casting at call sites.

**Q10: What is an abstract class vs a regular class?**
Abstract class: cannot be instantiated, can have abstract methods (no body), may have concrete methods and state. Regular class: can be instantiated, all methods have bodies.

### Advanced / Tricky

**Q11: What happens when you call a non-overridden static method on a child reference?**
The parent's static method is called, resolved by the declared type at compile time. E.g., `Child c = new Child(); c.staticParentMethod();` → if Child doesn't hide staticParentMethod, it calls Parent's. Declared type, not runtime type.

**Q12: What is the Diamond Problem and how does Java avoid it for classes?**
If a class inherits from two parents that both have the same method, which implementation does the child get? Java prevents this for classes by not allowing multiple class inheritance. For interfaces (Java 8+ default methods), Java requires the implementing class to explicitly override if there's a conflict.

**Q13: What does the JVM vtable look like for overriding?**
Each class has a vtable (array of method pointers). For Dog, the vtable slot for makeSound() points to Dog.makeSound(), not Animal.makeSound(). When a virtual method call is made, JVM dereferences the object's class reference, finds the vtable, looks up the method's slot, and calls that pointer. This lookup is O(1) but has indirection overhead (why devirtualization is a valuable JIT optimization).

**Q14: Can an abstract class have a constructor?**
Yes — and it must be called (via super()) by concrete subclasses. It cannot be called directly (no `new AbstractClass()`). The constructor initializes the abstract class's own fields.

**Q15: What is the Liskov Substitution Principle?**
Everywhere you use a parent class, you should be able to use any of its subclasses without breaking correctness. Square-extends-Rectangle is a classic violation: code that sets width and height independently breaks when given a Square. Good design: inheritance should model behavioral substitutability, not just structural similarity.

**Q16: What is the `final` method and why use it?**
A method that subclasses cannot override. Use when: (1) correctness depends on the implementation not being changed (e.g., template method calling primitives), (2) security-sensitive code (prevent subclass from weakening security checks), (3) performance (JIT can devirtualize final methods).

**Q17: Can a constructor be inherited?**
No. Constructors are not inherited. Each class must define its own constructors. The first statement of a child constructor must be `super(...)` or `this(...)`. If neither is written, compiler inserts `super()`.

**Q18: What is the difference between hiding and overriding?**
Overriding: instance methods, resolved at runtime based on actual type (polymorphism). Hiding: static methods/fields, resolved at compile time based on declared type. Hidden methods/fields are NOT polymorphic.

---

## Quick Reference

| Concept | Key Fact |
|---------|----------|
| extends | Single class inheritance only |
| Overriding | Same signature, runtime resolution, must be non-static |
| Overloading | Different params, compile-time resolution |
| @Override | Makes compiler verify — always use it |
| Dynamic dispatch | Actual type determines which override runs |
| Static methods | Hidden, not overridden; declared type wins |
| instanceof | Check before downcast to avoid ClassCastException |
| Covariant return | Child can return subtype of parent's return type |
| Abstract class | Has abstract methods; can't be instantiated |
| super() | Must be first in constructor; calls parent constructor |
| LSP | Subtype must be behaviorally substitutable for supertype |
| Constructor inheritance | NOT inherited; each class defines its own |
