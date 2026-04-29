// =============================================================================
// Chapter 21 - Design Patterns
// =============================================================================
// Run: javac DesignPatterns.java && java DesignPatterns
// =============================================================================

import java.util.*;
import java.util.function.*;
import java.util.stream.*;

public class DesignPatterns {

    public static void main(String[] args) {
        System.out.println("=== Chapter 21: Design Patterns ===\n");

        // Creational
        singletonDemo();
        builderDemo();
        factoryDemo();
        prototypeDemo();

        // Structural
        adapterDemo();
        decoratorDemo();
        facadeDemo();
        proxyDemo();
        compositeDemo();

        // Behavioral
        strategyDemo();
        observerDemo();
        commandDemo();
        templateMethodDemo();
    }

    // =========================================================================
    // CREATIONAL
    // =========================================================================

    // --- Singleton (Holder idiom) ---
    static class Logger {
        private final List<String> log = new ArrayList<>();
        private static class Holder { static final Logger INSTANCE = new Logger(); }
        private Logger() {}
        public static Logger getInstance() { return Holder.INSTANCE; }
        public void log(String msg) { log.add(msg); System.out.println("  [LOG] " + msg); }
        public List<String> getLog() { return Collections.unmodifiableList(log); }
    }

    static void singletonDemo() {
        System.out.println("--- Singleton ---");
        Logger a = Logger.getInstance();
        Logger b = Logger.getInstance();
        a.log("Application started");
        b.log("User logged in");
        System.out.println("  Same instance: " + (a == b));
        System.out.println("  Log size: " + a.getLog().size() + "\n");
    }

    // --- Builder ---
    static class Pizza {
        private final String crust, sauce;
        private final List<String> toppings;
        private final boolean extraCheese;

        private Pizza(Builder b) {
            crust = b.crust; sauce = b.sauce;
            toppings = List.copyOf(b.toppings); extraCheese = b.extraCheese;
        }

        @Override public String toString() {
            return "Pizza{crust=" + crust + ", sauce=" + sauce +
                   ", toppings=" + toppings + ", extraCheese=" + extraCheese + "}";
        }

        static class Builder {
            private String crust = "thin", sauce = "tomato";
            private final List<String> toppings = new ArrayList<>();
            private boolean extraCheese = false;

            Builder crust(String c)    { crust = c; return this; }
            Builder sauce(String s)    { sauce = s; return this; }
            Builder topping(String t)  { toppings.add(t); return this; }
            Builder extraCheese()      { extraCheese = true; return this; }
            Pizza build()              { return new Pizza(this); }
        }
    }

    static void builderDemo() {
        System.out.println("--- Builder ---");
        Pizza p1 = new Pizza.Builder().crust("thick").sauce("pesto")
                       .topping("mushrooms").topping("peppers").extraCheese().build();
        Pizza p2 = new Pizza.Builder().topping("cheese").build(); // defaults
        System.out.println("  " + p1);
        System.out.println("  " + p2 + "\n");
    }

    // --- Factory Method ---
    interface Notification { void send(String message); }
    static class EmailNotification implements Notification {
        public void send(String msg) { System.out.println("  [Email] " + msg); }
    }
    static class SMSNotification implements Notification {
        public void send(String msg) { System.out.println("  [SMS]   " + msg); }
    }
    static class PushNotification implements Notification {
        public void send(String msg) { System.out.println("  [Push]  " + msg); }
    }

    static Notification createNotification(String type) {
        return switch (type.toLowerCase()) {
            case "email" -> new EmailNotification();
            case "sms"   -> new SMSNotification();
            case "push"  -> new PushNotification();
            default      -> throw new IllegalArgumentException("Unknown type: " + type);
        };
    }

    static void factoryDemo() {
        System.out.println("--- Factory Method ---");
        for (String type : List.of("email", "sms", "push")) {
            createNotification(type).send("Hello from factory!");
        }
        System.out.println();
    }

    // --- Prototype ---
    static class Config implements Cloneable {
        Map<String, String> settings;
        Config(Map<String, String> settings) { this.settings = new HashMap<>(settings); }
        public Config clone() { return new Config(settings); } // deep copy

        void set(String key, String val) { settings.put(key, val); }
        @Override public String toString() { return new TreeMap<>(settings).toString(); }
    }

    static void prototypeDemo() {
        System.out.println("--- Prototype ---");
        Config base = new Config(Map.of("host", "localhost", "port", "5432", "db", "prod"));
        Config testConfig = base.clone();
        testConfig.set("db", "test");
        testConfig.set("host", "test-server");

        System.out.println("  Base:   " + base);
        System.out.println("  Clone:  " + testConfig);
        System.out.println("  Same?   " + (base == testConfig) + "\n");
    }

    // =========================================================================
    // STRUCTURAL
    // =========================================================================

    // --- Adapter ---
    interface CloudStorage { void upload(byte[] data, String key); }
    static class S3Client { void putObject(String bucket, String key, byte[] bytes) {
        System.out.println("  [S3] put s3://" + bucket + "/" + key + " (" + bytes.length + " bytes)");
    }}
    static class S3Adapter implements CloudStorage {
        private final S3Client s3;
        private final String bucket;
        S3Adapter(S3Client s3, String bucket) { this.s3 = s3; this.bucket = bucket; }
        public void upload(byte[] data, String key) { s3.putObject(bucket, key, data); }
    }

    static void adapterDemo() {
        System.out.println("--- Adapter ---");
        CloudStorage storage = new S3Adapter(new S3Client(), "my-bucket");
        storage.upload("hello world".getBytes(), "docs/readme.txt");
        System.out.println();
    }

    // --- Decorator ---
    interface TextTransformer { String transform(String input); }

    static TextTransformer trim()                           { return String::strip; }
    static TextTransformer upper()                            { return String::toUpperCase; }
    static TextTransformer prefix(String pfx)                 { return s -> pfx + s; }
    static TextTransformer suffix(String sfx)                 { return s -> s + sfx; }
    static TextTransformer chain(TextTransformer... ts) {
        return input -> { String s = input; for (TextTransformer t : ts) s = t.transform(s); return s; };
    }

    static void decoratorDemo() {
        System.out.println("--- Decorator (functional style) ---");
        TextTransformer pipeline = chain(trim(), upper(), prefix("["), suffix("]"));
        System.out.println("  Input:  '   hello world   '");
        System.out.println("  Output: '" + pipeline.transform("   hello world   ") + "'\n");
    }

    // --- Facade ---
    static class InventoryService { void reserve(String item) { System.out.println("  [Inv]  Reserved: " + item); } }
    static class PaymentService   { void charge(double amt)   { System.out.println("  [Pay]  Charged:  $" + amt); } }
    static class ShippingService  { void schedule(String item){ System.out.println("  [Ship] Scheduled: " + item); } }

    static class OrderFacade {
        private final InventoryService inv = new InventoryService();
        private final PaymentService   pay = new PaymentService();
        private final ShippingService  ship= new ShippingService();

        void placeOrder(String item, double price) {
            System.out.println("  Placing order for: " + item);
            inv.reserve(item);
            pay.charge(price);
            ship.schedule(item);
        }
    }

    static void facadeDemo() {
        System.out.println("--- Facade ---");
        new OrderFacade().placeOrder("Widget Pro", 29.99);
        System.out.println();
    }

    // --- Virtual Proxy (lazy initialisation) ---
    interface Report { String generate(); }
    static class HeavyReport implements Report {
        HeavyReport() { System.out.println("  [Proxy] Loading expensive report..."); }
        public String generate() { return "<report data>"; }
    }
    static class LazyReportProxy implements Report {
        private HeavyReport real;
        public String generate() {
            if (real == null) real = new HeavyReport();
            return real.generate();
        }
    }

    static void proxyDemo() {
        System.out.println("--- Proxy (Lazy Init) ---");
        Report report = new LazyReportProxy();
        System.out.println("  Proxy created — report NOT loaded yet");
        System.out.println("  First access: " + report.generate());
        System.out.println("  Second access (cached): " + report.generate() + "\n");
    }

    // --- Composite (File System) ---
    interface FileSystemNode { long size(); void print(String indent); }
    record FileNode(String name, long bytes) implements FileSystemNode {
        public long size() { return bytes; }
        public void print(String indent) { System.out.println(indent + "📄 " + name + " (" + bytes + "B)"); }
    }
    static class DirectoryNode implements FileSystemNode {
        private final String name;
        private final List<FileSystemNode> children = new ArrayList<>();
        DirectoryNode(String name) { this.name = name; }
        void add(FileSystemNode n) { children.add(n); }
        public long size() { return children.stream().mapToLong(FileSystemNode::size).sum(); }
        public void print(String indent) {
            System.out.println(indent + "📁 " + name + " (" + size() + "B total)");
            children.forEach(c -> c.print(indent + "  "));
        }
    }

    static void compositeDemo() {
        System.out.println("--- Composite (File System) ---");
        DirectoryNode root = new DirectoryNode("root");
        DirectoryNode src  = new DirectoryNode("src");
        src.add(new FileNode("Main.java", 2048));
        src.add(new FileNode("Utils.java", 1024));
        DirectoryNode test = new DirectoryNode("test");
        test.add(new FileNode("MainTest.java", 512));
        root.add(src);
        root.add(test);
        root.add(new FileNode("pom.xml", 256));
        root.print("");
        System.out.println("  Total: " + root.size() + " bytes\n");
    }

    // =========================================================================
    // BEHAVIORAL
    // =========================================================================

    // --- Strategy ---
    record Employee(String name, String dept, double salary) {}

    static void strategyDemo() {
        System.out.println("--- Strategy (Comparator) ---");
        List<Employee> emps = List.of(
            new Employee("Dave", "HR", 60000),
            new Employee("Alice", "Eng", 95000),
            new Employee("Bob", "Mkt", 70000));

        Map<String, Comparator<Employee>> strategies = Map.of(
            "by name",   Comparator.comparing(Employee::name),
            "by salary", Comparator.comparingDouble(Employee::salary).reversed());

        strategies.forEach((label, cmp) -> {
            System.out.println("  Sorted " + label + ":");
            emps.stream().sorted(cmp)
                .forEach(e -> System.out.printf("    %-8s %.0f%n", e.name(), e.salary()));
        });
        System.out.println();
    }

    // --- Observer ---
    interface EventListener { void onEvent(String type, Object data); }
    static class EventBus {
        private final Map<String, List<EventListener>> listeners = new HashMap<>();
        void on(String type, EventListener l) { listeners.computeIfAbsent(type, k -> new ArrayList<>()).add(l); }
        void emit(String type, Object data) {
            listeners.getOrDefault(type, List.of()).forEach(l -> l.onEvent(type, data));
        }
    }

    static void observerDemo() {
        System.out.println("--- Observer (Event Bus) ---");
        EventBus bus = new EventBus();
        bus.on("login",  (t, d) -> System.out.println("  [Audit] " + t + ": " + d));
        bus.on("login",  (t, d) -> System.out.println("  [Email] Welcome back, " + d));
        bus.on("logout", (t, d) -> System.out.println("  [Audit] " + t + ": " + d));

        bus.emit("login",  "alice");
        bus.emit("login",  "bob");
        bus.emit("logout", "alice");
        System.out.println();
    }

    // --- Command with Undo ---
    interface Command { void execute(); void undo(); }
    static class TextEditor {
        private final StringBuilder text = new StringBuilder();
        private final Deque<Command> history = new ArrayDeque<>();

        void execute(Command cmd) { cmd.execute(); history.push(cmd); }
        void undo() { if (!history.isEmpty()) history.pop().undo(); }
        String getText() { return text.toString(); }

        Command appendCommand(String s) {
            return new Command() {
                public void execute() { text.append(s); }
                public void undo()    { text.delete(text.length() - s.length(), text.length()); }
            };
        }
    }

    static void commandDemo() {
        System.out.println("--- Command (Text Editor with Undo) ---");
        TextEditor editor = new TextEditor();
        editor.execute(editor.appendCommand("Hello"));
        editor.execute(editor.appendCommand(", "));
        editor.execute(editor.appendCommand("World!"));
        System.out.println("  Text:        " + editor.getText());
        editor.undo();
        System.out.println("  After undo:  " + editor.getText());
        editor.undo();
        System.out.println("  After undo2: " + editor.getText() + "\n");
    }

    // --- Template Method ---
    static abstract class DataExporter {
        // Template method — skeleton
        final void export() {
            List<?> data = fetchData();
            String formatted = format(data);
            write(formatted);
        }
        abstract List<?> fetchData();
        abstract String format(List<?> data);
        void write(String output) { System.out.println("  [Write] " + output); }
    }

    static class CsvExporter extends DataExporter {
        List<?> fetchData() { return List.of("Alice,90000", "Bob,70000"); }
        String format(List<?> data) { return "name,salary\n" + data.stream().map(Object::toString).collect(java.util.stream.Collectors.joining("\n")); }
    }

    static class JsonExporter extends DataExporter {
        List<?> fetchData() { return List.of(Map.of("name","Alice","salary",90000)); }
        String format(List<?> data) { return data.toString().replace("{", "{\"").replace("=", "\":\"").replace(", ", "\",\"").replace("}", "\"}"); }
    }

    static void templateMethodDemo() {
        System.out.println("--- Template Method ---");
        System.out.println("  CSV export:");
        new CsvExporter().export();
        System.out.println("  JSON export:");
        new JsonExporter().export();
        System.out.println();
    }
}
