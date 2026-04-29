# Chapter 10 — Arrays

---

## ELI5 — Explain Like You're 10

An array is like a row of labeled boxes in a row:
```
[0] [1] [2] [3] [4]
 5   3   8   1   9
```
Each box has a NUMBER (index, starting from 0) and holds ONE value. Arrays are FIXED SIZE — you decide how many boxes when you create them, and you can't add or remove boxes later.

---

## Background

Arrays are the most fundamental data structure in Java. All higher-level collections (ArrayList, etc.) are built on top of arrays. Understanding arrays well is essential for algorithmic problem-solving and interviews.

---

## Array Fundamentals

```java
// Declaration + Allocation:
int[] arr = new int[5];          // [0, 0, 0, 0, 0] — default values
int[] arr2 = {5, 3, 8, 1, 9};   // array literal — size inferred
int[] arr3 = new int[]{5, 3, 8}; // explicit with new

// Access:
arr[0] = 10;         // set first element
int val = arr[0];    // get first element: 10
int last = arr[arr.length - 1];  // last element (length-1 is last index)

// WRONG — throws ArrayIndexOutOfBoundsException:
arr[5] = 10;  // valid indices: 0 to arr.length-1 (0 to 4 here)
arr[-1] = 10; // negative indices not allowed (unlike Python!)

// Default values for new arrays:
// int/long/byte/short/float/double → 0 / 0.0
// boolean → false
// char → '\u0000' (null char)
// Objects (String, etc.) → null
```

---

## 2D and Multi-Dimensional Arrays

```java
// 2D array — "array of arrays":
int[][] matrix = new int[3][4];   // 3 rows, 4 columns
matrix[0][0] = 1;
matrix[2][3] = 99;

// 2D literal:
int[][] grid = {
    {1, 2, 3},
    {4, 5, 6},
    {7, 8, 9}
};
System.out.println(grid[1][2]);  // 6

// Jagged arrays — rows of different lengths:
int[][] jagged = new int[3][];  // 3 rows, lengths unspecified
jagged[0] = new int[]{1, 2};
jagged[1] = new int[]{3, 4, 5};
jagged[2] = new int[]{6};

// Length:
grid.length       // 3 (number of rows)
grid[0].length    // 3 (columns in row 0)

// Iteration:
for (int[] row : grid) {
    for (int val : row) {
        System.out.print(val + " ");
    }
    System.out.println();
}
```

---

## java.util.Arrays — Essential Utility Methods

```java
import java.util.Arrays;

int[] arr = {5, 3, 8, 1, 9, 2};

// Sort:
Arrays.sort(arr);            // in-place sort — modifies arr: [1,2,3,5,8,9]
// Sort a range:
Arrays.sort(arr, 1, 4);     // sort indices 1..3 only (4 is exclusive)

// Binary search (array MUST be sorted first!):
int idx = Arrays.binarySearch(arr, 5);  // returns index of 5, or negative if not found

// Copy:
int[] copy = Arrays.copyOf(arr, arr.length);       // full copy
int[] partial = Arrays.copyOf(arr, 3);              // first 3 elements
int[] range = Arrays.copyOfRange(arr, 2, 5);        // indices 2..4

// Fill:
Arrays.fill(arr, 0);         // all elements = 0
Arrays.fill(arr, 1, 4, 7);  // indices 1..3 = 7

// Compare:
int[] a = {1, 2, 3};
int[] b = {1, 2, 3};
a == b              // false (different objects)
Arrays.equals(a, b) // true (same contents)
Arrays.equals(grid1, grid2)  // for 2D, only checks if same row objects! Use:
Arrays.deepEquals(grid1, grid2)  // true for equal 2D arrays

// Print:
System.out.println(arr);            // [I@1a2b3c (useless hash!)
System.out.println(Arrays.toString(arr));      // [1, 2, 3, 5, 8, 9]
System.out.println(Arrays.deepToString(grid)); // [[1,2,3],[4,5,6],[7,8,9]]

// Stream (Java 8+):
Arrays.stream(arr).sum()             // sum all
Arrays.stream(arr).average()         // OptionalDouble
Arrays.stream(arr).max()             // OptionalInt
Arrays.stream(arr).filter(x -> x > 5).toArray()
```

---

## Arrays vs ArrayList

| Feature | Array | ArrayList |
|---------|-------|---------|
| Size | Fixed at creation | Dynamic (grows/shrinks) |
| Type | Primitive or object | Object only (autoboxing for primitives) |
| Performance | Better for random access, no boxing | Slightly slower (boxing, resizing) |
| Methods | Arrays utility class | Rich collection API |
| Memory | Compact | Overhead per element |
| Null elements | Allowed | Allowed |
| Generics | No (raw type) | Yes (`ArrayList<String>`) |

```java
// Convert Array → List:
String[] arr = {"a", "b", "c"};
List<String> list = Arrays.asList(arr);   // FIXED SIZE list backed by array!
list.add("d");  // UnsupportedOperationException!
list.set(0, "x");  // OK — modification allowed

List<String> mutable = new ArrayList<>(Arrays.asList(arr));  // truly mutable

// Convert List → Array:
List<String> list = List.of("x", "y", "z");
String[] arr2 = list.toArray(new String[0]);  // pass empty array of right type
```

---

## Sorting with Comparator

```java
// Primitive arrays: Arrays.sort() uses dual-pivot quicksort
int[] arr = {5, 2, 8, 1};
Arrays.sort(arr);  // [1, 2, 5, 8]

// Object arrays: Arrays.sort() uses TimSort (stable)
String[] words = {"banana", "apple", "cherry"};
Arrays.sort(words);  // alphabetical: ["apple", "banana", "cherry"]

// Custom comparator:
String[] words2 = {"banana", "apple", "cherry", "fig"};
Arrays.sort(words2, (a, b) -> a.length() - b.length());  // sort by length
// ["fig", "apple", "banana", "cherry"]

Arrays.sort(words2, Comparator.comparingInt(String::length));  // same, cleaner
Arrays.sort(words2, Comparator.comparingInt(String::length).reversed());  // descending

// Integer arrays with comparator (need Integer[], not int[]):
Integer[] nums = {5, -2, 8, -1};
Arrays.sort(nums, (a, b) -> Math.abs(a) - Math.abs(b));  // sort by absolute value
```

---

## Common Array Algorithms (Interview)

```java
// Find max/min:
int max = arr[0];
for (int x : arr) max = Math.max(max, x);

// Reverse in-place:
void reverse(int[] arr) {
    int l = 0, r = arr.length - 1;
    while (l < r) {
        int temp = arr[l]; arr[l] = arr[r]; arr[r] = temp;
        l++; r--;
    }
}

// Two-pointer technique:
// Check if array has pair with given sum (sorted array):
boolean hasPairWithSum(int[] sorted, int target) {
    int l = 0, r = sorted.length - 1;
    while (l < r) {
        int sum = sorted[l] + sorted[r];
        if (sum == target) return true;
        else if (sum < target) l++;
        else r--;
    }
    return false;
}

// Sliding window — max sum of k consecutive elements:
int maxSumKWindow(int[] arr, int k) {
    int sum = 0;
    for (int i = 0; i < k; i++) sum += arr[i];
    int max = sum;
    for (int i = k; i < arr.length; i++) {
        sum += arr[i] - arr[i - k];
        max = Math.max(max, sum);
    }
    return max;
}

// Prefix sum:
int[] prefix = new int[arr.length + 1];
for (int i = 0; i < arr.length; i++) {
    prefix[i + 1] = prefix[i] + arr[i];
}
// Sum from index l to r (inclusive): prefix[r+1] - prefix[l]
```

---

## Common Pitfalls

| Pitfall | Detail |
|---------|--------|
| Off-by-one | Valid indices: 0 to length-1. `arr[arr.length]` = AIOOBE |
| Negative index | `arr[-1]` = AIOOBE (no Python-style negative indexing) |
| Arrays.asList fixed size | Returns fixed-size list; add/remove throws UnsupportedOperationException |
| `==` for array equality | Always use `Arrays.equals()` for 1D, `Arrays.deepEquals()` for 2D |
| println on array | Use `Arrays.toString()` or `Arrays.deepToString()` |
| Sort before binarySearch | binarySearch on unsorted array: undefined behavior |
| 2D length confusion | `arr.length` = rows; `arr[0].length` = columns |
| Null elements | Default for Object arrays is null; access methods on null → NPE |
| Sorting primitives with comparator | `Arrays.sort(int[], Comparator)` doesn't exist; use `Integer[]` |

---

## Interview Questions

### Basic

**Q1: What is the default value of array elements in Java?**
Depends on type. Numeric types (int, long, double, etc.): 0/0.0. boolean: false. char: '\u0000'. Object references (String, etc.): null. Arrays are always initialized to defaults — no garbage values.

**Q2: Can Java arrays grow dynamically?**
No. Arrays have a fixed size set at creation. To add/remove elements dynamically, use ArrayList (or other collections). ArrayList internally uses an array that it resizes (copies to larger array) when needed.

**Q3: What is the difference between `arr.length` and `arr.length()` for arrays?**
Arrays use `.length` (a field, not a method — no parentheses). Strings use `.length()` (a method). This is a historical inconsistency in Java. For Collections, it's `.size()`.

**Q4: What is a jagged array?**
A 2D array where rows have different lengths. In Java: `int[][] jagged = new int[3][]; jagged[0] = new int[2]; jagged[1] = new int[5];` — first row has 2 elements, second has 5. Possible because a 2D array is just an array of arrays.

**Q5: How do you sort an array in descending order?**
Primitives: sort ascending then reverse manually (or convert to Integer[], use Comparator). Objects: `Arrays.sort(arr, Comparator.reverseOrder())`. Or `Arrays.sort(arr, (a,b) -> b.compareTo(a))`.

### Intermediate

**Q6: What is the difference between `Arrays.equals()` and `Arrays.deepEquals()`?**
`Arrays.equals()` compares 1D arrays element by element. For 2D arrays, it compares array references (not contents!) — use `Arrays.deepEquals()` for 2D/multi-dimensional array content comparison.

**Q7: What is the time complexity of `Arrays.sort()`?**
For primitive arrays: dual-pivot quicksort — O(n log n) average, O(n²) worst case. For object arrays: TimSort (hybrid merge sort + insertion sort) — O(n log n) guaranteed, O(n) best case (for nearly sorted data). TimSort is stable (equal elements maintain original order).

**Q8: How does `System.arraycopy()` work? When to prefer it over `Arrays.copyOf()`?**
`System.arraycopy(src, srcPos, dst, dstPos, length)` — native method, very fast. `Arrays.copyOf()` uses it internally. Prefer `System.arraycopy()` when you need partial copy into an existing array, or maximum performance. `Arrays.copyOf()` is more convenient (allocates new array, easier to use).

**Q9: What is the output of `System.out.println(new int[]{1,2,3})`?**
Something like `[I@1b6d3586` — the array's class name and hash code. Arrays don't override `toString()`. Always use `Arrays.toString()` to print array contents.

**Q10: How do you convert a primitive array to a List?**
You can't directly — `Arrays.asList(int[])` returns `List<int[]>` (a list with one element: the array!). To properly convert: use a stream: `Arrays.stream(intArr).boxed().collect(Collectors.toList())`. Or create ArrayList and loop.

### Advanced / Tricky

**Q11: What is `Arrays.asList()` returning? What operations are restricted?**
Returns a fixed-size `java.util.Arrays$ArrayList` backed by the original array. `set()` is allowed (modifies the underlying array). `add()`, `remove()` throw `UnsupportedOperationException` (size is fixed). To get a truly mutable list: `new ArrayList<>(Arrays.asList(arr))`.

**Q12: What is the difference between shallow copy and deep copy of arrays?**
Shallow copy: `Arrays.copyOf()` creates a new array, but if elements are objects, copies the references (not the objects). Modifying the objects affects both arrays. Deep copy: requires manually copying each object. For 2D arrays: `Arrays.copyOf(2dArr)` copies row references, not row arrays — rows are shared.

**Q13: How do you find duplicates in an array efficiently?**
Use a HashSet: iterate, check `set.contains(x)` before adding. If it contains x, it's a duplicate. O(n) time, O(n) space. Alternative: sort first, then scan for adjacent equal elements — O(n log n) time, O(1) space.

**Q14: Can you create an array of generic type in Java?**
No — generics are erased at runtime. `new T[10]` is a compile error because the JVM doesn't know the runtime type. Workaround: `@SuppressWarnings("unchecked") T[] arr = (T[]) new Object[10]`. This is why `ArrayList<T>` internally uses `Object[]`.

**Q15: What is the maximum size of an array in Java?**
`Integer.MAX_VALUE` = 2,147,483,647 ≈ 2 billion. Array index is an `int`. In practice, limited by available heap memory. Some JVMs allocate slightly less than Integer.MAX_VALUE for array overhead. For very large data, use a list of arrays or NIO buffers.

---

## Quick Reference

| Operation | Code |
|-----------|------|
| Create | `int[] a = new int[5]` or `int[] a = {1,2,3}` |
| Access | `a[i]` (0-indexed) |
| Length | `a.length` (field, not method!) |
| Sort | `Arrays.sort(a)` |
| Binary search | `Arrays.binarySearch(a, key)` |
| Copy | `Arrays.copyOf(a, len)` |
| Fill | `Arrays.fill(a, val)` |
| Equality | `Arrays.equals(a, b)` |
| Print | `Arrays.toString(a)` |
| 2D print | `Arrays.deepToString(a)` |
| To list | `Arrays.asList(a)` (fixed-size!) |
| Sort descending | `Arrays.sort(objArr, Comparator.reverseOrder())` |
| Default values | 0, false, '\0', null (by type) |
