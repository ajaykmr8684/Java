# Chapter 21 — Design Patterns

## Background & Why

Design patterns are reusable solutions to commonly occurring software design problems. Formalized by the "Gang of Four" (GoF) in their 1994 book *Design Patterns: Elements of Reusable Object-Oriented Software*, they provide a shared vocabulary for developers.

**Three categories**:
1. **Creational** — Object creation
2. **Structural** — Object composition
3. **Behavioral** — Object communication

Interviewers love design patterns because they reveal whether you can write maintainable, extensible code beyond just making things work.

---

## Creational Patterns

### 1. Singleton
Ensures only one instance of a class exists.
```java
// Thread-safe via holder idiom
class AppConfig {
    private static class Holder {
        static final AppConfig INSTANCE = new AppConfig();
    }
    private AppConfig() {}
    public static AppConfig getInstance() { return Holder.INSTANCE; }
}
```
**When**: Logging, config, connection pools, thread pools.
**Pitfall**: Hidden global state; hard to test; breaks with multiple ClassLoaders.

### 2. Factory Method
Defines an interface for creating objects, letting subclasses decide which class to instantiate.
```java
interface Shape { void draw(); }
class Circle implements Shape { public void draw() { System.out.println("○"); } }
class Square implements Shape { public void draw() { System.out.println("□"); } }

abstract class ShapeFactory { abstract Shape createShape(); }
class CircleFactory extends ShapeFactory { Shape createShape() { return new Circle(); } }
```

### 3. Abstract Factory
Creates families of related objects.
```java
interface Button { void click(); }
interface TextField { void type(); }

interface UIFactory {
    Button createButton();
    TextField createTextField();
}
class MacUIFactory implements UIFactory { /* Mac-style components */ }
class WindowsUIFactory implements UIFactory { /* Windows-style components */ }
```

### 4. Builder
Constructs complex objects step by step.
```java
class Pizza {
    private final String crust, sauce;
    private final List<String> toppings;
    private Pizza(Builder b) { crust=b.crust; sauce=b.sauce; toppings=b.toppings; }

    static class Builder {
        String crust = "thin", sauce = "tomato";
        List<String> toppings = new ArrayList<>();
        Builder crust(String c) { crust = c; return this; }
        Builder topping(String t) { toppings.add(t); return this; }
        Pizza build() { return new Pizza(this); }
    }
}
Pizza p = new Pizza.Builder().crust("thick").topping("cheese").topping("peppers").build();
```

### 5. Prototype
Creates objects by cloning an existing object.
```java
class Config implements Cloneable {
    Map<String, String> settings = new HashMap<>();
    public Config clone() {
        Config copy = new Config();
        copy.settings = new HashMap<>(settings); // deep copy
        return copy;
    }
}
```

---

## Structural Patterns

### 6. Adapter
Converts an interface into one clients expect.
```java
interface LegacyPrinter { void printLegacy(String text); }
class ModernPrinter { void print(String text) { System.out.println(text); } }

class PrinterAdapter implements LegacyPrinter {
    private final ModernPrinter modern;
    PrinterAdapter(ModernPrinter m) { modern = m; }
    public void printLegacy(String text) { modern.print("[Adapted] " + text); }
}
```

### 7. Decorator
Adds behavior to objects dynamically without subclassing.
```java
interface Coffee { String getDescription(); double getCost(); }
class SimpleCoffee implements Coffee {
    public String getDescription() { return "Coffee"; }
    public double getCost() { return 1.00; }
}
class MilkDecorator implements Coffee {
    private final Coffee coffee;
    MilkDecorator(Coffee c) { coffee = c; }
    public String getDescription() { return coffee.getDescription() + ", Milk"; }
    public double getCost() { return coffee.getCost() + 0.25; }
}
// Usage: new MilkDecorator(new SugarDecorator(new SimpleCoffee()))
```
**Real-world**: `java.io` — `BufferedInputStream(new FileInputStream(...))`.

### 8. Facade
Provides a simple interface to a complex subsystem.
```java
class OrderFacade {
    private InventoryService inv = new InventoryService();
    private PaymentService pay = new PaymentService();
    private ShippingService ship = new ShippingService();

    public void placeOrder(String item, double amount) {
        inv.reserve(item);
        pay.charge(amount);
        ship.schedule(item);
    }
}
```

### 9. Proxy
Controls access to another object.
```java
interface Image { void display(); }
class RealImage implements Image {
    RealImage(String name) { System.out.println("Loading " + name); }
    public void display() { System.out.println("Displaying"); }
}
class LazyImageProxy implements Image {
    private RealImage real; private final String name;
    LazyImageProxy(String n) { name = n; }
    public void display() {
        if (real == null) real = new RealImage(name);  // lazy init
        real.display();
    }
}
```

### 10. Composite
Treats individual objects and compositions uniformly.
```java
interface FileSystem { void print(String indent); }
class File implements FileSystem { ... }
class Directory implements FileSystem {
    List<FileSystem> children = new ArrayList<>();
    public void print(String indent) {
        children.forEach(c -> c.print(indent + "  "));
    }
}
```

---

## Behavioral Patterns

### 11. Strategy
Defines a family of algorithms, encapsulates each, makes them interchangeable.
```java
interface SortStrategy { void sort(int[] arr); }
class BubbleSort implements SortStrategy { ... }
class QuickSort implements SortStrategy { ... }

class Sorter {
    private SortStrategy strategy;
    Sorter(SortStrategy s) { strategy = s; }
    void sort(int[] arr) { strategy.sort(arr); }
}
```
**Real-world**: `Comparator`, `Collections.sort`.

### 12. Observer
One-to-many dependency: when one object changes state, all dependents are notified.
```java
interface Observer { void update(String event); }
class EventBus {
    private final List<Observer> observers = new ArrayList<>();
    void subscribe(Observer o) { observers.add(o); }
    void publish(String event) { observers.forEach(o -> o.update(event)); }
}
```
**Real-world**: Swing listeners, Spring Events, RxJava.

### 13. Command
Encapsulates a request as an object.
```java
interface Command { void execute(); void undo(); }
class TextEditor {
    StringBuilder text = new StringBuilder();
    Deque<Command> history = new ArrayDeque<>();

    void execute(Command cmd) { cmd.execute(); history.push(cmd); }
    void undo() { if (!history.isEmpty()) history.pop().undo(); }
}
```

### 14. Template Method
Defines algorithm skeleton in base class; subclasses fill in specific steps.
```java
abstract class DataProcessor {
    final void process() { readData(); processData(); writeData(); }
    abstract void readData();
    abstract void processData();
    void writeData() { System.out.println("Writing..."); }  // default
}
```

### 15. Iterator
Provides sequential access to elements without exposing internal representation.
Java's `Iterable` + `Iterator` are the canonical implementation.

---

## Interview Q&A

**Q1: What is the difference between Factory Method and Abstract Factory?**
> Factory Method has one creation method for one product; subclasses decide the type. Abstract Factory creates a *family* of related products; you swap the entire factory to change the product family (e.g., Mac vs Windows UI).

**Q2: When would you use Builder vs constructor?**
> Builder when an object has many optional parameters (avoids telescoping constructors), needs to be immutable, or needs validation before construction. For 2-3 required parameters, a constructor is fine.

**Q3: What is the difference between Decorator and Proxy?**
> Both wrap another object. Decorator *adds* behavior transparently, often chained. Proxy *controls access* — for lazy init, security, caching, or remote delegation. The intent differs, not necessarily the structure.

**Q4: Can you give a Java standard library example of each pattern?**
> - Singleton: `Runtime.getRuntime()`, `System.out`
> - Factory: `Calendar.getInstance()`, `NumberFormat.getCurrencyInstance()`
> - Builder: `StringBuilder`, `Stream.Builder`, `HttpClient.newBuilder()`
> - Decorator: `BufferedInputStream`, `Collections.unmodifiableList()`
> - Proxy: `java.lang.reflect.Proxy`
> - Iterator: `java.util.Iterator`
> - Observer: `java.util.Observer` (deprecated), Swing listeners
> - Strategy: `Comparator`, `java.util.function` interfaces
> - Composite: `javax.swing.JComponent`

**Q5: What is SOLID and how do design patterns relate?**
> SOLID principles (SRP, OCP, LSP, ISP, DIP) are guidelines; patterns are solutions. Patterns often embody SOLID — e.g., Strategy embodies OCP (open for extension, closed for modification), Facade embodies DIP.

**Q6: What is the Singleton anti-pattern?**
> Singletons introduce hidden global state, make unit testing hard (can't easily swap implementations), and couple classes to a specific instance. Prefer dependency injection — pass the object as a constructor parameter.

**Q7: How does Strategy differ from State?**
> Both use delegation. Strategy changes the algorithm based on external choice; the object doesn't change itself. State changes behavior based on internal state transition — the object manages its own state changes.

---

## Challenges

1. **Builder**: Implement a `QueryBuilder` for SQL SELECT with chained `.from()`, `.where()`, `.orderBy()`, `.limit()`.
2. **Observer**: Build a simple event bus where subscribers can register/unregister and events are published.
3. **Decorator**: Implement a text transformer pipeline: trim → uppercase → add-prefix — all as chained decorators.
4. **Strategy**: Sort a list of employees by name, salary, or department using interchangeable `Comparator` strategies.
5. **Command with undo**: Implement a simple text editor with add-text/delete-text commands and an undo stack.
6. **Composite**: Build a file system tree with files and directories; compute total size recursively.
7. **Factory + Registry**: Implement a `ShapeRegistry` where new shape factories can be registered by name and created dynamically.
