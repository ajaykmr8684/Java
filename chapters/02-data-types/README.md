# Chapter 02 — Data Types, Variables & Operators

---

## ELI5 — Explain Like You're 10

Think of different kinds of boxes:
- A tiny box that only fits a small number (byte — holds -128 to 127)
- A medium box for bigger numbers (int)
- A huge box for very large numbers (long)
- A special box for decimal numbers (double)
- A box that holds just "yes" or "no" (boolean)
- A box that holds ONE letter (char)

Java forces you to choose the right box size before you put anything in it. This makes programs faster and safer — the computer knows exactly how much memory to reserve.

---

## Background

Java's type system is the backbone of everything. The distinction between primitive types and reference types (objects) is one of the most common sources of interview trick questions and real production bugs.

Java has **two categories of types:**
1. **Primitive types** — fixed-size value stored directly in memory. No object overhead. 8 total.
2. **Reference types** — store a memory address pointing to an object on the heap. Everything else.

---

## Primitive Types — All 8

| Type | Size | Range | Default | Wrapper Class | Literal Example |
|------|------|-------|---------|---------------|-----------------|
| `byte` | 8-bit signed | -128 to 127 | 0 | `Byte` | `byte b = 10;` |
| `short` | 16-bit signed | -32,768 to 32,767 | 0 | `Short` | `short s = 1000;` |
| `int` | 32-bit signed | -2^31 to 2^31-1 (~2.1 billion) | 0 | `Integer` | `int i = 42;` |
| `long` | 64-bit signed | -2^63 to 2^63-1 | 0L | `Long` | `long l = 42L;` |
| `float` | 32-bit IEEE 754 | ~7 decimal digits precision | 0.0f | `Float` | `float f = 3.14f;` |
| `double` | 64-bit IEEE 754 | ~15 decimal digits precision | 0.0d | `Double` | `double d = 3.14;` |
| `char` | 16-bit Unicode | '\u0000' to '\uFFFF' (0-65535) | '\u0000' | `Character` | `char c = 'A';` |
| `boolean` | JVM-defined* | true / false | false | `Boolean` | `boolean flag = true;` |

*boolean size: JVM spec doesn't mandate. Usually 1 byte in arrays, may be 4 bytes as a local var on some JVMs.

**Key facts:**
- `int` is the default integer type. Arithmetic always promotes to at least `int`.
- `double` is the default floating-point type. `3.14` is a double literal.
- `float` needs `f` suffix: `3.14f`. Without it, `3.14` is double → compile error assigning to float.
- `long` needs `L` suffix for large literals: `10_000_000_000L`.
- `char` is unsigned (0-65535), not signed.
- `boolean` cannot be cast to/from any numeric type (unlike C/C++).

---

## Autoboxing & Unboxing — The Integer Cache Trap

Java 5 introduced automatic conversion between primitives and their wrappers.

```java
Integer x = 5;     // autoboxing: calls Integer.valueOf(5)
int y = x;         // unboxing:  calls x.intValue()
```

**THE CRITICAL INTERVIEW TRAP — Integer Cache:**

```java
Integer a = 127;
Integer b = 127;
System.out.println(a == b);     // TRUE  — same cached object!

Integer c = 128;
Integer d = 128;
System.out.println(c == d);     // FALSE — different objects!
System.out.println(c.equals(d)); // TRUE  — always use equals() for wrappers!
```

`Integer.valueOf(n)` caches instances for -128 to 127. Above/below that range, new objects are created each time. The cache range can be extended with `-XX:AutoBoxCacheMax=N`.

**RULE: NEVER use == to compare wrapper types. Always use equals().**

```java
// Also true for Long, Short, Byte, Character (within similar ranges)
Long p = 127L;
Long q = 127L;
System.out.println(p == q);   // true (cached)

Long r = 128L;
Long s = 128L;
System.out.println(r == s);   // false (not cached)
```

---

## Type Widening & Narrowing

**Widening (implicit — safe, no data loss):**
```
byte → short → int → long → float → double
                char ↗
```

```java
int i = 42;
long l = i;      // implicit widening — OK
double d = i;    // implicit widening — OK
float f = i;     // implicit widening — OK (but can lose precision for large ints!)
```

**Narrowing (explicit cast required — data loss possible):**
```java
double d = 9.99;
int i = (int) d;        // i = 9 — decimal truncated, not rounded!
long big = 300L;
byte b = (byte) big;    // b = 44 — overflow wraps around (300 % 256 = 44)
```

**Tricky widening pitfall — int to float:**
```java
int big = 123456789;
float f = big;           // widening, but...
System.out.println(f);  // 1.23456792E8 — precision LOST! float has only 7 digits
```

Float only has ~7 significant decimal digits. A large int can lose precision when widened to float!

---

## Type Promotion in Expressions

```java
byte b1 = 10;
byte b2 = 20;
byte b3 = b1 + b2;   // COMPILE ERROR! b1 + b2 promotes to int
byte b4 = (byte)(b1 + b2);  // OK — explicit cast back to byte

// Rule: any arithmetic with byte/short/char promotes to int
// Any arithmetic involving long promotes to long
// Any arithmetic involving float promotes to float
// Any arithmetic involving double promotes to double
```

---

## String — Not a Primitive, But Special

`String` is a reference type but has special syntax:

```java
String s1 = "hello";            // String literal — goes to String Pool
String s2 = "hello";            // same pool object!
String s3 = new String("hello"); // always creates new heap object
String s4 = new String("hello");

System.out.println(s1 == s2);     // true  — same pool object
System.out.println(s1 == s3);     // false — different objects
System.out.println(s3 == s4);     // false — different heap objects
System.out.println(s3.equals(s4)); // true  — same content

// Intern: add to string pool manually
String s5 = s3.intern();
System.out.println(s1 == s5);     // true — now same pool object
```

**String Pool** (interning pool): Located on heap (since Java 7; was PermGen before). Stores one copy of each distinct string literal. Enables `==` to work for literal comparison — but DON'T rely on this!

---

## `var` — Local Variable Type Inference (Java 10+)

```java
var list = new ArrayList<String>();  // inferred as ArrayList<String>
var name = "Alice";                  // inferred as String
var num = 42;                        // inferred as int (NOT Integer!)

// var is NOT dynamic typing — it's still static, just inferred
var x = 3.14;   // double
x = "hello";    // COMPILE ERROR — x is already inferred as double
```

**Where var CAN be used:**
- Local variable declarations with initializer
- for-each loop variable
- try-with-resources variable
- Lambda parameters (Java 11+)

**Where var CANNOT be used:**
- Method parameters, return types
- Fields (instance or static)
- Catch clauses (until Java 11)
- Without an initializer: `var x;` — compile error
- With null: `var x = null;` — compile error (type can't be inferred)

---

## Operators — The Tricky Parts

### Integer Division vs Floating-Point Division
```java
System.out.println(10 / 3);      // 3 — integer division, truncates
System.out.println(10.0 / 3);    // 3.3333... — at least one operand is double
System.out.println(10 / 3.0);    // 3.3333... — same
System.out.println((double) 10 / 3); // 3.3333... — explicit cast first
```

### Modulo with Negatives
```java
System.out.println(7 % 3);    //  1
System.out.println(-7 % 3);   // -1 — sign follows left operand in Java
System.out.println(7 % -3);   //  1 — sign follows left operand
```

### Shift Operators
```java
int x = 8;         // 0000 1000
x << 1;            // 0001 0000 = 16 (multiply by 2^1)
x >> 1;            // 0000 0100 = 4  (signed right shift, fills with sign bit)
x >>> 1;           // 0000 0100 = 4  (unsigned right shift, fills with 0)

int neg = -8;      // 1111 1000
neg >> 1;          // 1111 1100 = -4  (preserves sign bit)
neg >>> 1;         // 0111 1100 = 2147483644 (fills with 0, becomes positive)
```

### Pre vs Post Increment
```java
int i = 5;
System.out.println(i++);  // 5 — prints THEN increments
System.out.println(i);    // 6

int j = 5;
System.out.println(++j);  // 6 — increments THEN prints
System.out.println(j);    // 6

// Tricky compound:
int a = 5;
int b = a++ + ++a;  // a++ = 5 (a becomes 6), ++a = 7, b = 5+7 = 12, a = 7
```

### Short-Circuit Evaluation
```java
int x = 0;
if (x != 0 && 10/x > 1) { }  // safe — x!=0 is false, right side not evaluated
if (x == 0 || "hello".equals(null)) { }  // safe — x==0 is true, right side not evaluated

// Use & and | for non-short-circuit (evaluates both sides always)
// Rarely needed; mainly for bitwise operations
```

### String Concatenation with `+`
```java
String result = "a" + "b" + "c";  // optimized by compiler to literal "abc"
String s = "Result: " + 1 + 2;    // "Result: 12" — left-to-right, 1 and 2 are appended as strings
String t = 1 + 2 + " Result";     // "3 Result" — 1+2 is arithmetic first, then string concat

System.out.println("" + true);    // "true"
System.out.println("" + null);    // "null" — null reference becomes string "null"
System.out.println("" + 'a');     // "a"
System.out.println(1 + 'a');      // 98 — char promoted to int (a=97), then 1+97=98
System.out.println("" + 1 + 'a'); // "1a" — left-to-right string concat
```

---

## Floating-Point Precision — Critical Interview Topic

```java
System.out.println(0.1 + 0.2);           // 0.30000000000000004 !!! NOT 0.3
System.out.println(0.1 + 0.2 == 0.3);   // false!

// WHY: 0.1 and 0.2 cannot be represented exactly in binary IEEE 754.
// Always compare with epsilon or use BigDecimal for financial calculations.

// Correct comparison:
double a = 0.1 + 0.2;
double b = 0.3;
System.out.println(Math.abs(a - b) < 1e-10);  // true

// For money/financial: use BigDecimal
import java.math.BigDecimal;
BigDecimal x = new BigDecimal("0.1");
BigDecimal y = new BigDecimal("0.2");
System.out.println(x.add(y));  // 0.3 — exact!
// NEVER use: new BigDecimal(0.1) — that converts the imprecise double first!
```

---

## Common Pitfalls

| Pitfall | Example | Fix |
|---------|---------|-----|
| Integer cache trap | `Integer a=128; Integer b=128; a==b` → false | Use `.equals()` |
| float literal | `float f = 3.14;` → compile error | `float f = 3.14f;` |
| int overflow | `int x = 2147483647; x++` → -2147483648 | Use `long` |
| int division | `10 / 3` → 3, not 3.33 | Cast: `(double)10 / 3` |
| Narrowing truncates | `(int) 9.9` → 9, not 10 | Know it truncates |
| float precision | `float f = 123456789` → inaccurate | Use `long` or `BigDecimal` |
| NullPointerException on unbox | `Integer x = null; int y = x;` → NPE | Null check before unbox |
| `0.1 + 0.2 != 0.3` | Floating-point representation | Use epsilon or `BigDecimal` |
| char arithmetic | `'a' + 1` → 98 (int) | Explicit cast: `(char)('a'+1)` |
| var with null | `var x = null;` → compile error | Provide explicit type |

---

## Interview Questions

### Basic

**Q1: What are the 8 primitive types in Java?**
byte (8-bit), short (16-bit), int (32-bit), long (64-bit), float (32-bit), double (64-bit), char (16-bit unsigned), boolean (true/false). Note: String is NOT a primitive.

**Q2: What is autoboxing?**
Automatic conversion between primitives and their wrapper types. `Integer x = 5` (int to Integer — autoboxing), `int y = x` (Integer to int — unboxing). Introduced in Java 5. Internally calls Integer.valueOf() and intValue().

**Q3: What is the Integer cache and why does it matter?**
Integer.valueOf() caches instances for values -128 to 127. So `Integer a = 127; Integer b = 127; a == b` is true (same object). But `Integer a = 128; Integer b = 128; a == b` is false (different objects). Always use equals() to compare wrappers.

**Q4: What is the default value of primitive types in Java?**
int/byte/short/long → 0, float/double → 0.0, char → '\u0000' (null char), boolean → false. Local variables have NO default and must be initialized before use (compile error).

**Q5: What is the difference between `int` and `Integer`?**
int is a primitive — stored by value on stack (local) or inline in object (field). Integer is a wrapper class (reference type) — stores an int on the heap with object overhead. Integer can be null; int cannot. Integer has utility methods (parseInt, toBinaryString, etc.).

### Intermediate

**Q6: Why does `0.1 + 0.2 != 0.3` in Java?**
Java uses IEEE 754 double-precision floating-point. 0.1 and 0.2 cannot be represented exactly in binary (like 1/3 can't be expressed exactly in decimal). The accumulated rounding error makes 0.1 + 0.2 = 0.30000000000000004. Use Math.abs(a-b) < epsilon for comparison, or BigDecimal for exact decimal arithmetic.

**Q7: What happens when you assign a `double` to a `float`?**
Compile error — narrowing conversion requires explicit cast: `float f = (float) 3.14;` or use float literal: `float f = 3.14f;`.

**Q8: What is integer overflow? What happens?**
When an int exceeds Integer.MAX_VALUE (2,147,483,647), it wraps around to Integer.MIN_VALUE (-2,147,483,648). Java does NOT throw an exception for integer overflow. You must detect it manually or use Math.addExact() which throws ArithmeticException on overflow.

**Q9: Explain type promotion in arithmetic.**
byte/short/char operands always promote to int before arithmetic. If one operand is long, result is long. If one is float, result is float. If one is double, result is double. So `byte b = 10 + 20;` compiles (constant folded), but `byte b1=10, b2=20; byte b3 = b1+b2;` doesn't compile (b1+b2 is int).

**Q10: What is var in Java 10? What are its limitations?**
var enables local variable type inference — compiler infers the type from the initializer. NOT dynamic typing; type is fixed at compile time. Can't be used for: method params, return types, fields. Requires an initializer (var x; is invalid). Initializer can't be null (type can't be inferred). Makes code less readable if overused.

### Advanced / Tricky

**Q11: What is the output? `System.out.println(1 + 2 + "3");` vs `System.out.println("3" + 1 + 2);`**
First: "33" — 1+2 is int arithmetic first (=3), then "3" concatenates → "33".
Second: "312" — left-to-right: "3"+1 = "31", then "31"+2 = "312".
Rule: Once a String is involved in +, everything after becomes concatenation.

**Q12: What happens with NullPointerException and unboxing?**
`Integer x = null; int y = x;` throws NPE at runtime when JVM tries to call x.intValue(). Common hidden NPE source: returning null from a method that returns Integer, then auto-unboxing the result.

**Q13: Is `char` a signed or unsigned type?**
Unsigned. Range 0-65535 (Unicode code points). Unlike byte/short/int/long which are signed. char can be widened to int (positive value), but int narrowed to char may produce unexpected characters.

**Q14: What does `>>>` do differently from `>>`?**
`>>` is signed right shift — fills left bits with the sign bit (0 for positive, 1 for negative). `>>>` is unsigned right shift — always fills left bits with 0. On negative numbers: `(-8) >> 1 = -4`, `(-8) >>> 1 = 2147483644`.

**Q15: Can you store a `char` in an `int`? What is the value of `(int) 'A'`?**
Yes. char widening to int is implicit. `(int) 'A' = 65` (ASCII/Unicode code point). Useful for: `'a' + 1 = 98` (not 'b'!), `(char)('a' + 1) = 'b'`.

**Q16: What is `BigDecimal` and when to use it?**
BigDecimal is for exact arbitrary-precision decimal arithmetic. Use for money, financial calculations, taxes — anything where 0.1 + 0.2 must equal exactly 0.3. Always construct from String (`new BigDecimal("0.1")`), never from double (`new BigDecimal(0.1)` gives the imprecise binary representation).

**Q17: What is the output of `(byte) 128`?**
-128. 128 in binary is 10000000. As a signed byte (8-bit), the MSB is the sign bit — value is -128. Byte overflow wraps around. 127 + 1 as byte = -128.

**Q18: What is NaN (Not-a-Number)?**
Result of invalid floating-point operations: 0.0/0.0, Math.sqrt(-1). Properties: NaN != NaN (NaN is not equal to anything, even itself!). Check with Double.isNaN(x), not x == Double.NaN. Also: Double.isInfinite() for overflow cases like 1.0/0.0.

**Q19: Can a `long` variable hold larger values without overflow?**
Yes, long holds up to 9,223,372,036,854,775,807 (9.2 × 10^18). For even larger values, use BigInteger. BigInteger supports arbitrary precision integers with methods for arithmetic, modular arithmetic, primality, etc.

**Q20: What happens to the `float` variable when assigned `int` value `123456789`?**
The int 123456789 is wider than float's 23-bit mantissa (~7 decimal digits). Widening to float loses precision: result is approximately 1.23456792E8 (123456792, not 123456789). This is legal (widening) but silent precision loss.

---

## Quick Reference Card

| Type | Size | Range | Default | Notable |
|------|------|-------|---------|---------|
| byte | 8-bit | -128..127 | 0 | Smallest integer |
| short | 16-bit | -32768..32767 | 0 | Rarely used |
| int | 32-bit | -2.1B..2.1B | 0 | Default integer |
| long | 64-bit | -9.2E18..9.2E18 | 0L | Needs L suffix |
| float | 32-bit | ~7 digits | 0.0f | Needs f suffix |
| double | 64-bit | ~15 digits | 0.0 | Default decimal |
| char | 16-bit | 0..65535 | '\u0000' | Unsigned! |
| boolean | JVM | true/false | false | No int cast |
| Integer cache | -128 to 127 | | | Use equals() |
| var | Java 10+ | Local only | | Must initialize |
| 0.1+0.2 != 0.3 | | | | Use BigDecimal |
| (int) 9.9 | = 9 | Truncates | | Not rounded |
