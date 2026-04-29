# Chapter 08 — Exceptions & Error Handling

---

## ELI5 — Explain Like You're 10

Imagine you're at a store and you try to pay with a credit card that's declined. The cashier doesn't crash — they say "Payment declined, please try another card." That's exception handling.

In Java:
- Something goes wrong → **exception is thrown** (cashier says "declined")
- Your code handles it → **exception is caught** (you use another card)
- If nobody handles it → **program crashes** (store kicks you out)

Exceptions are Java's way of saying "something unexpected happened" and giving you a chance to recover.

---

## Background

Java forces you to deal with certain kinds of errors (checked exceptions) at compile time. This was controversial — some developers love it (explicit error handling), others hate it (boilerplate). Most modern languages and Java frameworks have moved toward unchecked exceptions.

---

## Exception Hierarchy — The Complete Tree

```
Throwable
├── Error                          ← System-level problems; generally don't catch
│   ├── OutOfMemoryError
│   ├── StackOverflowError
│   ├── AssertionError
│   ├── ExceptionInInitializerError
│   └── NoClassDefFoundError
└── Exception                      ← Application-level problems
    ├── RuntimeException            ← UNCHECKED — no compile-time enforcement
    │   ├── NullPointerException
    │   ├── ArrayIndexOutOfBoundsException
    │   ├── ClassCastException
    │   ├── IllegalArgumentException
    │   ├── IllegalStateException
    │   ├── UnsupportedOperationException
    │   ├── NumberFormatException
    │   ├── ArithmeticException
    │   ├── ConcurrentModificationException
    │   └── StackOverflowError (actually Error but similar)
    └── (checked exceptions)        ← CHECKED — compiler enforces handling
        ├── IOException
        │   ├── FileNotFoundException
        │   └── EOFException
        ├── SQLException
        ├── ClassNotFoundException
        ├── InterruptedException
        ├── ParseException
        └── CloneNotSupportedException
```

---

## Checked vs Unchecked — The Critical Distinction

**Checked exceptions:**
- Extend `Exception` (but NOT `RuntimeException`)
- Compiler ENFORCES that you either catch them or declare them in `throws` clause
- Represent: external failures the caller should anticipate (file not found, network down, etc.)
- Example: `IOException`, `SQLException`, `InterruptedException`

**Unchecked exceptions:**
- Extend `RuntimeException` (or `Error`)
- Compiler does NOT enforce handling
- Represent: programming errors or unrecoverable situations
- Example: `NullPointerException`, `ArrayIndexOutOfBoundsException`, `ClassCastException`

```java
// Checked — MUST handle or declare:
public void readFile(String path) throws IOException {  // declares it
    FileReader fr = new FileReader(path);  // throws FileNotFoundException (checked)
}

// Or catch it:
public void readFileSafe(String path) {
    try {
        FileReader fr = new FileReader(path);
    } catch (FileNotFoundException e) {
        System.err.println("File not found: " + e.getMessage());
    }
}

// Unchecked — no compiler enforcement:
public void riskyMethod(String s) {
    System.out.println(s.length());  // NPE if s is null — compiler doesn't complain
}
```

---

## try-catch-finally — Complete Syntax

```java
try {
    // code that might throw
    int result = 10 / 0;  // ArithmeticException
} catch (ArithmeticException e) {
    // handle specific exception
    System.out.println("Division by zero: " + e.getMessage());
} catch (Exception e) {
    // catch broader exception (catches anything not caught above)
    System.out.println("Unexpected: " + e.getMessage());
} finally {
    // ALWAYS runs — exception or not, return or not
    System.out.println("Finally block");
}
```

**finally always runs — even with `return`:**
```java
int test() {
    try {
        return 1;
    } finally {
        System.out.println("finally runs!");  // prints!
        // return 2;  // if this return is here, it SUPPRESSES the return 1!
    }
}
// Returns 1, but "finally runs!" is printed first
```

**When does finally NOT run?**
- `System.exit()` is called in try/catch
- JVM crashes (out of memory, SIGKILL)
- Infinite loop / deadlock in try block (never exits try)

---

## Multi-catch (Java 7+)

```java
try {
    // ...
} catch (IOException | SQLException e) {  // catch multiple exception types
    // e is effectively final — can't reassign
    System.err.println("I/O or SQL error: " + e.getMessage());
}
// Without multi-catch, you'd need two separate catch blocks
```

---

## try-with-resources (Java 7+) — Critical!

Automatically closes resources that implement `AutoCloseable` or `Closeable`. Resources are closed in REVERSE order of declaration.

```java
// Old way — verbose and error-prone:
FileReader fr = null;
try {
    fr = new FileReader("file.txt");
    // ... read
} catch (IOException e) {
    // handle
} finally {
    if (fr != null) {
        try { fr.close(); } catch (IOException e) { }  // close can also throw!
    }
}

// Modern way — try-with-resources:
try (FileReader fr = new FileReader("file.txt");
     BufferedReader br = new BufferedReader(fr)) {
    String line;
    while ((line = br.readLine()) != null) {
        System.out.println(line);
    }
} catch (IOException e) {
    System.err.println("Error: " + e.getMessage());
}
// br and fr automatically closed when leaving the try block (even on exception)
// Closed in REVERSE order: br.close() THEN fr.close()
```

**Suppressed exceptions:**
If the try block throws AND the close() also throws, the close() exception is **suppressed** (attached to the try block's exception, not lost):
```java
try (MyResource r = new MyResource()) {
    throw new RuntimeException("main exception");
} catch (Exception e) {
    System.out.println("Main: " + e.getMessage());
    for (Throwable s : e.getSuppressed()) {
        System.out.println("Suppressed: " + s.getMessage());  // from r.close()
    }
}
```

---

## Custom Exceptions — Best Practices

```java
// Unchecked custom exception (most common in modern code):
public class InsufficientFundsException extends RuntimeException {
    private final double amount;
    private final double balance;

    public InsufficientFundsException(double amount, double balance) {
        super(String.format("Cannot withdraw %.2f; balance is %.2f", amount, balance));
        this.amount = amount;
        this.balance = balance;
    }

    // Exception chaining constructor — ALWAYS provide this!
    public InsufficientFundsException(double amount, double balance, Throwable cause) {
        super(String.format("Cannot withdraw %.2f; balance is %.2f", amount, balance), cause);
        this.amount = amount;
        this.balance = balance;
    }

    public double getAmount() { return amount; }
    public double getBalance() { return balance; }
}

// Usage:
throw new InsufficientFundsException(500.0, 100.0);
```

---

## Exception Chaining — Don't Lose the Root Cause

```java
try {
    connection = getConnection();   // throws SQLException
} catch (SQLException e) {
    // BAD — swallows original cause:
    throw new ServiceException("Database error");

    // GOOD — chains the original exception:
    throw new ServiceException("Database error", e);  // 'e' is the cause
}

// To retrieve chain:
try {
    service.doWork();
} catch (ServiceException e) {
    System.out.println("Cause: " + e.getCause());
    e.printStackTrace();  // prints entire chain
}
```

---

## Common Exception Mistakes

```java
// 1. Swallowing exceptions (worst practice):
try {
    doSomething();
} catch (Exception e) {
    // doing nothing — the exception disappears silently!
}

// 2. Catching Exception or Throwable when you shouldn't:
try {
    doSomething();
} catch (Throwable e) {  // catches OutOfMemoryError, StackOverflowError — dangerous!
    // Now you're catching errors that indicate the JVM is broken
}

// 3. Using exceptions for control flow (performance + readability issue):
try {
    return list.get(index);
} catch (IndexOutOfBoundsException e) {
    return null;  // use if (index < list.size()) instead!
}

// 4. Not closing resources in finally:
FileReader fr = new FileReader("file.txt");
try {
    // ... use fr
} catch (IOException e) {
    // fr.close() never called if exception happens!
}
// Fix: use try-with-resources

// 5. Rethrowing without chaining:
catch (SQLException e) {
    throw new ServiceException("error");  // loses original stack trace
}
// Fix: throw new ServiceException("error", e);
```

---

## Stack Trace — Reading It

```
Exception in thread "main" java.lang.NullPointerException: Cannot invoke "String.length()" because "str" is null
    at com.example.StringUtils.countChars(StringUtils.java:15)
    at com.example.Main.process(Main.java:42)
    at com.example.Main.main(Main.java:10)
```

- First line: exception type + message
- "at" lines: call stack (top = where exception occurred, bottom = entry point)
- `StringUtils.java:15` = file and line number

**NullPointerException in Java 14+** provides helpful NPE messages: "Cannot invoke 'String.length()' because 'str' is null" instead of just "NullPointerException".

---

## Common Interview Questions

### Basic

**Q1: What is the difference between checked and unchecked exceptions?**
Checked (extend Exception but not RuntimeException): compiler enforces handling — you must catch or declare with `throws`. Represent external failures (IO, SQL). Unchecked (extend RuntimeException): compiler doesn't enforce handling. Represent programming bugs (NPE, ArrayIndexOutOfBounds).

**Q2: What is the difference between `throw` and `throws`?**
`throw`: statement that actually throws an exception object: `throw new IllegalArgumentException("msg");`. `throws`: keyword in method signature declaring which checked exceptions may propagate: `void method() throws IOException`. `throw` is an action; `throws` is a declaration.

**Q3: What is `finally` block and when does it execute?**
A block that always executes after try/catch, whether an exception occurred or not. Used for cleanup (closing resources). Doesn't execute if: `System.exit()` called, JVM crashes. Resources in `finally` should use try-with-resources instead.

**Q4: What is the Exception hierarchy? Where does Error fit?**
`Throwable` is the root. `Error` (unchecked, system-level) and `Exception` (application-level) extend Throwable. `RuntimeException` extends Exception — these are unchecked. Most application code throws/catches `Exception` or its subtypes, not `Error`.

**Q5: What is try-with-resources?**
Java 7+ feature. Resources declared in try() header are automatically closed when the block exits (exception or not). Resources must implement AutoCloseable. Closed in reverse declaration order. Cleaner than try-finally with manual close.

### Intermediate

**Q6: What is exception chaining?**
When catching an exception and throwing a new one, including the original as the "cause": `throw new ServiceException("msg", originalException)`. Preserves the root cause in the stack trace. Retrieve with `getCause()`. Never lose the original cause.

**Q7: Can you have a `try` block without `catch`?**
Yes — `try-finally` (without catch) is valid. Also, `try-with-resources` without explicit catch (resources are closed, exception propagates). But `try` alone (without catch OR finally) is a compile error.

**Q8: What is a suppressed exception?**
When try-with-resources closes a resource and the close() throws an exception, AND the try block also threw an exception — the close exception is "suppressed" (attached to the main exception, not lost). Retrieve with `getSuppressed()`.

**Q9: When should you create a custom exception?**
When existing exceptions don't convey enough information, or when callers need to distinguish your specific error. Rule: if callers need to react to it differently → separate exception class. If same handling → existing exception is fine.

**Q10: What is the difference between `Error` and `Exception`?**
`Error`: JVM-level problems (OutOfMemoryError, StackOverflowError). Generally unrecoverable — don't catch them. `Exception`: Application-level problems that callers should handle. Catch Exception, not Error, in most application code.

### Advanced / Tricky

**Q11: What is the output?**
```java
public int test() {
    try {
        return 1;
    } finally {
        return 2;
    }
}
```
Output: `2`. The `finally` block's `return 2` overrides the `try` block's `return 1`. `finally` always runs, and a `return` in finally suppresses the return from try/catch. This is a well-known gotcha — avoid returning from finally.

**Q12: Can you catch `Throwable`? When would you do it?**
Technically yes. Should be avoided in most application code (catches Errors like OOM which indicate JVM problems). Legitimate uses: framework-level code that needs to catch everything (servlet containers, test frameworks), logging infrastructure, `finally`-like cleanup that must run regardless of what was thrown.

**Q13: What happens when an exception is thrown in a `finally` block?**
If try also threw, the finally exception REPLACES the try's exception (the try exception is lost — unlike try-with-resources which suppresses). This is another reason to avoid throwing from finally. try-with-resources correctly suppresses (not loses) close exceptions.

**Q14: Is it good practice to catch `Exception`?**
Generally no — it catches too broadly. Prefer catching specific exceptions. But in: (1) top-level handlers (main, servlet filters) to log all errors, (2) frameworks that delegate to unknown code, (3) retry logic — catching Exception can be appropriate. Never swallow: always log or rethrow.

**Q15: What are the two main schools of thought on checked exceptions?**
**Pro:** Caller is explicitly informed of possible failures; IDE and compiler help ensure handling. **Against:** Adds boilerplate, forces callers to know about implementation details, breaks abstraction, results in empty catch blocks (exception swallowing). Java's own APIs (Streams) can't throw checked exceptions in lambdas — you have to wrap them. Modern Java and many frameworks use unchecked exceptions.

**Q16: What does `e.printStackTrace()` do? Is it good practice in production?**
Prints the exception type, message, and full stack trace to `System.err`. In production: NOT recommended because (1) it goes to stderr, not your logging system, (2) in concurrent systems, stack traces from multiple threads interleave, (3) may expose sensitive info. Use a logging framework (SLF4J/Logback): `logger.error("Error message", e)`.

**Q17: Can an overriding method throw a broader checked exception than the parent?**
No — this is one of the overriding rules. Child can throw: a narrower checked exception (subclass), fewer checked exceptions, or no checked exception. Child CANNOT throw a broader or new checked exception not declared by the parent. Unchecked exceptions have no such restriction.

**Q18: What is `throws` in an interface method? Must implementations throw those exceptions?**
No — `throws` in interface/abstract method only declares what MIGHT be thrown. Implementing classes are NOT required to throw those exceptions. They can throw fewer or narrower exceptions. The `throws` clause is a permission, not a requirement.

**Q19: How do you handle exceptions in Java streams (lambda)?**
Lambdas can't throw checked exceptions. Options: (1) Wrap in unchecked exception: `throw new RuntimeException(e)`. (2) Write a wrapper utility method that converts checked to unchecked. (3) Use a library like Vavr that has Try monad. (4) Use Optional or return a sentinel value.

**Q20: What is the difference between `e.getMessage()` and `e.toString()` and `e.getLocalizedMessage()`?**
`getMessage()` — returns the detail message string. `toString()` — returns class name + ": " + message. `getLocalizedMessage()` — returns localized message (override for internationalization; default returns same as getMessage()). For logging, use the logger's exception parameter which captures everything.

---

## Quick Reference

| Topic | Key Fact |
|-------|----------|
| Checked | Extends Exception (not RuntimeException); compiler enforces |
| Unchecked | Extends RuntimeException; no compiler enforcement |
| Error | System-level, unrecoverable; don't catch |
| throw | Statement to throw an exception object |
| throws | Method signature declaration of possible checked exceptions |
| finally | Always runs; except System.exit() or JVM crash |
| return in finally | Suppresses return/exception from try/catch — avoid! |
| try-with-resources | Auto-close; resources must be AutoCloseable |
| Suppressed exceptions | Close exception attached to try exception (not lost) |
| Exception chaining | throw new Ex("msg", cause) — never lose root cause |
| NPE helper (Java 14+) | "Cannot invoke X because Y is null" |
| catch order | Most specific FIRST; broader catch must come after |
| Multi-catch | catch (A \| B e) — e is effectively final |
