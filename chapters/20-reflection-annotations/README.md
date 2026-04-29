# Chapter 20 — Reflection & Annotations

---

## ELI5 — Explain Like You're 10

**Reflection** is like being able to look inside a magic box and see how it's built — what pieces it has, and even rearrange them at runtime, even if you didn't write the box.

**Annotations** are like sticky notes on your code. You put `@Test` on a method, and JUnit (the testing tool) reads the note and knows "oh, I should run this as a test."

---

## Reflection — Inspecting Code at Runtime

```java
import java.lang.reflect.*;

// Get Class object:
Class<String> stringClass = String.class;       // compile-time
Class<?> cls = obj.getClass();                  // from instance
Class<?> cls2 = Class.forName("java.lang.String"); // from name (dynamic)

// Inspect class:
cls.getName()                  // "java.lang.String"
cls.getSimpleName()            // "String"
cls.getPackageName()           // "java.lang"
cls.getSuperclass()            // Class<Object>
cls.getInterfaces()            // Serializable, Comparable, CharSequence
cls.getModifiers()             // int: Modifier.PUBLIC | Modifier.FINAL
Modifier.isPublic(cls.getModifiers())  // true
cls.isInterface()
cls.isEnum()
cls.isAnnotation()

// Fields:
Field[] publicFields = cls.getFields();         // public fields (incl. inherited)
Field[] allFields = cls.getDeclaredFields();    // all fields (this class only)
Field field = cls.getDeclaredField("value");    // specific field by name

field.getName()     // "value"
field.getType()     // char[].class
field.getModifiers()

// Access private field:
field.setAccessible(true);  // bypass access check (may require --add-opens in Java 9+)
Object value = field.get(obj);  // get field value
field.set(obj, newValue);       // set field value

// Methods:
Method[] methods = cls.getDeclaredMethods();
Method method = cls.getDeclaredMethod("length");  // by name (no params)
Method method2 = cls.getDeclaredMethod("substring", int.class, int.class);

method.getName()        // "length"
method.getReturnType()  // int.class
method.getParameterTypes()  // Class[] of param types
method.invoke(obj)          // invoke on obj (no args)
method.invoke(obj, 2, 5)    // invoke with args

// Constructors:
Constructor<?>[] constructors = cls.getDeclaredConstructors();
Constructor<?> cons = cls.getDeclaredConstructor(String.class);
Object instance = cons.newInstance("hello");  // create instance

// Quick instantiation (only works with no-arg constructor):
Object obj2 = cls.getDeclaredConstructor().newInstance();
```

---

## Practical Reflection — Use Cases

```java
// 1. Dependency Injection (simplified Spring-like):
class Container {
    <T> T create(Class<T> cls) throws Exception {
        // Find constructor annotated with @Inject:
        for (Constructor<?> c : cls.getDeclaredConstructors()) {
            if (c.isAnnotationPresent(Inject.class)) {
                Object[] args = Arrays.stream(c.getParameterTypes())
                    .map(t -> create(t))  // recursively create dependencies
                    .toArray();
                return cls.cast(c.newInstance(args));
            }
        }
        return cls.getDeclaredConstructor().newInstance();
    }
}

// 2. Object to Map (for logging/serialization):
Map<String, Object> objectToMap(Object obj) throws Exception {
    Map<String, Object> map = new HashMap<>();
    for (Field f : obj.getClass().getDeclaredFields()) {
        f.setAccessible(true);
        map.put(f.getName(), f.get(obj));
    }
    return map;
}

// 3. Deep equals (compare all fields):
boolean deepEquals(Object a, Object b) throws Exception {
    if (a.getClass() != b.getClass()) return false;
    for (Field f : a.getClass().getDeclaredFields()) {
        f.setAccessible(true);
        if (!Objects.equals(f.get(a), f.get(b))) return false;
    }
    return true;
}
```

---

## Annotations — Creating and Using

### Built-in Annotations

```java
@Override          // Verifies method overrides; compile error if it doesn't
@Deprecated        // Marks as outdated; compiler warns callers
@SuppressWarnings("unchecked")  // Suppress specific warnings
@FunctionalInterface  // Verify exactly one abstract method
@SafeVarargs       // Suppress heap pollution warnings on varargs methods
@Retention(...)    // Meta-annotation: when annotation is available
@Target(...)       // Meta-annotation: where annotation can be applied
@Inherited         // Meta-annotation: subclasses inherit this annotation
@Documented        // Meta-annotation: include in Javadoc
@Repeatable(...)   // Meta-annotation: can appear multiple times
```

### Creating Custom Annotations

```java
import java.lang.annotation.*;

// Define annotation:
@Retention(RetentionPolicy.RUNTIME)  // available at runtime (for reflection)
@Target({ElementType.METHOD, ElementType.TYPE})  // where it can be placed
@Documented
public @interface Loggable {
    String value() default "INFO";   // attribute with default
    String tag() default "";
}

// Retention policies:
// SOURCE: only in source code (e.g., @Override) — removed by compiler
// CLASS: in .class file but not loaded at runtime (default)
// RUNTIME: available at runtime via reflection (needed for most frameworks)

// Target element types:
// TYPE: class, interface, enum
// FIELD: field declaration
// METHOD: method declaration
// PARAMETER: formal parameter
// CONSTRUCTOR: constructor
// LOCAL_VARIABLE: local variable
// ANNOTATION_TYPE: annotation type
// PACKAGE: package declaration
// TYPE_USE (Java 8+): any use of a type

// Repeatable annotation (Java 8+):
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
@Repeatable(Roles.class)
public @interface Role {
    String value();
}

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Roles {
    Role[] value();
}

// Usage:
@Role("ADMIN")
@Role("USER")
void doSomething() { }
```

---

### Processing Annotations with Reflection

```java
// Check for annotation:
Method method = MyService.class.getMethod("doSomething");

if (method.isAnnotationPresent(Loggable.class)) {
    Loggable loggable = method.getAnnotation(Loggable.class);
    System.out.println("Log level: " + loggable.value());
}

// Get all annotations:
Annotation[] annotations = method.getAnnotations();  // incl. inherited
Annotation[] declared = method.getDeclaredAnnotations();  // this element only

// Repeatable annotations:
Role[] roles = method.getAnnotationsByType(Role.class);  // Java 8+

// Annotation on class fields:
for (Field f : MyClass.class.getDeclaredFields()) {
    if (f.isAnnotationPresent(Validate.class)) {
        Validate v = f.getAnnotation(Validate.class);
        // validate f.get(obj) according to v.minLength(), v.maxLength(), etc.
    }
}
```

---

## Annotation Processing at Compile Time

Java has Annotation Processors (APT) that run at compile time to generate code:

```java
// Add to pom.xml (Lombok example):
// Lombok uses annotations to generate boilerplate at compile time:
@Data    // generates: getters, setters, equals, hashCode, toString
@Builder // generates: Builder pattern
@AllArgsConstructor
@NoArgsConstructor
@Slf4j   // generates: private static final Logger log = ...
class Person {
    private String name;
    private int age;
    // Nothing else needed! Lombok generates everything.
}
```

Examples of compile-time annotation processors:
- **Lombok** — generates boilerplate
- **MapStruct** — generates type-safe mappers
- **Dagger** — generates dependency injection code
- **AutoValue** — generates immutable value classes

---

## Reflection and Security (Java 9+ Modules)

```java
// Java 9+ module system restricts reflection on private members:
// Without --add-opens: field.setAccessible(true) may throw InaccessibleObjectException

// In module-info.java:
module my.module {
    opens com.example.internal to framework.module;  // open for reflection
    exports com.example.api;                          // open for compilation
}

// Or JVM flag (for legacy code):
// --add-opens java.base/java.lang=ALL-UNNAMED
```

---

## Common Pitfalls

| Pitfall | Detail |
|---------|--------|
| Performance | Reflection is slow — cache Method/Field objects; don't reflect in hot loops |
| Type safety | setAccessible + set bypass type checks; ClassCastException at unexpected places |
| SecurityManager | Restricted environments may block setAccessible |
| Java 9+ modules | setAccessible requires module opens; use --add-opens as workaround |
| Null handling | getDeclaredMethod with wrong params throws NoSuchMethodException |
| Generic types erased | getType() on generic field returns raw type; use getGenericType() for Type |

---

## Interview Questions

### Basic

**Q1: What is reflection in Java?**
The ability to inspect and manipulate classes, methods, fields, and constructors at runtime. Via `java.lang.reflect` package. Used by: Spring (dependency injection), JUnit (test discovery), Jackson (JSON serialization), ORMs (column mapping).

**Q2: How do you get a `Class` object?**
Three ways: `ClassName.class` (compile-time), `object.getClass()` (from instance), `Class.forName("fully.qualified.ClassName")` (dynamic, can throw ClassNotFoundException).

**Q3: What is the difference between `getFields()` and `getDeclaredFields()`?**
`getFields()`: returns public fields of the class AND all inherited public fields. `getDeclaredFields()`: returns ALL fields (any access modifier) of THIS class only (no inherited). Similar distinction applies to getMethods/getDeclaredMethods, getConstructors/getDeclaredConstructors.

**Q4: What is `setAccessible(true)` used for?**
Bypasses Java's access control — allows accessing private/protected members via reflection. Required for private fields. In Java 9+, modules restrict this; may throw `InaccessibleObjectException` without proper module opens. Performance side note: accessible=true is slightly faster (skips access check).

**Q5: What is an annotation? How is it different from a comment?**
Annotation (`@NotNull`, `@Test`) is metadata in the code — read by tools at compile time or runtime. Comments are for humans only — ignored by compiler. Annotations can be processed programmatically: `method.getAnnotation(Test.class)`.

### Intermediate

**Q6: What are the three retention policies for annotations?**
`SOURCE`: only in source, removed by compiler (e.g., `@Override`). `CLASS`: in .class file but not loaded at runtime (rarely used). `RUNTIME`: available via reflection at runtime (required by most frameworks like Spring, JUnit).

**Q7: What is an annotation processor?**
Code that runs at compile time, reads annotations, and can generate new source files or validate code. Examples: Lombok (generates boilerplate from @Data), MapStruct (generates mappers from @Mapper). More efficient than runtime reflection (compile-time code gen).

**Q8: How do frameworks like Spring use reflection?**
Spring reads class metadata: finds @Component classes (for component scanning), finds @Autowired fields/constructors (for injection), creates proxy classes for @Transactional methods, invokes @RequestMapping methods for HTTP requests. All at startup or first-use time.

**Q9: What is `method.invoke()`?**
Calls a method reflectively. `method.invoke(instance, args...)`. If method is static, pass `null` for instance. If method is private, call `setAccessible(true)` first. Throws `InvocationTargetException` if the method itself throws — get the cause with `e.getCause()`.

**Q10: What is a `RepeatableAnnotation`?**
Java 8+: an annotation can be applied multiple times to the same element if annotated with `@Repeatable(Container.class)`. The container holds an array of the repeatable annotation. Access multiple values with `getAnnotationsByType(Role.class)`.

### Advanced / Tricky

**Q11: What is the performance impact of reflection?**
Reflective operations (Method.invoke, Field.get) are typically 5-100x slower than direct calls due to: access checks, boxing of primitives, argument array creation, JIT deoptimization of reflective call sites. Solutions: cache `Method`/`Field` objects (object lookup is expensive), use `setAccessible(true)` (skips access check each call), use `MethodHandle` (Java 7) or `invokedynamic` — much faster.

**Q12: What is `MethodHandle` and how is it different from reflection?**
`MethodHandle` (java.lang.invoke): strongly typed, JIT-optimizable reference to a method. Created via `MethodHandles.lookup().findVirtual(cls, "name", type)`. After warmup, as fast as direct call (JIT can inline method handles). Reflection is always slower. MethodHandles are used internally by lambda implementation.

**Q13: Can you get generic type information through reflection?**
Partially. `field.getType()` returns the raw type (`List.class`, not `List<String>`). `field.getGenericType()` returns a `Type` — could be `ParameterizedType`, which you can cast and call `getActualTypeArguments()` on to get `String.class`. Limitations: only works for concrete type parameters in class/interface declaration (not method-level generics or wildcards after erasure).

**Q14: What is `@Target` in annotation definition?**
Specifies where the annotation can be applied. `ElementType.TYPE` for classes/interfaces, `METHOD` for methods, `FIELD` for fields, `PARAMETER` for method params, `CONSTRUCTOR`, `LOCAL_VARIABLE`, `ANNOTATION_TYPE`, `PACKAGE`, `TYPE_USE` (Java 8+, any type use including generics). Without `@Target`, the annotation can be used anywhere.

**Q15: What happens if you call `Class.forName("com.example.Foo")` on a class that doesn't exist?**
Throws `ClassNotFoundException` (checked). Also, `Class.forName()` runs the class's static initializer blocks as a side effect. If you only want to check existence, use a try-catch, or use the ClassLoader directly: `ClassLoader.getSystemClassLoader().loadClass("...")`.

---

## Quick Reference

| Reflection API | Returns |
|---------------|---------|
| cls.getDeclaredFields() | All fields of this class |
| cls.getFields() | Public fields (incl. inherited) |
| cls.getDeclaredMethods() | All methods of this class |
| cls.getMethods() | Public methods (incl. inherited) |
| cls.getDeclaredConstructors() | All constructors |
| method.invoke(obj, args) | Return value |
| field.get(obj) | Field value |
| field.set(obj, val) | Set field value |
| setAccessible(true) | Bypass access control |
| isAnnotationPresent(Ann.class) | Check annotation |
| getAnnotation(Ann.class) | Get annotation |
| getAnnotationsByType(Ann.class) | Get repeatable annotations |

| Annotation Meta | Purpose |
|----------------|---------|
| @Retention(RUNTIME) | Available via reflection |
| @Retention(SOURCE) | Compiler only (e.g., @Override) |
| @Target(METHOD) | Can only annotate methods |
| @Repeatable | Same annotation multiple times |
| @Inherited | Subclasses inherit on class |
| @Documented | Include in Javadoc |
