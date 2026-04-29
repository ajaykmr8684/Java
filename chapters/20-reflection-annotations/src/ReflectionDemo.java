// =============================================================================
// Chapter 20 - Reflection & Annotations
// =============================================================================
// Run: javac ReflectionDemo.java && java ReflectionDemo
// =============================================================================

import java.lang.annotation.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.stream.*;

public class ReflectionDemo {

    // =========================================================================
    // Custom annotations
    // =========================================================================
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.FIELD, ElementType.METHOD})
    @interface NotNull { String message() default "must not be null"; }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    @interface MaxLength { int value() default 255; }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    @interface Test {
        String description() default "";
        boolean expected() default true;
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    @interface Log {}

    // =========================================================================
    // Sample domain classes
    // =========================================================================
    static class Employee {
        @NotNull private String name;
        @MaxLength(100) private String email;
        private double salary;
        private final int id;

        Employee(int id, String name, String email, double salary) {
            this.id = id; this.name = name; this.email = email; this.salary = salary;
        }

        @Log
        public double getSalary() { return salary; }

        @Log
        public void giveRaise(double amount) { salary += amount; }

        private void secretMethod() { System.out.println("  [secret] you found me!"); }
    }

    // =========================================================================
    public static void main(String[] args) throws Exception {
        System.out.println("=== Chapter 20: Reflection & Annotations ===\n");

        inspectClass();
        readAndWriteFields();
        invokePrivateMethod();
        demonstrateAnnotationProcessor();
        demonstrateMiniTestRunner();
        demonstrateDynamicProxy();
        demonstrateJsonSerializer();
    }

    // -------------------------------------------------------------------------
    static void inspectClass() {
        System.out.println("--- Class Inspection ---");
        Class<?> c = Employee.class;

        System.out.println("  Name:          " + c.getName());
        System.out.println("  SimpleName:    " + c.getSimpleName());
        System.out.println("  Superclass:    " + c.getSuperclass().getSimpleName());
        System.out.println("  Interfaces:    " + Arrays.toString(c.getInterfaces()));

        System.out.println("  Declared fields:");
        for (Field f : c.getDeclaredFields()) {
            System.out.printf("    %-20s %-10s %s%n",
                f.getName(), f.getType().getSimpleName(),
                Modifier.toString(f.getModifiers()));
        }

        System.out.println("  Declared methods:");
        for (Method m : c.getDeclaredMethods()) {
            System.out.printf("    %-20s params=%-20s returns=%s%n",
                m.getName(),
                Arrays.stream(m.getParameterTypes())
                      .map(Class::getSimpleName).collect(Collectors.joining(",")),
                m.getReturnType().getSimpleName());
        }
        System.out.println();
    }

    // -------------------------------------------------------------------------
    static void readAndWriteFields() throws Exception {
        System.out.println("--- Read/Write Private Fields ---");
        Employee emp = new Employee(1, "Alice", "alice@example.com", 90000);

        // Read all declared fields
        for (Field f : Employee.class.getDeclaredFields()) {
            f.setAccessible(true);
            System.out.printf("  %-8s = %s%n", f.getName(), f.get(emp));
        }

        // Modify private field
        Field salaryField = Employee.class.getDeclaredField("salary");
        salaryField.setAccessible(true);
        System.out.println("  Before: salary = " + salaryField.get(emp));
        salaryField.set(emp, 110000.0);
        System.out.println("  After:  salary = " + salaryField.get(emp) + "\n");
    }

    // -------------------------------------------------------------------------
    static void invokePrivateMethod() throws Exception {
        System.out.println("--- Invoke Private Method ---");
        Employee emp = new Employee(1, "Alice", null, 90000);
        Method secret = Employee.class.getDeclaredMethod("secretMethod");
        secret.setAccessible(true);
        secret.invoke(emp);
        System.out.println();
    }

    // -------------------------------------------------------------------------
    // Simulated annotation-based validator
    static void demonstrateAnnotationProcessor() throws Exception {
        System.out.println("--- Annotation Validator (@NotNull, @MaxLength) ---");

        Employee valid   = new Employee(1, "Alice", "alice@example.com", 90000);
        Employee invalid = new Employee(2, null, "b".repeat(200), 70000); // null name, too-long email

        System.out.println("  Validating valid employee:");
        validate(valid);

        System.out.println("  Validating invalid employee:");
        validate(invalid);
        System.out.println();
    }

    static void validate(Object obj) throws IllegalAccessException {
        for (Field f : obj.getClass().getDeclaredFields()) {
            f.setAccessible(true);
            Object value = f.get(obj);

            if (f.isAnnotationPresent(NotNull.class) && value == null) {
                System.out.println("  FAIL: field '" + f.getName() + "' — " +
                    f.getAnnotation(NotNull.class).message());
            }

            if (f.isAnnotationPresent(MaxLength.class) && value instanceof String s) {
                int max = f.getAnnotation(MaxLength.class).value();
                if (s.length() > max) {
                    System.out.println("  FAIL: field '" + f.getName() + "' exceeds maxLength " + max
                        + " (actual: " + s.length() + ")");
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Mini test runner — finds @Test methods and invokes them
    static class SampleTests {
        @Test(description = "1+1 should equal 2")
        public boolean addition() { return 1 + 1 == 2; }

        @Test(description = "string comparison")
        public boolean strings() { return "hello".equals("hello"); }

        @Test(description = "intentional failure", expected = false)
        public boolean failing() { return 1 == 2; }  // expected=false means this is expected to fail
    }

    static void demonstrateMiniTestRunner() throws Exception {
        System.out.println("--- Mini @Test Runner ---");
        Object testInstance = new SampleTests();
        int pass = 0, fail = 0;

        for (Method m : SampleTests.class.getDeclaredMethods()) {
            if (!m.isAnnotationPresent(Test.class)) continue;
            Test ann = m.getAnnotation(Test.class);

            boolean result = (boolean) m.invoke(testInstance);
            boolean passed = (result == ann.expected());
            if (passed) pass++; else fail++;

            System.out.printf("  [%s] %s — %s%n",
                passed ? "PASS" : "FAIL",
                m.getName(),
                ann.description());
        }
        System.out.printf("  Results: %d passed, %d failed%n%n", pass, fail);
    }

    // -------------------------------------------------------------------------
    // Dynamic Proxy — log every method call
    interface Service {
        String fetchUser(int id);
        void save(String data);
    }

    static class RealService implements Service {
        @Override public String fetchUser(int id) { return "User-" + id; }
        @Override public void save(String data) { /* save to DB */ }
    }

    static void demonstrateDynamicProxy() throws Exception {
        System.out.println("--- JDK Dynamic Proxy (logging all calls) ---");
        Service real = new RealService();

        Service proxy = (Service) Proxy.newProxyInstance(
            Service.class.getClassLoader(),
            new Class[]{Service.class},
            (proxyObj, method, methodArgs) -> {
                long start = System.nanoTime();
                Object result = method.invoke(real, methodArgs);
                long elapsed = System.nanoTime() - start;
                System.out.printf("  [LOG] %s(%s) → %s  (%.3f ms)%n",
                    method.getName(),
                    Arrays.toString(methodArgs),
                    result,
                    elapsed / 1e6);
                return result;
            });

        proxy.fetchUser(42);
        proxy.save("important data");
        System.out.println();
    }

    // -------------------------------------------------------------------------
    // Simple JSON serializer using reflection
    static void demonstrateJsonSerializer() throws Exception {
        System.out.println("--- Reflection-based JSON Serializer ---");
        Employee emp = new Employee(1, "Alice", "alice@example.com", 95000.50);
        System.out.println("  " + toJson(emp));
        System.out.println();
    }

    static String toJson(Object obj) throws IllegalAccessException {
        StringBuilder sb = new StringBuilder("{");
        Field[] fields = obj.getClass().getDeclaredFields();
        for (int i = 0; i < fields.length; i++) {
            Field f = fields[i];
            f.setAccessible(true);
            Object value = f.get(obj);
            sb.append("\"").append(f.getName()).append("\":");
            if (value == null) {
                sb.append("null");
            } else if (value instanceof String s) {
                sb.append("\"").append(s.replace("\"", "\\\"")).append("\"");
            } else {
                sb.append(value);
            }
            if (i < fields.length - 1) sb.append(",");
        }
        return sb.append("}").toString();
    }
}
