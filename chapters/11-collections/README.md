# Chapter 11 — Collections Framework

---

## ELI5 — Explain Like You're 10

Arrays are like a row of fixed-size boxes. Java Collections are like different types of containers:
- **ArrayList** — like a stretchy list that can grow and shrink
- **LinkedList** — like a chain where each link knows the next
- **HashMap** — like a dictionary: word (key) → meaning (value)
- **HashSet** — like a bag that refuses duplicates
- **TreeMap** — like a sorted dictionary, always in alphabetical order
- **PriorityQueue** — like a hospital waiting room: sickest person goes first

---

## Background

The Java Collections Framework was introduced in Java 2. It provides: interfaces (what), implementations (how), and algorithms (utility methods). A core design principle: programming to interfaces (`List<String>` not `ArrayList<String>`).

---

## Collections Hierarchy — The Complete Map

```
Iterable<E>
└── Collection<E>
    ├── List<E>              (ordered, indexed, duplicates allowed)
    │   ├── ArrayList<E>     (dynamic array)
    │   ├── LinkedList<E>    (doubly linked list — also implements Deque)
    │   ├── Vector<E>        (legacy, synchronized)
    │   └── Stack<E>         (legacy, extends Vector)
    ├── Set<E>               (no duplicates)
    │   ├── HashSet<E>       (hash table, no order)
    │   ├── LinkedHashSet<E> (insertion order)
    │   └── SortedSet<E>
    │       └── NavigableSet<E>
    │           └── TreeSet<E> (natural/custom order)
    └── Queue<E>             (FIFO, head/tail)
        ├── PriorityQueue<E> (heap-based priority)
        ├── ArrayDeque<E>    (double-ended queue — also implements Deque)
        └── Deque<E>         (double-ended queue interface)
            ├── ArrayDeque<E>
            └── LinkedList<E>

Map<K,V>                     (key-value pairs, keys unique)
├── HashMap<K,V>             (hash table, no order)
├── LinkedHashMap<K,V>       (insertion/access order)
├── SortedMap<K,V>
│   └── NavigableMap<K,V>
│       └── TreeMap<K,V>     (sorted by key)
├── Hashtable<K,V>           (legacy, synchronized)
└── ConcurrentHashMap<K,V>   (thread-safe, in java.util.concurrent)
```

---

## List — ArrayList vs LinkedList

```java
// ArrayList:
List<String> list = new ArrayList<>();
list.add("a");         // O(1) amortized (O(n) when resize needed)
list.add(1, "b");      // O(n) — shifts elements right
list.get(2);           // O(1) — direct index access
list.remove(0);        // O(n) — shifts elements left
list.size();           // O(1)
list.contains("a");    // O(n) — linear scan

// LinkedList:
List<String> ll = new LinkedList<>();  // also Deque<String>
ll.add("a");         // O(1) — add to tail
ll.add(0, "b");      // O(1) — add to head (if index=0); O(n) middle
ll.get(2);           // O(n) — must traverse from head!
ll.remove(0);        // O(1) — remove head
```

**When to use which:**
- **ArrayList**: default choice. Random access O(1), append O(1). Use unless frequent inserts/deletes at arbitrary positions.
- **LinkedList**: when you need frequent inserts/deletes at head/tail (implements Deque). **Not** for random access. Worse cache performance due to pointer-chasing.

**ArrayList capacity and resizing:**
```java
// Default initial capacity: 10. Grows by 50%: 10 → 15 → 22 → 33...
List<String> list = new ArrayList<>(1000);  // pre-size if you know approximate count
list.trimToSize();  // shrink internal array to current size
list.ensureCapacity(500);  // ensure at least 500 capacity without reallocation
```

---

## Set — HashSet, LinkedHashSet, TreeSet

```java
// HashSet — unordered, O(1) average for add/remove/contains:
Set<String> set = new HashSet<>();
set.add("apple");
set.add("banana");
set.add("apple");  // duplicate — ignored
set.contains("apple");   // O(1) average
set.size();              // 2

// LinkedHashSet — maintains INSERTION ORDER, otherwise like HashSet:
Set<String> lhs = new LinkedHashSet<>();
lhs.add("c"); lhs.add("a"); lhs.add("b");
System.out.println(lhs);  // [c, a, b] — insertion order

// TreeSet — sorted order, O(log n) for add/remove/contains:
Set<Integer> ts = new TreeSet<>();
ts.add(5); ts.add(2); ts.add(8); ts.add(1);
System.out.println(ts);   // [1, 2, 5, 8] — sorted!

// TreeSet navigation:
((TreeSet<Integer>)ts).first()     // 1 (smallest)
((TreeSet<Integer>)ts).last()      // 8 (largest)
((TreeSet<Integer>)ts).floor(6)    // 5 (greatest <= 6)
((TreeSet<Integer>)ts).ceiling(6)  // 8 (smallest >= 6)
((TreeSet<Integer>)ts).headSet(5)  // [1, 2] (elements < 5)
((TreeSet<Integer>)ts).tailSet(5)  // [5, 8] (elements >= 5)
```

---

## Map — HashMap, LinkedHashMap, TreeMap

```java
// HashMap — most common, O(1) average, unordered:
Map<String, Integer> map = new HashMap<>();
map.put("apple", 3);
map.put("banana", 5);
map.get("apple");           // 3
map.get("cherry");          // null (not "cherry" not found")
map.getOrDefault("cherry", 0);  // 0 — safer than get when key might be missing
map.containsKey("apple");   // true
map.containsValue(3);       // true (O(n) linear scan)
map.remove("apple");        // removes entry, returns old value (3)
map.put("apple", 10);
map.replace("apple", 10, 20);  // replace only if current value is 10

// putIfAbsent — only puts if key is absent:
map.putIfAbsent("cherry", 1);  // adds cherry→1
map.putIfAbsent("banana", 99); // does nothing (banana exists)

// computeIfAbsent — compute and store if absent:
Map<String, List<String>> grouping = new HashMap<>();
grouping.computeIfAbsent("fruits", k -> new ArrayList<>()).add("apple");

// merge — combine values:
Map<String, Integer> counts = new HashMap<>();
counts.merge("apple", 1, Integer::sum);  // first time: put 1
counts.merge("apple", 1, Integer::sum);  // second time: add 1 to existing: 2

// Iterate:
for (Map.Entry<String, Integer> entry : map.entrySet()) {
    System.out.println(entry.getKey() + " → " + entry.getValue());
}
map.forEach((k, v) -> System.out.println(k + " → " + v));
map.keySet()    // Set of keys
map.values()    // Collection of values (can have duplicates!)
map.entrySet()  // Set of Map.Entry<K,V> pairs

// LinkedHashMap — maintains insertion order:
Map<String, Integer> lhm = new LinkedHashMap<>();

// LinkedHashMap — access-order (LRU cache base):
Map<String, Integer> lru = new LinkedHashMap<>(16, 0.75f, true) {
    @Override protected boolean removeEldestEntry(Map.Entry e) {
        return size() > 100;  // max 100 entries
    }
};

// TreeMap — sorted by key:
Map<String, Integer> tm = new TreeMap<>();
tm.put("banana", 2); tm.put("apple", 1); tm.put("cherry", 3);
System.out.println(tm);  // {apple=1, banana=2, cherry=3}
((TreeMap<String,Integer>)tm).firstKey()  // "apple"
((TreeMap<String,Integer>)tm).lastKey()   // "cherry"
```

---

## Queue and Deque

```java
// Queue — FIFO:
Queue<String> queue = new ArrayDeque<>();  // prefer over LinkedList for queues
queue.offer("a");   // add to tail (returns false if full; or true)
queue.add("b");     // add to tail (throws exception if full)
queue.peek();       // look at head without removing — null if empty
queue.element();    // look at head — throws NoSuchElementException if empty
queue.poll();       // remove and return head — null if empty
queue.remove();     // remove and return head — throws exception if empty

// Deque — double-ended queue (stack + queue):
Deque<String> deque = new ArrayDeque<>();
deque.offerFirst("a");  // add to front
deque.offerLast("b");   // add to back
deque.peekFirst();      // look at front
deque.peekLast();       // look at back
deque.pollFirst();      // remove from front
deque.pollLast();       // remove from back
// Stack operations via Deque:
deque.push("x");    // = addFirst — push to top of stack
deque.pop();        // = removeFirst — pop from top of stack
deque.peek();       // = peekFirst — look at top

// PriorityQueue — min-heap by default:
PriorityQueue<Integer> pq = new PriorityQueue<>();
pq.offer(5); pq.offer(2); pq.offer(8);
pq.poll();  // 2 (smallest first — natural order)

// Max-heap:
PriorityQueue<Integer> maxPq = new PriorityQueue<>(Comparator.reverseOrder());
maxPq.offer(5); maxPq.offer(2); maxPq.offer(8);
maxPq.poll();  // 8 (largest first)

// Custom priority:
PriorityQueue<String> byLength = new PriorityQueue<>(Comparator.comparingInt(String::length));
```

---

## Collections Utility Class

```java
import java.util.Collections;

List<Integer> list = new ArrayList<>(Arrays.asList(5, 2, 8, 1, 9));

Collections.sort(list);                    // sort ascending
Collections.sort(list, Comparator.reverseOrder());  // sort descending
Collections.shuffle(list);                 // random order
Collections.reverse(list);                 // reverse in place
Collections.rotate(list, 2);              // rotate right by 2
Collections.swap(list, 0, 4);             // swap elements at indices 0 and 4

Collections.max(list);                     // maximum element
Collections.min(list);                     // minimum element
Collections.frequency(list, 5);           // how many times 5 appears
Collections.disjoint(list, other);        // true if no common elements

Collections.nCopies(5, "hello");          // [hello, hello, hello, hello, hello]
Collections.singleton("only");            // immutable Set with one element
Collections.emptyList()                    // immutable empty list
Collections.emptyMap()                     // immutable empty map

// Wrap for thread safety:
List<String> syncList = Collections.synchronizedList(new ArrayList<>());
Map<String, Integer> syncMap = Collections.synchronizedMap(new HashMap<>());

// Wrap for read-only:
List<String> unmodifiable = Collections.unmodifiableList(list);
unmodifiable.add("x");  // UnsupportedOperationException!
```

---

## Immutable Collections (Java 9+)

```java
// Java 9+ factory methods — truly immutable:
List<String> list = List.of("a", "b", "c");
Set<String> set = Set.of("x", "y", "z");
Map<String, Integer> map = Map.of("key1", 1, "key2", 2);
Map<String, Integer> bigMap = Map.ofEntries(
    Map.entry("a", 1),
    Map.entry("b", 2),
    Map.entry("c", 3)
);

// Properties of List.of():
list.add("d");   // UnsupportedOperationException
list.set(0, "x"); // UnsupportedOperationException
list.contains(null);  // NullPointerException — nulls not allowed!

// Set.of() — order not guaranteed, no duplicates:
Set.of("a", "a");  // IllegalArgumentException — no duplicates!
```

---

## Choosing the Right Collection

| Need | Best Choice |
|------|-------------|
| Ordered, indexed, random access | `ArrayList<E>` |
| Frequent head/tail inserts | `ArrayDeque<E>` or `LinkedList<E>` |
| No duplicates, fast lookup | `HashSet<E>` |
| No duplicates, sorted | `TreeSet<E>` |
| No duplicates, insertion order | `LinkedHashSet<E>` |
| Key-value pairs, fast lookup | `HashMap<K,V>` |
| Key-value, sorted by key | `TreeMap<K,V>` |
| Key-value, insertion/access order | `LinkedHashMap<K,V>` |
| FIFO queue | `ArrayDeque<E>` (use as Queue) |
| Priority queue / min-heap | `PriorityQueue<E>` |
| Stack | `ArrayDeque<E>` (use push/pop) — NOT `Stack` class |
| Thread-safe | `ConcurrentHashMap`, `CopyOnWriteArrayList` (java.util.concurrent) |

---

## Interview Questions

### Basic

**Q1: What is the difference between List, Set, and Map?**
List: ordered, indexed, allows duplicates. Set: unordered (usually), no duplicates. Map: key-value pairs, keys are unique. Set and Map keys are identified by `equals()` and `hashCode()`.

**Q2: What is the difference between ArrayList and LinkedList?**
ArrayList: backed by dynamic array, O(1) random access, O(n) insert/delete in middle. LinkedList: doubly-linked list, O(n) random access, O(1) insert/delete at head/tail. ArrayList is usually preferred.

**Q3: What is the difference between HashMap and TreeMap?**
HashMap: O(1) average get/put/remove, no ordering, allows one null key. TreeMap: O(log n) operations, keys sorted in natural or custom order, no null keys.

**Q4: How does HashSet ensure no duplicates?**
Uses a HashMap internally — element is the key, a dummy PRESENT object is the value. Duplicate check uses `equals()` and `hashCode()`. If `hashCode()` returns same bucket and `equals()` returns true, element is not added.

**Q5: What is the difference between `add()` and `offer()` in Queue?**
Both add to queue. `add()` throws `IllegalStateException` if the queue is full (capacity-bounded). `offer()` returns false instead. For unbounded queues (ArrayDeque, LinkedList), both behave the same.

### Intermediate

**Q6: What is the load factor in HashMap? Why does it matter?**
Load factor (default 0.75) determines when to resize: when `size > capacity * loadFactor`, the map rehashes (doubles capacity, redistributes entries). Lower load factor → fewer collisions, more memory. Higher → more collisions, less memory. 0.75 is the balanced default.

**Q7: What is the difference between `remove()` and `poll()` in Queue?**
`poll()` removes and returns head, returns null if empty. `remove()` removes and returns head, throws `NoSuchElementException` if empty. Prefer `poll()` in code that handles empty queues.

**Q8: What happens if you modify a collection while iterating with for-each?**
`ConcurrentModificationException` is thrown (fail-fast behavior). Use Iterator's `remove()` method, or `removeIf()`, or iterate over a copy, or use `CopyOnWriteArrayList` (thread-safe).

**Q9: What is `LinkedHashMap` and how can it be used as an LRU cache?**
LinkedHashMap maintains a doubly-linked list of entries. Constructor `new LinkedHashMap(capacity, loadFactor, accessOrder=true)` tracks access order. Override `removeEldestEntry()` to evict the least-recently-accessed entry when size exceeds limit.

**Q10: What is `Comparable` vs `Comparator`?**
`Comparable`: interface on the object itself (`int compareTo(T other)`) — defines natural order. `Comparator`: external comparator object (`int compare(T a, T b)`) — defines custom order. Use Comparable for the "default" natural order; use Comparator for alternative orders or for classes you don't own.

### Advanced / Tricky

**Q11: How does HashMap work internally in Java 8+?**
Array of "buckets" (Node linked lists). Key's hashCode() determines bucket index (after spread/scramble). If multiple keys hash to same bucket (collision), they form a linked list. Java 8+: if a bucket's linked list exceeds 8 entries AND total capacity >= 64, it's converted to a Red-Black Tree (O(log n) operations). Reverts to linked list if entries drop below 6.

**Q12: What is `ConcurrentModificationException`? How to avoid it?**
Thrown when a collection is structurally modified while being iterated (e.g., add/remove during for-each). "Fail-fast" behavior — detected by checking modCount. Avoid: use `iterator.remove()`, `list.removeIf()`, stream pipeline (creates new stream from snapshot), or concurrent collections.

**Q13: What is the difference between `fail-fast` and `fail-safe` iterators?**
Fail-fast: throws ConcurrentModificationException if collection is modified during iteration (ArrayList, HashMap). Fail-safe: operates on a copy, doesn't throw (CopyOnWriteArrayList, ConcurrentHashMap). Fail-safe has overhead (copying); fail-fast catches bugs early.

**Q14: Why should you use `ArrayDeque` instead of `Stack` or `LinkedList` as a stack?**
`Stack` extends `Vector` (legacy, synchronized overhead, inheritance design flaw). `LinkedList` has pointer overhead per element. `ArrayDeque` is an array-based double-ended queue — fast, no synchronization, cache-friendly, recommended by Java docs for both stack and queue use.

**Q15: What is the contract between `equals()` and `hashCode()` for HashMap?**
If `a.equals(b)` is true, then `a.hashCode() == b.hashCode()` must be true. If `a.hashCode() == b.hashCode()`, `a.equals(b)` may be true or false (collision). Breaking: if equals returns true but hashCodes differ — key can never be found in HashMap after put(). If hashCodes equal but equals returns false — creates collisions (performance issue).

**Q16: What is `List.copyOf()` vs `Collections.unmodifiableList()`?**
`Collections.unmodifiableList(list)`: a view of the original list — changes to the original are visible through the view. `List.copyOf(list)` (Java 10+): creates an independent copy — changes to original are NOT reflected. Both throw `UnsupportedOperationException` on mutation. `List.copyOf` also rejects null elements.

**Q17: How do you count frequency of elements using a Map?**
```java
Map<String, Integer> freq = new HashMap<>();
for (String word : words) {
    freq.merge(word, 1, Integer::sum);
    // Or: freq.put(word, freq.getOrDefault(word, 0) + 1);
}
```

---

## Quick Reference

| Collection | Order | Duplicates | Null | Thread-safe | Access |
|-----------|-------|-----------|------|------------|--------|
| ArrayList | Insertion | Yes | Yes | No | O(1) get |
| LinkedList | Insertion | Yes | Yes | No | O(n) get |
| HashSet | None | No | One | No | O(1) avg |
| LinkedHashSet | Insertion | No | One | No | O(1) avg |
| TreeSet | Sorted | No | No | No | O(log n) |
| HashMap | None | Keys: No | One null key | No | O(1) avg |
| LinkedHashMap | Insertion/Access | Keys: No | One null key | No | O(1) avg |
| TreeMap | Key-sorted | Keys: No | No null key | No | O(log n) |
| ArrayDeque | FIFO/LIFO | Yes | No | No | O(1) ends |
| PriorityQueue | Priority | Yes | No | No | O(log n) poll |
