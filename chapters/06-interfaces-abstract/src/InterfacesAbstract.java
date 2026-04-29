// =============================================================================
// Chapter 06 - Interfaces & Abstract Classes
// =============================================================================
// Run: javac InterfacesAbstract.java && java InterfacesAbstract
// =============================================================================

import java.util.*;

public class InterfacesAbstract {

    public static void main(String[] args) {
        System.out.println("=== Chapter 06: Interfaces & Abstract Classes ===\n");

        demonstrateMultipleInterfaces();
        demonstrateDefaultMethodConflict();
        demonstrateFunctionalInterface();
        demonstratePluginSystem();
        demonstrateAbstractClass();
        demonstrateSealedInterface();
    }

    // -------------------------------------------------------------------------
    // Challenge #1: Duck implements both Flyable and Swimmable
    // -------------------------------------------------------------------------
    static void demonstrateMultipleInterfaces() {
        System.out.println("--- Multiple Interface Implementation ---");
        DuckBird duck = new DuckBird("Donald");
        duck.fly();
        duck.swim();
        duck.speak();

        // Polymorphism through different interface references
        Flyable   flyer   = duck;
        Swimmable swimmer = duck;
        flyer.fly();      // same object, Flyable reference
        swimmer.swim();   // same object, Swimmable reference
        System.out.println();
    }

    // -------------------------------------------------------------------------
    // Challenge #3: Default method conflict resolution
    // -------------------------------------------------------------------------
    static void demonstrateDefaultMethodConflict() {
        System.out.println("--- Default Method Conflict Resolution ---");
        Amphibian a = new Amphibian();
        a.move();  // resolves conflict by overriding and choosing one explicitly
        System.out.println();
    }

    // -------------------------------------------------------------------------
    // Challenge #2: Functional interface with lambda
    // -------------------------------------------------------------------------
    static void demonstrateFunctionalInterface() {
        System.out.println("--- Functional Interface & Lambda ---");

        // Our custom functional interface used as lambda
        Transformer<String, Integer> lengthOf = s -> s.length();
        Transformer<Integer, String> repeated = n -> "*".repeat(n);

        List<String> words = Arrays.asList("hello", "java", "interview");
        System.out.println("Word lengths:");
        for (String w : words) {
            int len = lengthOf.transform(w);
            System.out.printf("  %-12s → %d → %s%n", w, len, repeated.transform(len));
        }
        System.out.println();
    }

    // -------------------------------------------------------------------------
    // Challenge #4: Plugin system via interfaces
    // -------------------------------------------------------------------------
    static void demonstratePluginSystem() {
        System.out.println("--- Plugin System ---");
        List<Plugin> plugins = Arrays.asList(
            new LoggingPlugin(),
            new MetricsPlugin(),
            new CachePlugin()
        );
        PluginRunner runner = new PluginRunner(plugins);
        runner.run("process_order");
        System.out.println();
    }

    // -------------------------------------------------------------------------
    // Abstract class shared base implementation
    // -------------------------------------------------------------------------
    static void demonstrateAbstractClass() {
        System.out.println("--- Abstract Class: Logger hierarchy ---");
        AbstractLogger[] loggers = {
            new ConsoleLogger("[INFO]"),
            new FileLogger("[DEBUG]", "app.log")
        };
        for (AbstractLogger logger : loggers) {
            logger.log("Application started");
        }
        System.out.println();
    }

    // -------------------------------------------------------------------------
    // Challenge #5: Sealed interface (Java 17+)
    // -------------------------------------------------------------------------
    static void demonstrateSealedInterface() {
        System.out.println("--- Sealed Interface: Result<T> ---");
        Result<Integer> ok  = new Success<>(42);
        Result<Integer> err = new Failure<>("Division by zero");

        processResult(ok);
        processResult(err);
        System.out.println();
    }

    static void processResult(Result<?> result) {
        // Pattern matching switch — exhaustive because sealed
        String msg = switch (result) {
            case Success<?> s -> "Success: " + s.value();
            case Failure<?> f -> "Error: " + f.error();
        };
        System.out.println(msg);
    }
}

// =============================================================================
// Interfaces
// =============================================================================

interface Flyable {
    void fly();
    default String getMode() { return "flying"; }
}

interface Swimmable {
    void swim();
    default String getMode() { return "swimming"; }  // same name as Flyable.getMode()
}

// Challenge #1: DuckBird implements both
class DuckBird implements Flyable, Swimmable {
    private final String name;
    DuckBird(String name) { this.name = name; }

    @Override public void fly()  { System.out.println(name + " is flying!"); }
    @Override public void swim() { System.out.println(name + " is swimming!"); }
    public void speak()          { System.out.println(name + " quacks!"); }
    // MUST override to resolve ambiguous default from Flyable and Swimmable
    @Override public String getMode() { return "flying+swimming"; }
}

// Challenge #3: Amphibian — two interfaces with same default method name
interface LandMover  { default void move() { System.out.println("Moving on land"); } }
interface WaterMover { default void move() { System.out.println("Moving in water"); } }

class Amphibian implements LandMover, WaterMover {
    // MUST override to resolve conflict
    @Override
    public void move() {
        LandMover.super.move();   // explicitly choose LandMover's default
        WaterMover.super.move();  // can also call WaterMover's default
    }
}

// =============================================================================
// Functional Interface (Challenge #2)
// =============================================================================
@FunctionalInterface
interface Transformer<I, O> {
    O transform(I input);
    // Can still have default and static methods:
    default <R> Transformer<I, R> andThen(Transformer<O, R> after) {
        return input -> after.transform(this.transform(input));
    }
}

// =============================================================================
// Plugin system (Challenge #4)
// =============================================================================
interface Plugin {
    String name();
    void execute(String context);
    default void onLoad()   { System.out.println("  Plugin loaded: " + name()); }
    default void onUnload() { System.out.println("  Plugin unloaded: " + name()); }
}

class LoggingPlugin implements Plugin {
    @Override public String name() { return "LoggingPlugin"; }
    @Override public void execute(String ctx) { System.out.println("  [Log] Executing: " + ctx); }
}

class MetricsPlugin implements Plugin {
    @Override public String name() { return "MetricsPlugin"; }
    @Override public void execute(String ctx) { System.out.println("  [Metrics] Recording: " + ctx); }
}

class CachePlugin implements Plugin {
    @Override public String name() { return "CachePlugin"; }
    @Override public void execute(String ctx) { System.out.println("  [Cache] Checking cache for: " + ctx); }
}

class PluginRunner {
    private final List<Plugin> plugins;
    PluginRunner(List<Plugin> plugins) {
        this.plugins = plugins;
        plugins.forEach(Plugin::onLoad);
    }
    void run(String context) {
        System.out.println("Running plugins for context: " + context);
        plugins.forEach(p -> p.execute(context));
    }
}

// =============================================================================
// Abstract Class: Logger (shared base + abstract write())
// =============================================================================
abstract class AbstractLogger {
    private final String prefix;
    AbstractLogger(String prefix) { this.prefix = prefix; }

    public void log(String message) {
        String formatted = "[" + prefix + "] " + message;
        write(formatted);
    }

    protected abstract void write(String formatted);
}

class ConsoleLogger extends AbstractLogger {
    ConsoleLogger(String prefix) { super(prefix); }
    @Override protected void write(String msg) { System.out.println("CONSOLE: " + msg); }
}

class FileLogger extends AbstractLogger {
    private final String filename;
    FileLogger(String prefix, String filename) {
        super(prefix);
        this.filename = filename;
    }
    @Override protected void write(String msg) {
        System.out.println("FILE(" + filename + "): " + msg);
    }
}

// =============================================================================
// Sealed Interface: Result<T> (Challenge #5, Java 17+)
// =============================================================================
sealed interface Result<T> permits Success, Failure { }

final class Success<T> implements Result<T> {
    private final T value;
    Success(T value) { this.value = value; }
    public T value() { return value; }
}

final class Failure<T> implements Result<T> {
    private final String error;
    Failure(String error) { this.error = error; }
    public String error() { return error; }
}
