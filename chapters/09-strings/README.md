# Chapter 09 — Strings

---

## ELI5 — Explain Like You're 10

A string is just a bunch of letters and words. "Hello" is a string. In Java, strings are special because once you write them down, you **can't erase and change a letter** — you have to make a whole new copy with the change.

Java is clever: if two places use the same words like "hello", Java only stores ONE "hello" and both point to it (this saves memory). This is called the **String Pool**.

---

## Background

`String` is arguably Java's most important class. Every Java program uses it. Key design decisions:
1. **Immutability** — String objects cannot be changed after creation
2. **String Pool** — string literals are cached in a special memory area
3. **`+` operator support** — compiler syntax sugar for concatenation

These decisions have deep performance and security implications.

---

## Immutability — Why It Matters

```java
String s = "hello";
s.toUpperCase();   // returns a NEW string "HELLO"
System.out.println(s);  // still "hello" — s unchanged!

s = s.toUpperCase();  // NOW s points to the new "HELLO" object
System.out.println(s);  // "HELLO"
```

Every String method that modifies returns a NEW String object. The original is unchanged.

**Why is String immutable?**
1. **String Pool safety** — multiple variables share the same object; mutation would break other references
2. **Thread safety** — no synchronization needed; strings can be shared across threads freely
3. **Security** — file paths, class names, network URLs can't be changed after validation
4. **Hash code caching** — String caches its hash code (computed once at first call); immutability guarantees it never becomes stale

---

## String Pool (String Interning)

```java
String a = "hello";    // goes to String Pool
String b = "hello";    // same object from pool!
String c = new String("hello");  // new object on HEAP (NOT pool)
String d = "hello".intern();     // explicitly get pool version

System.out.println(a == b);      // true  (same pool object)
System.out.println(a == c);      // false (c is on heap, not pool)
System.out.println(a == d);      // true  (d is pool version)
System.out.println(a.equals(c)); // true  (same content)
```

**String Pool lives in:** Metaspace (Java 7+; previously PermGen). Strings added to pool are eligible for GC when no references remain.

**What goes to String Pool automatically:**
- String literals: `"hello"`, `"world"`
- Compile-time constant expressions: `"hel" + "lo"` (compiler evaluates to `"hello"` and interns it)

**What does NOT go to Pool:**
- `new String("hello")` — always creates heap object
- Runtime-concatenated strings: `str1 + str2` (unless interned explicitly)

---

## String Comparison — ==  vs .equals()

| Method | Compares | Use For |
|--------|----------|---------|
| `==` | Reference (same object?) | NEVER for string content comparison |
| `.equals()` | Content (same chars?) | Content equality — always use this |
| `.equalsIgnoreCase()` | Content, case-insensitive | Case-insensitive comparison |
| `.compareTo()` | Lexicographic order | Sorting, ordering |
| `String.valueOf(null)` | — | Returns "null" (safe null handling) |

```java
String s1 = "Hello";
String s2 = "hello";

s1.equals(s2)               // false (case-sensitive)
s1.equalsIgnoreCase(s2)     // true
s1.compareTo(s2)            // negative (H < h in Unicode)
s1.compareToIgnoreCase(s2)  // 0 (equal ignoring case)

// Safe null comparison:
"hello".equals(userInput)   // safe — even if userInput is null, returns false, not NPE
// userInput.equals("hello") — NPE if userInput is null!
```

---

## Essential String Methods

```java
String s = "  Hello, World!  ";

// Length and access
s.length()          // 17 (including spaces)
s.charAt(7)         // 'W'
s.indexOf('o')      // 4 (first 'o')
s.lastIndexOf('o')  // 8 (last 'o')
s.indexOf("World")  // 7

// Modification (returns new String!)
s.trim()                  // "Hello, World!" (removes leading/trailing whitespace)
s.strip()                 // "Hello, World!" (Java 11+; Unicode-aware)
s.stripLeading()          // "Hello, World!  " (Java 11+)
s.stripTrailing()         // "  Hello, World!" (Java 11+)
s.toLowerCase()           // "  hello, world!  "
s.toUpperCase()           // "  HELLO, WORLD!  "
s.replace('l', 'r')       // "  Herro, Worrd!  "
s.replace("World", "Java")// "  Hello, Java!  "
s.replaceAll("[aeiou]", "*") // regex replace
s.replaceFirst("l", "L")  // replace first match only

// Extraction
s.substring(9)            // "World!  " (from index 9 to end)
s.substring(9, 14)        // "World" (index 9 inclusive to 14 exclusive)
s.split(", ")             // ["  Hello", "World!  "]
s.split(", ", 2)          // limit to 2 parts

// Check
s.contains("World")       // true
s.startsWith("  Hello")   // true
s.endsWith("!  ")         // true
s.isEmpty()               // false (has chars, even if spaces)
s.isBlank()               // false (Java 11+; checks if blank/whitespace only)
"".isEmpty()              // true
"  ".isBlank()            // true (Java 11+)

// Convert
s.toCharArray()           // char[] array
String.valueOf(42)        // "42" — converts int to String
String.valueOf(true)      // "true"
Integer.toString(42)      // "42"
String.format("%.2f", 3.14) // "3.14"

// Join (Java 8+)
String.join(", ", "a", "b", "c") // "a, b, c"
String.join("-", List.of("x","y")) // "x-y"

// Char queries
Character.isDigit('5')    // true
Character.isLetter('a')   // true
Character.isWhitespace(' ') // true
Character.toUpperCase('a')  // 'A'
```

---

## String Concatenation — Performance Deep Dive

```java
// Approach 1: + operator in a loop — TERRIBLE performance
String result = "";
for (int i = 0; i < 1000; i++) {
    result += i;  // creates 1000 intermediate String objects!
}
// Compiler converts each += to: result = new StringBuilder(result).append(i).toString()
// 1000 StringBuilder objects, 1000 strings — quadratic memory usage

// Approach 2: StringBuilder — CORRECT approach for dynamic building
StringBuilder sb = new StringBuilder();
for (int i = 0; i < 1000; i++) {
    sb.append(i);
}
String result = sb.toString();  // only one final String

// Common StringBuilder methods:
StringBuilder sb = new StringBuilder("Hello");
sb.append(" World");      // "Hello World"
sb.insert(5, ",");        // "Hello, World"
sb.delete(5, 6);          // "Hello World"
sb.replace(6, 11, "Java"); // "Hello Java"
sb.reverse();              // "avaJ olleH"
sb.toString();             // convert to String
sb.length();               // length
sb.charAt(0);             // 'H'
sb.setCharAt(0, 'h');     // "havaJ olleH"
```

**When compiler optimizes `+` automatically:**
```java
// These ARE optimized by compiler (compile-time constants):
String s = "Hello" + " " + "World";  // → single "Hello World" literal
final String a = "Hello";
String s2 = a + " World";  // a is final → compile-time constant → optimized

// These are NOT optimized:
String a = "Hello";  // not final
String s3 = a + " World";  // → new StringBuilder().append(a).append(" World").toString()
```

---

## StringBuilder vs StringBuffer

| | StringBuilder | StringBuffer |
|-|--------------|-------------|
| Thread safety | NOT thread-safe | Thread-safe (synchronized) |
| Performance | Faster | Slower (synchronization overhead) |
| Use case | Single-threaded (99% of cases) | Multi-threaded (rare) |

**Almost always use `StringBuilder`.** StringBuffer is a legacy class kept for backward compatibility.

---

## String.format() and Text Blocks

```java
// String.format() — printf-style formatting:
String msg = String.format("Name: %s, Age: %d, Score: %.2f", name, age, score);

// Format specifiers:
// %s — String
// %d — integer
// %f — floating-point (%10.2f — width 10, 2 decimal places)
// %n — newline (platform-independent; use in format strings)
// %b — boolean
// %c — char
// %-10s — left-align in 10-char field
// %05d — zero-pad to 5 digits: 42 → "00042"

// Text blocks (Java 15+) — multi-line strings:
// Delimited by triple double-quotes. Example:
// String json = triple-quote ... triple-quote;
// Leading whitespace is stripped based on the closing triple-quote position
```

---

## Common String Gotchas

```java
// 1. Null in concatenation — safe (converts null to "null"):
String s = null;
System.out.println("Value: " + s);  // "Value: null" — no NPE

// 2. Null in method call — NPE:
System.out.println(s.length());  // NullPointerException!

// 3. split() with regex meta-characters:
"a.b.c".split(".");   // WRONG! "." means any char in regex — returns []
"a.b.c".split("\\.");  // CORRECT! escaped dot — returns ["a","b","c"]
"a|b|c".split("\\|");  // pipe must be escaped too

// 4. String switch — null-safe check required:
String s = getInput();  // might return null
switch (s) {   // throws NullPointerException if s is null!
    case "a": ...
}
// Always check: if (s == null) { ... } before switch on String

// 5. charAt vs substring for single char:
"hello".charAt(1)        // 'e' (char)
"hello".substring(1, 2)  // "e" (String) — use when you need a String
```

---

## Interview Questions

### Basic

**Q1: Why is String immutable in Java?**
Three main reasons: (1) String Pool — strings are shared; mutation would corrupt other references. (2) Thread safety — immutable objects need no synchronization. (3) Security — strings used in class loading, network connections, file paths; mutation would be a security vulnerability. Bonus: hash code caching — String caches its hash, works because content never changes.

**Q2: What is the String Pool?**
A special area in Metaspace (Java 7+) where string literals are interned/cached. When you write `"hello"`, Java checks the pool; if "hello" exists, returns the same object. Saves memory by sharing equal string objects. `new String("hello")` bypasses the pool (creates heap object).

**Q3: What is the difference between `==` and `.equals()` for Strings?**
`==` compares object references (are they the same object?). `.equals()` compares content (are they the same sequence of characters?). For Strings, ALWAYS use `.equals()` for content comparison. `==` may work accidentally for pool strings but will fail for heap strings.

**Q4: What is the difference between StringBuilder and StringBuffer?**
StringBuilder: not thread-safe, faster. StringBuffer: thread-safe (all methods synchronized), slower. Use StringBuilder in single-threaded code (99% of cases). StringBuffer is a legacy class.

**Q5: What is the difference between `String`, `StringBuilder`, `StringBuffer`?**
String: immutable, thread-safe. StringBuilder: mutable, not thread-safe, fast. StringBuffer: mutable, thread-safe (synchronized), slower. Use String for final values, StringBuilder for building strings in loops.

### Intermediate

**Q6: What does `intern()` do?**
Puts the string in the String Pool (or returns the existing pool string if one with the same content exists). `"hello".intern()` returns the pool version. `new String("hello").intern()` also returns the pool version. After interning, `==` works for comparison. Rarely used in modern code.

**Q7: How does `+` concatenation work under the hood?**
Compiler converts `a + b` to `new StringBuilder().append(a).append(b).toString()`. In a loop, this creates a new StringBuilder every iteration — quadratic complexity. Use a single StringBuilder outside the loop for O(n) performance.

**Q8: What is a text block (Java 15)?**
A multi-line string literal delimited by triple double-quotes. Leading whitespace is stripped based on indentation of the closing triple-quote. Useful for: JSON, SQL, HTML strings in code. Avoids escape sequences for quotes within the block.

**Q9: What does `split(".")` return? What's the gotcha?**
The `.` is a regex metacharacter meaning "any character." `"a.b.c".split(".")` returns an empty array! To split on literal dot: `split("\\.")`. Always escape regex metacharacters: `\\.` for dot, `\\|` for pipe, `\\$` for dollar sign, etc.

**Q10: What is the `compareTo()` method on String?**
Returns negative if this string is lexicographically less than other, 0 if equal, positive if greater. Used to implement Comparable for String (allows String to be used in sorted collections). Comparison is character-by-character by Unicode value.

### Advanced / Tricky

**Q11: What is the output?**
```java
String a = "hello";
String b = "hello";
String c = new String("hello");
System.out.println(a == b);      // true (same pool object)
System.out.println(a == c);      // false (c on heap)
System.out.println(a.equals(c)); // true (same content)
```

**Q12: Why is `"literal".equals(variable)` preferred over `variable.equals("literal")`?**
If `variable` is null, `variable.equals("literal")` throws NullPointerException. `"literal".equals(variable)` returns false (no NPE) because the literal is never null. This is called "Yoda condition" — prevents accidental NPE.

**Q13: How does String caching of hash code work?**
String has a private field `hash` initialized to 0. On first call to `hashCode()`, the hash is computed and cached in `hash`. Subsequent calls return the cached value. This works ONLY because String is immutable — content never changes, so hash never becomes stale.

**Q14: What is the memory impact of many string literals in a large codebase?**
String Pool reduces memory by sharing equal literals. But the pool can grow large. In Java 7+, the pool is in the heap (Metaspace), making strings eligible for GC when no references exist. In Java 6 and earlier, the pool was in PermGen, which had a fixed size — many literals could cause PermGen OOM.

**Q15: How would you reverse a String?**
```java
// Simple: use StringBuilder
new StringBuilder("hello").reverse().toString()  // "olleh"

// Manual:
String s = "hello";
char[] chars = s.toCharArray();
for (int i = 0, j = chars.length-1; i < j; i++, j--) {
    char temp = chars[i]; chars[i] = chars[j]; chars[j] = temp;
}
new String(chars)
```

**Q16: How do you check if a String is a palindrome?**
```java
String s = "racecar";
// Method 1:
new StringBuilder(s).reverse().toString().equals(s)  // true
// Method 2 (O(n/2)):
boolean isPalindrome(String s) {
    int l = 0, r = s.length() - 1;
    while (l < r) {
        if (s.charAt(l++) != s.charAt(r--)) return false;
    }
    return true;
}
```

---

## Quick Reference

| Topic | Key Fact |
|-------|----------|
| Immutability | All String methods return new objects |
| String Pool | Literals shared; new String() bypasses pool |
| == vs equals | Always use equals() for content comparison |
| Concatenation | Use StringBuilder in loops (not +) |
| StringBuilder vs StringBuffer | SB: fast, not thread-safe. StringBuffer: slow, thread-safe |
| split(".") | GOTCHA: "." is regex any-char; use "\\\\." |
| null + string | Safe: produces "null"; string.method() on null → NPE |
| hash caching | String caches hash code; works because immutable |
| Java 11 methods | strip(), isBlank(), stripLeading(), stripTrailing() |
| Text blocks | Java 15+; triple-quote multi-line strings |
| String.format | %s=string, %d=int, %f=float, %.2f=2 decimal places |
