// =============================================================================
// Chapter 05 - Inheritance & Polymorphism
// =============================================================================
// Run: javac Inheritance.java && java Inheritance
// =============================================================================

public class Inheritance {

    public static void main(String[] args) {
        System.out.println("=== Chapter 05: Inheritance & Polymorphism ===\n");

        demonstratePolymorphism();
        demonstrateMethodOverriding();
        demonstrateStaticHiding();
        demonstratePatternMatching();
        demonstrateAbstractClass();
        demonstrateFinal();
    }

    // -------------------------------------------------------------------------
    // Challenge #1: Polymorphic animal array
    // -------------------------------------------------------------------------
    static void demonstratePolymorphism() {
        System.out.println("--- Polymorphism: Same method, different behavior ---");
        Animal[] animals = {
            new Dog("Rex"),
            new Cat("Whiskers"),
            new Duck("Donald")
        };
        for (Animal a : animals) {
            a.speak(); // calls each subclass's override — dynamic dispatch
        }
        System.out.println();
    }

    // -------------------------------------------------------------------------
    // Method overriding nuances: super(), @Override, covariant return
    // -------------------------------------------------------------------------
    static void demonstrateMethodOverriding() {
        System.out.println("--- Method Overriding & super ---");
        Dog d = new Dog("Buddy");
        d.describe(); // calls Dog's describe which also calls super.describe()
        System.out.println();
    }

    // -------------------------------------------------------------------------
    // Static method hiding is NOT overriding — no polymorphism
    // -------------------------------------------------------------------------
    static void demonstrateStaticHiding() {
        System.out.println("--- Static Hiding vs Dynamic Dispatch ---");
        Vehicle v = new Car(); // reference type: Vehicle, runtime type: Car

        // instance method — dynamically dispatched → Car's impl
        v.startEngine();

        // static method — statically bound to reference type → Vehicle's impl
        Vehicle.describe();   // prints Vehicle description
        Car.describe();       // prints Car description — accessed via actual class name

        // This calls Vehicle.describe() NOT Car.describe() — reference type wins for static
        v.describe();         // same as Vehicle.describe() — misleading! avoid this style.
        System.out.println();
    }

    // -------------------------------------------------------------------------
    // instanceof with pattern matching (Java 16+)
    // -------------------------------------------------------------------------
    static void demonstratePatternMatching() {
        System.out.println("--- instanceof Pattern Matching (Java 16+) ---");
        Animal[] animals = { new Dog("Rex"), new Cat("Luna"), new Duck("Donald") };
        for (Animal a : animals) {
            if (a instanceof Dog dog) {
                System.out.println(dog.name + " fetches the ball!");
            } else if (a instanceof Cat cat) {
                System.out.println(cat.name + " ignores you.");
            } else if (a instanceof Duck duck) {
                System.out.println(duck.name + " waddles away.");
            }
        }
        System.out.println();
    }

    // -------------------------------------------------------------------------
    // Abstract class — polymorphism with area() (Challenge #2)
    // -------------------------------------------------------------------------
    static void demonstrateAbstractClass() {
        System.out.println("--- Abstract Class: Shape ---");
        Shape[] shapes = {
            new Circle(5),
            new RectangleShape(4, 6),
            new TriangleShape(3, 4, 5)
        };
        for (Shape s : shapes) {
            System.out.printf("%-20s area=%.2f  perimeter=%.2f%n",
                s.getClass().getSimpleName(), s.area(), s.perimeter());
        }
        System.out.println();
    }

    // -------------------------------------------------------------------------
    // final: sealed class, final method
    // -------------------------------------------------------------------------
    static void demonstrateFinal() {
        System.out.println("--- final keyword ---");
        // final local variable
        final int MAX = 100;
        // MAX = 200; // COMPILE ERROR

        // FinalClass cannot be subclassed
        FinalClass fc = new FinalClass(42);
        System.out.println("FinalClass value: " + fc.getValue());
        System.out.println("Cannot subclass FinalClass — try it and you'll see compile error\n");
    }
}

// =============================================================================
// Animal hierarchy — Challenge #1
// =============================================================================
abstract class Animal {
    String name;
    Animal(String name) { this.name = name; }

    abstract void speak();

    void describe() {
        System.out.println("I am an Animal named " + name);
    }
}

class Dog extends Animal {
    Dog(String name) { super(name); }

    @Override
    void speak() { System.out.println(name + " says: Woof!"); }

    void fetch() { System.out.println(name + " fetches the ball!"); }

    @Override
    void describe() {
        super.describe();          // calls Animal.describe()
        System.out.println("More specifically, I am a Dog");
    }
}

class Cat extends Animal {
    Cat(String name) { super(name); }
    @Override void speak() { System.out.println(name + " says: Meow!"); }
}

class Duck extends Animal {
    Duck(String name) { super(name); }
    @Override void speak() { System.out.println(name + " says: Quack!"); }
}

// =============================================================================
// Vehicle + Car — static hiding demonstration
// =============================================================================
class Vehicle {
    void startEngine() { System.out.println("Vehicle engine started"); }
    static void describe() { System.out.println("I am a Vehicle (static method)"); }
}

class Car extends Vehicle {
    @Override void startEngine() { System.out.println("Car engine started — vroom!"); }
    // This HIDES (not overrides) Vehicle.describe()
    static void describe() { System.out.println("I am a Car (static method)"); }
}

// =============================================================================
// Shape hierarchy — Challenge #2
// =============================================================================
abstract class Shape {
    abstract double area();
    abstract double perimeter();
}

class Circle extends Shape {
    double radius;
    Circle(double r) { radius = r; }
    @Override public double area()      { return Math.PI * radius * radius; }
    @Override public double perimeter() { return 2 * Math.PI * radius; }
}

class RectangleShape extends Shape {
    int w, h;
    RectangleShape(int w, int h) { this.w = w; this.h = h; }
    @Override public double area()      { return w * h; }
    @Override public double perimeter() { return 2 * (w + h); }
}

class TriangleShape extends Shape {
    double a, b, c; // sides
    TriangleShape(double a, double b, double c) { this.a = a; this.b = b; this.c = c; }
    @Override public double area() {
        double s = (a + b + c) / 2;  // Heron's formula
        return Math.sqrt(s * (s-a) * (s-b) * (s-c));
    }
    @Override public double perimeter() { return a + b + c; }
}

// =============================================================================
// FinalClass — cannot be extended (like String, Integer)
// =============================================================================
final class FinalClass {
    private final int value;
    FinalClass(int v) { value = v; }
    public int getValue() { return value; }

    public final void doSomething() {
        System.out.println("Cannot be overridden");
    }
}
