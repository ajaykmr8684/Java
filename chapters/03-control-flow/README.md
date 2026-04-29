# Chapter 03 — Control Flow

---

## ELI5 — Explain Like You're 10

Control flow is how a program makes decisions and repeats things.

Imagine playing a board game:
- **if/else** — "IF you land on a red square, ELSE IF you land on blue, ELSE go to jail"
- **switch** — "What color is the square? Red → do this, Blue → do that, Green → do this"
- **for loop** — "Roll the dice 6 times" (you know how many times)
- **while loop** — "Keep rolling until you reach 100" (you don't know how many times)
- **do-while** — "Roll at least once, then keep rolling while you haven't reached 100"

---

## Background

Java's control flow is similar to C/C++ but with important differences:
- `switch` works on `String` (since Java 7) and is an expression (since Java 14)
- `for-each` loop introduced in Java 5 for Iterable types
- Pattern matching in `switch` (Java 21) — completely new paradigm
- No `goto` (reserved keyword but never implemented)

---

## if / else if / else

```java
int score = 85;
if (score >= 90) {
    System.out.println("A");
} else if (score >= 80) {
    System.out.println("B");  // prints this
} else if (score >= 70) {
    System.out.println("C");
} else {
    System.out.println("F");
}
```

**Tricky — dangling else:**
```java
if (true)
    if (false)
        System.out.println("inner true");
else
    System.out.println("???");  // Which if does this else belong to?
// Answer: INNER if! Else always attaches to nearest if. Output: "???"
// Always use braces to avoid this!
```

---

## switch Statement — Classic

```java
String day = "MON";
switch (day) {
    case "MON":
    case "TUE":
    case "WED":
    case "THU":
    case "FRI":
        System.out.println("Weekday");
        break;    // WITHOUT break — falls through to next case!
    case "SAT":
    case "SUN":
        System.out.println("Weekend");
        break;
    default:
        System.out.println("Unknown");
}
```

**Switch fall-through — critical interview topic:**
```java
int x = 2;
switch (x) {
    case 1:
        System.out.println("One");
        // NO BREAK — falls through!
    case 2:
        System.out.println("Two");
        // NO BREAK — falls through!
    case 3:
        System.out.println("Three");
        break;
    default:
        System.out.println("Other");
}
// Output:
// Two
// Three
```

**Types allowed in switch (classic):**
- `byte`, `short`, `int`, `char` and their wrappers (Byte, Short, Integer, Character)
- `String` (Java 7+)
- `enum` values
- NOT: `long`, `float`, `double`, `boolean`, or objects (except String/enum/wrappers)

---

## switch Expression (Java 14+) — The Modern Way

Arrow syntax — no fall-through, no break needed:
```java
String day = "MON";
String type = switch (day) {
    case "MON", "TUE", "WED", "THU", "FRI" -> "Weekday";
    case "SAT", "SUN" -> "Weekend";
    default -> "Unknown";
};
```

With `yield` (for multi-statement cases):
```java
int score = 85;
String grade = switch (score / 10) {
    case 10, 9 -> "A";
    case 8     -> "B";
    case 7     -> "C";
    default    -> {
        System.out.println("Below C");  // can have multiple statements
        yield "F";                       // yield returns the value
    }
};
```

**switch expression must be exhaustive** — all possible values must be handled. If not, `default` is required. For enums, if all values are covered, `default` is not required.

---

## Pattern Matching in switch (Java 21)

```java
Object obj = "Hello";
String result = switch (obj) {
    case Integer i when i > 0    -> "positive int: " + i;
    case Integer i               -> "non-positive int: " + i;
    case String s when s.isEmpty() -> "empty string";
    case String s                -> "string: " + s;
    case null                    -> "null";
    default                      -> "other: " + obj.getClass().getSimpleName();
};
```

This is an **exhaustive pattern switch** — replaces instanceof chains with type patterns + guards (`when`).

---

## for Loop — Every Variant

**Classic for:**
```java
for (int i = 0; i < 10; i++) {
    System.out.println(i);
}
// All parts optional:
for (;;) { break; }  // infinite loop
```

**Enhanced for-each (Java 5+):**
```java
int[] arr = {1, 2, 3, 4, 5};
for (int n : arr) {
    System.out.println(n);
}
// Works on: arrays, Iterable (List, Set, etc.)
// Cannot use index, cannot modify array elements (modifying n doesn't change arr)
// Cannot iterate in reverse
```

**Limitations of for-each:**
```java
List<String> list = new ArrayList<>(Arrays.asList("a", "b", "c"));
for (String s : list) {
    if (s.equals("b")) list.remove(s);  // ConcurrentModificationException!
}
// Fix: use Iterator.remove() or removeIf()
list.removeIf(s -> s.equals("b"));  // safe
```

---

## while Loop

```java
int i = 0;
while (i < 5) {     // condition checked BEFORE loop body
    System.out.println(i);
    i++;
}
// If condition is false initially, loop body never runs!
```

---

## do-while Loop

```java
int i = 0;
do {
    System.out.println(i);  // executes AT LEAST ONCE
    i++;
} while (i < 5);           // condition checked AFTER loop body
```

**When to use do-while:** When you need to execute at least once (e.g., menu loop, input validation).

---

## break, continue, and Labels

**break** — exits the CURRENT loop (or switch):
```java
for (int i = 0; i < 10; i++) {
    if (i == 5) break;  // exits loop when i==5
    System.out.println(i);  // prints 0-4
}
```

**continue** — skips to NEXT iteration:
```java
for (int i = 0; i < 10; i++) {
    if (i % 2 == 0) continue;  // skip even numbers
    System.out.println(i);  // prints 1,3,5,7,9
}
```

**Labeled break/continue — for nested loops:**
```java
outer:
for (int i = 0; i < 3; i++) {
    for (int j = 0; j < 3; j++) {
        if (j == 1) break outer;   // breaks OUTER loop
        System.out.println(i + "," + j);
    }
}
// Outputs only: 0,0

// labeled continue:
outer:
for (int i = 0; i < 3; i++) {
    for (int j = 0; j < 3; j++) {
        if (j == 1) continue outer;  // continues to next OUTER iteration
        System.out.println(i + "," + j);
    }
}
// Outputs: 0,0  1,0  2,0
```

---

## Ternary Operator

```java
int max = (a > b) ? a : b;  // condition ? value-if-true : value-if-false

// Nested (use sparingly — readability):
String result = (x > 0) ? "positive" : (x < 0) ? "negative" : "zero";

// Type rules:
Object o = true ? 1 : "hello";  // compiles! Both sides coerced to Object
int x = true ? 1 : 2.0;        // COMPILE ERROR — 1 (int) and 2.0 (double) don't unify cleanly
```

---

## Common Interview Questions

### Basic

**Q1: What is fall-through in switch statement?**
If a case has no `break`, execution continues to the next case regardless of whether it matches. Intentional fall-through is used for grouping cases (case "a": case "b": → same code). Unintentional fall-through is a common bug.

**Q2: What types can be used in a switch statement?**
byte, short, int, char, String (Java 7+), enum, and their wrapper classes (Byte, Short, Integer, Character). NOT: long, float, double, boolean, or arbitrary objects.

**Q3: Difference between for and while loop?**
for is used when you know the iteration count in advance (has init, condition, update). while is used when the condition is independent of a counter. Both check condition before executing body. do-while checks after (always runs at least once).

**Q4: What is the for-each loop and what are its limitations?**
Enhanced for (`for (T e : collection)`) iterates over arrays and Iterables. Limitations: no index access, can't iterate in reverse, can't modify the underlying collection during iteration (ConcurrentModificationException), can't reassign elements in arrays.

**Q5: Can you break out of a nested loop in Java?**
Yes — using labeled break. Label the outer loop, then `break labelName;` exits the labeled loop. Java has this as a language feature; no `goto`.

### Intermediate

**Q6: What is a switch expression (Java 14+)?**
Switch can now return a value. Arrow cases `->` eliminate fall-through and break. Multiple labels per case: `case "A", "B" ->`. `yield` used to return a value from a block. Must be exhaustive.

**Q7: What is the difference between `break` and `continue`?**
`break` exits the current loop or switch entirely. `continue` skips the remaining body of the current iteration and goes to the next. Both can be labeled to target outer loops.

**Q8: What happens with `for (int i=0; i < 10; i+=3)` — how many iterations?**
i=0,3,6,9 — 4 iterations.

**Q9: Can switch handle `null`?**
Classic switch: throws NullPointerException if the switch variable is null. Pattern matching switch (Java 21+): can explicitly handle `case null ->`. Always check for null before switching on nullable references in classic switch.

**Q10: What is an infinite loop? How do you create one intentionally?**
A loop that never terminates. Examples: `while(true) {}`, `for(;;) {}`. Used for event loops, servers. Must have a break condition or be on a daemon thread. Exiting via `break`, `return`, or `throw`.

### Advanced / Tricky

**Q11: What is the output?**
```java
int i = 0;
while (i++ < 3) {
    System.out.print(i + " ");
}
```
Output: `1 2 3` — `i++` returns the OLD value for comparison (0 < 3, 1 < 3, 2 < 3, 3 < 3 is false and stops), but i is already incremented when the body runs.

**Q12: What does `switch` do with `String` comparison internally?**
For String switch, the JVM first calls `hashCode()` to find the case, then `equals()` for verification (to handle hash collisions). Equivalent to a series of if-else with equals(), but the JVM can optimize to a tableswitch bytecode instruction for speed.

**Q13: Can you use `return` inside a switch case?**
Yes, in a method. `return` exits the entire method, no break needed. Common idiom in pattern matching switch expressions.

**Q14: What is `yield` in switch expression?**
`yield value;` — used inside a block case `{ }` to return the value from that case. Like `return` but only exits the switch block, not the enclosing method.

**Q15: What is the dangling else problem?**
`if (a) if (b) X; else Y;` — the else binds to the nearest if (the inner one), not the outer one. This is a C-derived ambiguity. Java resolves it by always binding else to nearest if. Always use braces to avoid confusion.

**Q16: What is the difference between pattern matching switch and traditional switch?**
Traditional switch: can only match constants (int, String, enum). Pattern matching switch (Java 21): can match types, destructure records, use guard conditions (`when`). Eliminates instanceof chains. Must handle null explicitly. All patterns must be exhaustive.

---

## Quick Reference

| Construct | Use When | Notes |
|-----------|----------|-------|
| `if/else` | General conditions | Any boolean expression |
| `switch` (statement) | Multiple values of one variable | Fall-through risk — always add break |
| `switch` (expression) | Same + need a value | No fall-through; exhaustive; Java 14+ |
| `for` | Known iteration count | Has init/condition/update |
| `for-each` | Iterating arrays/collections | No index/reverse/remove |
| `while` | Unknown iteration count, check first | May run 0 times |
| `do-while` | At least once, check after | Runs at least once |
| `break` | Exit loop/switch | `break label` for nested |
| `continue` | Skip current iteration | `continue label` for nested |
| `yield` | Return value from block case | Java 14+ switch expressions |
