# Chapter 15 — Optional & Date/Time API

---

## ELI5 — Explain Like You're 10

**Optional** is like a gift box. It might have a toy inside, or it might be empty. Before you reach in, you check if there's something there. This way you never get surprised by grabbing nothing (null).

**Date/Time API** — Before Java 8, dealing with dates was like an old messy calendar covered in sticky notes. Java 8's new API is like a shiny digital calendar: clear, organized, and it handles time zones properly.

---

## Background

**Optional** was introduced in Java 8 to deal with the "billion-dollar mistake" — null. Null is the source of NullPointerExceptions everywhere. Optional is a container object that explicitly represents "might be absent."

**Date/Time API** (java.time) replaced `java.util.Date` and `java.util.Calendar`, which were poorly designed, mutable, not thread-safe, and confusing. The new API is immutable, thread-safe, and expressive.

---

## Optional — Complete Guide

### Creating Optional

```java
// Present Optional:
Optional<String> opt1 = Optional.of("hello");     // throws NPE if null!
Optional<String> opt2 = Optional.ofNullable(name); // OK if name is null

// Empty Optional:
Optional<String> empty = Optional.empty();

// DO NOT use Optional.get() without checking:
String value = opt1.get();  // throws NoSuchElementException if empty!
```

### Checking and Accessing

```java
Optional<String> opt = Optional.ofNullable(getName());

// Check presence:
opt.isPresent();   // true if value exists
opt.isEmpty();     // true if empty (Java 11+)

// Get with default:
String v1 = opt.orElse("default");           // return value or default
String v2 = opt.orElseGet(() -> computeDefault()); // lazy default (only computed if empty)
String v3 = opt.orElseThrow();               // throw NoSuchElementException if empty (Java 10+)
String v4 = opt.orElseThrow(() -> new IllegalStateException("Name required")); // custom exception

// Conditional action:
opt.ifPresent(s -> System.out.println("Found: " + s));  // run if present
opt.ifPresentOrElse(                                      // Java 9+
    s -> System.out.println("Found: " + s),
    () -> System.out.println("Not found")
);
```

### Transforming Optional

```java
Optional<String> name = Optional.of("alice");

// map — transform the value if present:
Optional<Integer> length = name.map(String::length);  // Optional[5]
Optional<String> upper = name.map(String::toUpperCase);  // Optional["ALICE"]

// flatMap — when the transform itself returns Optional:
Optional<String> email = name.flatMap(n -> userRepo.findEmail(n));
// Without flatMap: name.map(userRepo::findEmail) → Optional<Optional<String>>!

// filter — keep only if condition is true:
Optional<String> longName = name.filter(s -> s.length() > 3);  // Optional["alice"]

// or — return another Optional if this is empty (Java 9+):
Optional<String> result = name.or(() -> Optional.of("unknown"));

// stream — convert to Stream (Java 9+):
name.stream().collect(Collectors.toList());  // [alice] or []
```

### Optional Anti-Patterns

```java
// BAD — use Optional like null (defeats the purpose):
if (opt.isPresent()) {
    String v = opt.get();  // same as null check + dereference
}
// Better: use map, ifPresent, orElse

// BAD — Optional as method parameter:
void process(Optional<String> name) { }  // verbose, awkward for callers
// Better: overload or use @Nullable

// BAD — Optional in collections:
Map<String, Optional<String>> map = new HashMap<>();  // very awkward
// Use Map.getOrDefault() instead

// BAD — Optional for primitives:
Optional<Integer> count = ...  // uses boxing
// Better: OptionalInt, OptionalLong, OptionalDouble

// GOOD — use Optional for return types:
Optional<User> findById(long id) { ... }
// Caller: findById(42).map(User::getName).orElse("Unknown");
```

---

## java.time — Date/Time API (Java 8+)

### Core Classes

| Class | Represents | Mutable? |
|-------|------------|---------|
| `LocalDate` | Date only (year-month-day), no time, no timezone | No |
| `LocalTime` | Time only (hour:minute:second.nano), no date | No |
| `LocalDateTime` | Date + time, no timezone | No |
| `ZonedDateTime` | Date + time + timezone | No |
| `Instant` | Point in time (UTC epoch nanos) | No |
| `Duration` | Amount of time in seconds/nanos | No |
| `Period` | Amount of time in years/months/days | No |
| `ZoneId` | Timezone identifier ("America/New_York") | — |
| `OffsetDateTime` | Date + time + UTC offset (not full zone) | No |

### LocalDate

```java
// Creating:
LocalDate today = LocalDate.now();
LocalDate birthday = LocalDate.of(1990, Month.JUNE, 15);
LocalDate birthday2 = LocalDate.of(1990, 6, 15);
LocalDate parsed = LocalDate.parse("2024-01-15");  // ISO-8601 format
LocalDate parsed2 = LocalDate.parse("15/01/2024", DateTimeFormatter.ofPattern("dd/MM/yyyy"));

// Accessing:
today.getYear()        // 2024
today.getMonth()       // Month.JANUARY
today.getMonthValue()  // 1
today.getDayOfMonth()  // 15
today.getDayOfWeek()   // DayOfWeek.MONDAY
today.getDayOfYear()   // 15
today.isLeapYear()     // false

// Manipulation (returns new instance — immutable):
today.plusDays(7)           // one week later
today.plusMonths(3)         // three months later
today.plusYears(1)          // next year
today.minusDays(30)         // 30 days ago
today.withDayOfMonth(1)     // first of this month
today.withMonth(12)         // December of this year

// Comparison:
birthday.isBefore(today)    // true
birthday.isAfter(today)     // false
birthday.isEqual(today)     // false

// Period between dates:
Period age = Period.between(birthday, today);
age.getYears();   // e.g., 34
age.getMonths();  // months since last birthday
age.getDays();    // days since last month-anniversary
```

### LocalTime and LocalDateTime

```java
LocalTime now = LocalTime.now();
LocalTime t = LocalTime.of(14, 30, 0);  // 14:30:00
LocalTime t2 = LocalTime.parse("14:30:00");

t.getHour();    // 14
t.getMinute();  // 30
t.getSecond();  // 0
t.getNano();    // 0

t.plusHours(2)    // 16:30:00
t.minusMinutes(15) // 14:15:00
t.isBefore(LocalTime.NOON)  // false

LocalDateTime dt = LocalDateTime.now();
LocalDateTime dt2 = LocalDateTime.of(LocalDate.now(), LocalTime.of(9, 0));
LocalDateTime dt3 = LocalDate.now().atTime(9, 0);

// Combine:
LocalDateTime combined = LocalDate.of(2024, 1, 15).atTime(14, 30);
```

### ZonedDateTime and Instant

```java
// Instant — absolute point in time (UTC):
Instant now = Instant.now();
Instant epoch = Instant.EPOCH;
long epochSeconds = now.getEpochSecond();
now.plus(Duration.ofHours(1));

// ZonedDateTime — Instant + timezone:
ZoneId utc = ZoneId.of("UTC");
ZoneId nyc = ZoneId.of("America/New_York");
ZoneId london = ZoneId.of("Europe/London");
ZoneId.systemDefault();  // JVM's default timezone

ZonedDateTime nowInNYC = ZonedDateTime.now(nyc);
ZonedDateTime nowInLondon = nowInNYC.withZoneSameInstant(london);  // convert timezone

// Convert:
Instant instant = nowInNYC.toInstant();
ZonedDateTime fromInstant = instant.atZone(nyc);

// DateTimeFormatter:
DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
String formatted = nowInNYC.format(fmt);  // "15/01/2024 14:30:00"
ZonedDateTime parsed = ZonedDateTime.parse("2024-01-15T14:30:00+05:30[Asia/Kolkata]");
```

### Duration and Period

```java
// Duration — time-based (hours, minutes, seconds, nanos):
Duration twoHours = Duration.ofHours(2);
Duration ninetyMins = Duration.ofMinutes(90);
Duration gap = Duration.between(LocalTime.of(9, 0), LocalTime.of(17, 30));
gap.toHours();    // 8
gap.toMinutes();  // 510

// Period — date-based (years, months, days):
Period threeMonths = Period.ofMonths(3);
Period age = Period.between(birthday, LocalDate.now());
age.getYears();   // years component

// Add to date/time:
LocalDate future = LocalDate.now().plus(Period.ofMonths(6));
LocalDateTime later = LocalDateTime.now().plus(Duration.ofHours(3));
```

---

## Migration from Legacy Date/Time

```java
// java.util.Date → java.time:
Date legacyDate = new Date();
Instant instant = legacyDate.toInstant();
LocalDateTime ldt = instant.atZone(ZoneId.systemDefault()).toLocalDateTime();

// java.time → java.util.Date (for legacy APIs):
Date backToDate = Date.from(LocalDateTime.now()
    .atZone(ZoneId.systemDefault()).toInstant());

// java.util.Calendar → java.time:
Calendar cal = Calendar.getInstance();
ZonedDateTime zdt = cal.toInstant().atZone(cal.getTimeZone().toZoneId());
```

---

## Interview Questions

### Optional

**Q1: What is Optional and why was it introduced?**
A container class that may or may not hold a non-null value. Introduced in Java 8 to represent "value might be absent" explicitly, avoiding null returns and NullPointerExceptions. Makes API intent clear.

**Q2: What is the difference between `Optional.of()` and `Optional.ofNullable()`?**
`of(value)` creates Optional with non-null value — throws NullPointerException if value is null. `ofNullable(value)` creates Optional with value, or empty Optional if value is null. Use `ofNullable` when value might be null.

**Q3: What is the difference between `orElse()` and `orElseGet()`?**
`orElse(default)` always evaluates the default expression even if Optional has a value. `orElseGet(() -> computeDefault())` only calls the supplier if Optional is empty (lazy). Prefer `orElseGet` when the default is expensive to compute.

**Q4: Should Optional be used as a method parameter?**
No — it's awkward for callers (they have to wrap values in Optional) and the intent is usually better expressed with overloading or @Nullable annotation. Optional is designed for return types.

**Q5: What is `Optional.flatMap()`?**
Used when the mapping function returns an Optional. Without flatMap: `opt.map(fn)` would give `Optional<Optional<T>>`. With flatMap: `opt.flatMap(fn)` flattens it to `Optional<T>`.

### Date/Time

**Q6: What are the main problems with `java.util.Date`?**
Mutable (not thread-safe), confusing API (month is 0-indexed, year is offset from 1900), no clear separation of date/time/timezone concerns, no formatting built in, toString outputs system timezone (misleading).

**Q7: What is the difference between `LocalDate`, `LocalDateTime`, and `ZonedDateTime`?**
`LocalDate`: date only, no time, no timezone. `LocalDateTime`: date + time, no timezone (represents "wall clock time"). `ZonedDateTime`: date + time + timezone (represents absolute moment in time relative to timezone rules).

**Q8: What is `Instant`?**
A point on the timeline in UTC, stored as seconds + nanoseconds since Unix epoch (1970-01-01T00:00:00Z). Independent of timezone. Used for timestamps, duration calculations. Convert to local time with `.atZone(ZoneId)`.

**Q9: What is the difference between `Duration` and `Period`?**
`Duration`: time-based amount (hours, minutes, seconds, nanoseconds). Used with `LocalTime`, `LocalDateTime`, `Instant`. `Period`: date-based amount (years, months, days). Used with `LocalDate`. They're not interchangeable.

**Q10: How do you format and parse dates in java.time?**
`DateTimeFormatter.ofPattern("pattern")` for custom patterns, or predefined formatters like `DateTimeFormatter.ISO_LOCAL_DATE`. Format: `localDate.format(formatter)`. Parse: `LocalDate.parse("string", formatter)`. Thread-safe (unlike `SimpleDateFormat`).

### Advanced / Tricky

**Q11: Why is `Optional.get()` considered bad practice?**
It throws `NoSuchElementException` if the Optional is empty — same problem as calling a method on null. Better alternatives: `orElse()`, `orElseGet()`, `orElseThrow()`, `ifPresent()`, `map()`. If you use `get()`, you should always check `isPresent()` first — but that defeats Optional's functional style.

**Q12: Why are java.time classes immutable?**
Thread safety — immutable objects can be freely shared between threads. Correctness — no accidental mutation through shared references. Predictability — "modifying" a date always returns a new object; the original is unchanged. This is why all modification methods (`plusDays`, etc.) return new objects.

**Q13: What is the difference between `ZonedDateTime` and `OffsetDateTime`?**
`OffsetDateTime` has a fixed offset from UTC (e.g., +05:30). `ZonedDateTime` has a full timezone (e.g., "Asia/Kolkata") which includes DST rules and historical changes. For storing timestamps, `Instant` or `OffsetDateTime` is better (timezone rules can change); for displaying local time, `ZonedDateTime` is better.

**Q14: How do you get the number of days between two dates?**
```java
LocalDate start = LocalDate.of(2024, 1, 1);
LocalDate end = LocalDate.of(2024, 3, 31);
long days = ChronoUnit.DAYS.between(start, end);  // 90
// Or: start.until(end, ChronoUnit.DAYS);  // same
// Period.between gives years/months/days components, not total days
```

**Q15: Is `SimpleDateFormat` thread-safe?**
No — `SimpleDateFormat` is NOT thread-safe. It has mutable internal state. If shared between threads, it causes subtle bugs. `DateTimeFormatter` (java.time) IS thread-safe (immutable). Always use `DateTimeFormatter` for new code.

---

## Quick Reference

| Optional Method | Action |
|----------------|--------|
| `of(v)` | Present; NPE if null |
| `ofNullable(v)` | Present or empty |
| `empty()` | Empty Optional |
| `isPresent()` | Check presence |
| `isEmpty()` | Check absence (Java 11+) |
| `get()` | Value or NoSuchElementException |
| `orElse(d)` | Value or default |
| `orElseGet(fn)` | Value or lazy default |
| `orElseThrow(fn)` | Value or throw |
| `map(fn)` | Transform value |
| `flatMap(fn)` | Transform to Optional |
| `filter(pred)` | Filter value |
| `ifPresent(cons)` | Run if present |

| java.time Class | Use Case |
|----------------|---------|
| `LocalDate` | Date without time/timezone |
| `LocalTime` | Time without date/timezone |
| `LocalDateTime` | Date+time without timezone |
| `ZonedDateTime` | Full date+time+timezone |
| `Instant` | UTC timestamp |
| `Duration` | Time-based amount |
| `Period` | Date-based amount |
| `DateTimeFormatter` | Format/parse dates |
